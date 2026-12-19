package ctf.blueshark.book;

import java.io.*;
import java.util.*;

public final class Klee implements Serializable {
  private static final long serialVersionUID = 1L;
  private Map<String, Object> overrides = new HashMap<>();

  public Klee() {
    overrides.put("word", "c3p0#PoolBackedDataSource");
  }

  public Map<String, Object> getUserOverrides() {
    return overrides;
  }
}
