import java.io.*;
import java.util.Base64;
public class MakeDirect {
  public static void main(String[] a) throws Exception {
    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (ObjectOutputStream o = new ObjectOutputStream(b)) { o.writeObject(new DirectNew()); }
    System.out.print(Base64.getEncoder().encodeToString(b.toByteArray()));
  }
}
