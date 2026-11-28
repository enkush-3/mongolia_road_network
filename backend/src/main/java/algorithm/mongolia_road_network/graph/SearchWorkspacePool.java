package algorithm.mongolia_road_network.graph;

import java.util.concurrent.ArrayBlockingQueue;

/** Backpressure bounds concurrent full-graph searches, independently of host CPU count. */
public final class SearchWorkspacePool {
  private final ArrayBlockingQueue<SearchWorkspace> available;
  private final int size, vertices;

  public SearchWorkspacePool(int vertices, int size) {
    if (size < 1 || size > 4)
      throw new IllegalArgumentException("app.routing.workspaces must be between 1 and 4");
    this.size = size;
    this.vertices = vertices;
    available = new ArrayBlockingQueue<>(size);
    for (int i = 0; i < size; i++) available.add(new SearchWorkspace(vertices));
  }

  public SearchWorkspace acquire() {
    try {
      return available.take();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Routing interrupted", e);
    }
  }

  public void release(SearchWorkspace w) {
    available.add(w);
  }

  public long storageBytes() {
    return 28L * vertices * size;
  }
}
