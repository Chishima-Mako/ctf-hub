import java.io.*;
import ctf.blueshark.book.ShelfNote;

public class DirectNew implements Serializable {
  private static final long serialVersionUID = 1L;
  private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
    in.defaultReadObject();
    new ShelfNote();
  }
}
