package algorithm.mongolia_road_network.graph;

import java.util.Arrays;

/** Build-time growable primitive buffer, also used by test fixtures. */
public final class IntVector {
  private int[] data = new int[16];
  private int size;

  public void add(int value) {
    if (size == data.length) data = Arrays.copyOf(data, Math.max(16, size + size / 2));
    data[size++] = value;
  }

  public int get(int index) {
    return data[index];
  }

  public int size() {
    return size;
  }

  public int[] array() {
    return Arrays.copyOf(data, size);
  }
}
