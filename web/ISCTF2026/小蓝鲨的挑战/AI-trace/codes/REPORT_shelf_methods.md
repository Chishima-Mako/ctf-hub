# cc 门：所有点亮方法统一清单

判定源码 `CcBook$Servlet.doPost` 只有两个分支能调用 `Shell.submit("cc", …)`：

```java
Object obj = SerialKiller.deserialize(raw);
if (obj instanceof ShelfNote) {          分支 A
    ((ShelfNote)obj).deliver();          → submit("cc", 对象的 spoken 字段)
} else if (ShelfNote.spoken()) {         分支 B
    Shell.submit("cc", "FactoryTransformer#InstantiateFactory".getBytes());
}
```

所以"点亮 cc"本质上只有两条路：**A 顶层对象就是 ShelfNote**、**B 反序列化中途 new 出 ShelfNote 让 ThreadLocal SPOKEN 置真**。下面每个 payload 只是抵达这两条分支的不同手法。

## 分支 A —— 顶层对象 instanceof ShelfNote

| 方法 | payload | 生成器 | 本地需要的类 | 实测 |
|---|---|---|---|---|
| A1 直接序列化 ShelfNote | `AI-trace/payloads/payload_shelf.txt` (165B) | `AI-trace/codes/MakeShelf.java` | `AI-trace/codes/ShelfNote.java`（手写冒牌类 298B） | ✅ 30093、30976 均点亮 |

- 冒牌类只需三样对齐：全限定名 `ctf.blueshark.book.ShelfNote`、`serialVersionUID=1L`、字段 `private byte[] spoken`（值="FactoryTransformer#InstantiateFactory"）。方法/构造器/ThreadLocal 都不用写——序列化流里只有类名+字段名+值，服务端用自己的类实现。
- 服务端 `obj instanceof ShelfNote` 成立 → `deliver()` → `Shell.submit("cc", this.spoken)` → Lobby.offer → 点亮。

## 分支 B —— 反序列化中途调用 ShelfNote 构造器

ThreadLocal `SPOKEN` 只在 `new ShelfNote()` 时置 TRUE；正常反序列化 `readObject` 只做 `defaultReadObject`，不调构造器。所以分支 B 的关键是：**在反序列化过程中想办法 new 出 ShelfNote**。可用的 gadget 核心都是 `FactoryTransformer(new InstantiateFactory(ShelfNote.class))` —— `InstantiateFactory.create()` 内部 `Constructor.newInstance` 不在 RASP SINKS 里；且 `FactoryTransformer`/`InstantiateFactory`/`LazyMap`/`TiedMapEntry` 都不在 SerialKiller 黑名单。

| 方法 | 触发入口 | payload | 生成器 | 实测 |
|---|---|---|---|---|
| B1 CC6（HashSet） | `HashSet.readObject → HashMap.put → TiedMapEntry.hashCode → LazyMap.get → transform → new ShelfNote` | `AI-trace/payloads/probe/payload_cc6.txt` (996B) | `codes/MakeCC6.java` | ✅ 31976/30505 点亮；30976 因门已亮未单测 |
| B2 CC1（AnnotationInvocationHandler） | `AnnotationInvocationHandler.readObject → memberValues.entrySet → LazyMap.get` | `AI-trace/payloads/probe/payload_cc1.txt` (1112B) | `AI-trace/codes/probe/MakeCC1.java` | ❌ 30976 未点亮（JDK21 模块封装 / IncompleteAnnotationException） |
| B3 自定义 readObject 直调 | 注入类 `DirectNew.readObject(){ new ShelfNote(); }` | `payload_directnew.txt` / `MakeTrigger` | `DirectNew.java`、`Trigger.java` | ❌ 服务端 classpath 无该类 → ClassNotFoundException 被吞 |
| B4 Carrier 注入 open() | `Carrier.readObject → defineClass → getMethod("open").invoke` → `SpeakNote.open(){ new ShelfNote(); }` | `payload_speaknote.txt` | `SpeakNote.java` | ❌ RASP 拦 Method.invoke，open() 不执行 |
| B5 ZipList CC2 变体 | `ZipFile` 枚举触发 | `payload_ziplistcc2.txt` (3305B) | `ZipListCC2.java` | ❌ 30976 未点亮；该文件实为 jar 列表回显探针，非 ShelfNote 注入 |

## 结论

- **确定能点亮 cc 的只有 A1（shelf）和 B1（cc6）两条**。
- B2~B5 全部实测失败或被拦，不是"另一条通的路"。
- 两条路的关系：A1 是"对象就是 ShelfNote"走 instanceof 分支；B1 是"对象是 HashSet，但反序列化途中 new 了 ShelfNote"走 spoken() 分支。最终都汇到 `Lobby.offer("cc", 口令)`。

## 状态

- 30976：cc 已由 A1 点亮，random/reflect 未动。
- 本次逐条实测顺序：cc1(灭) → ziplistcc2(灭) → shelf(亮，停)。
