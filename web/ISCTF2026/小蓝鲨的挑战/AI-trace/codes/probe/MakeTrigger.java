import java.io.*;
import java.util.Base64;

public class MakeTrigger {
  public static void main(String[] args) throws Exception {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(new Trigger());
    }
    System.out.print(Base64.getEncoder().encodeToString(bos.toByteArray()));
  }
}
