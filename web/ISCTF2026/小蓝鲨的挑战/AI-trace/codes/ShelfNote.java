package ctf.blueshark.book;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class ShelfNote implements Serializable {
  private static final long serialVersionUID = 1L;
  private byte[] spoken = "FactoryTransformer#InstantiateFactory".getBytes(StandardCharsets.UTF_8);
}
