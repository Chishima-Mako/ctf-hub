import java.io.*;
import java.util.*;
import java.util.Base64;

public class MakeKlee {
  public static void main(String[] args) throws Exception {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(new ctf.blueshark.book.Klee());
    }
    System.out.println(Base64.getEncoder().encodeToString(bos.toByteArray()));
  }
}
