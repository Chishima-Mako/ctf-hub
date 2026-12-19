import com.mchange.v2.c3p0.WrapperConnectionPoolDataSource;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;

public class MakeC3 {
  public static void main(String[] args) throws Exception {
    WrapperConnectionPoolDataSource ds = new WrapperConnectionPoolDataSource();

    Map<String,String> m = new HashMap<String,String>();
    m.put("word", "c3p0#PoolBackedDataSource");

    Field f = WrapperConnectionPoolDataSource.class.getDeclaredField("userOverrides");
    f.setAccessible(true);
    f.set(ds, m);

    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(bos);
    oos.writeObject(ds);
    oos.close();
    byte[] b = bos.toByteArray();

    System.out.println("magic=" + Base64.getEncoder().encodeToString(Arrays.copyOf(b,4)));
    System.out.println("size=" + b.length);

    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(b));
    Object o = ois.readObject();
    System.out.println("class=" + o.getClass().getName());
    Object got = ((WrapperConnectionPoolDataSource)o).getUserOverrides();
    System.out.println("getUserOverrides=" + got);
    System.out.println("word=" + (got==null?null:((Map)got).get("word")));

    PrintWriter pw = new PrintWriter("payload_random.txt");
    pw.print(Base64.getEncoder().encodeToString(b));
    pw.close();
  }
}
