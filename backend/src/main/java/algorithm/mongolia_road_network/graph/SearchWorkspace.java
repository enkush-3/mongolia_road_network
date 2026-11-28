package algorithm.mongolia_road_network.graph;

import java.util.Arrays;

/** Exactly 28 bytes/vertex. Heap node storage doubles as the BFS circular queue. */
public final class SearchWorkspace {
  public final float[] dist;
  public final int[] parentNode, parentEdge, visitedStamp;
  private final int[] heapNode, heapPosition;
  private final float[] heapPriority;
  private int stamp, size, queueHead, queueTail;
  public int visitedCount;

  public SearchWorkspace(int vertices) {
    dist = new float[vertices];
    parentNode = new int[vertices];
    parentEdge = new int[vertices];
    visitedStamp = new int[vertices];
    heapNode = new int[vertices];
    heapPosition = new int[vertices];
    heapPriority = new float[vertices];
  }

  public void begin() {
    if (stamp == Integer.MAX_VALUE) {
      Arrays.fill(visitedStamp, 0);
      stamp = 1;
    } else stamp++;
    size = queueHead = queueTail = visitedCount = 0;
  }

  public boolean seen(int node) {
    return visitedStamp[node] == stamp || visitedStamp[node] == -stamp;
  }

  public boolean closed(int node) {
    return visitedStamp[node] == -stamp;
  }

  public void discover(int node) {
    visitedStamp[node] = stamp;
    heapPosition[node] = -1;
  }

  public void settle(int node) {
    visitedStamp[node] = -stamp;
    visitedCount++;
  }

  public boolean empty() {
    return size == 0;
  }

  public void offer(int node, float priority) {
    int p = heapPosition[node];
    if (p < 0) {
      p = size++;
      heapNode[p] = node;
      heapPriority[p] = priority;
      heapPosition[node] = p;
    } else if (priority >= heapPriority[p]) return;
    else heapPriority[p] = priority;
    while (p > 0) {
      int parent = (p - 1) >>> 1;
      if (!less(p, parent)) break;
      swap(p, parent);
      p = parent;
    }
  }

  public int pop() {
    int node = heapNode[0];
    heapPosition[node] = -1;
    size--;
    if (size > 0) {
      heapNode[0] = heapNode[size];
      heapPriority[0] = heapPriority[size];
      heapPosition[heapNode[0]] = 0;
      int p = 0;
      while (true) {
        int child = 2 * p + 1;
        if (child >= size) break;
        if (child + 1 < size && less(child + 1, child)) child++;
        if (!less(child, p)) break;
        swap(p, child);
        p = child;
      }
    }
    return node;
  }

  private boolean less(int a, int b) {
    return heapPriority[a] < heapPriority[b]
        || heapPriority[a] == heapPriority[b] && heapNode[a] < heapNode[b];
  }

  private void swap(int a, int b) {
    int n = heapNode[a];
    heapNode[a] = heapNode[b];
    heapNode[b] = n;
    float p = heapPriority[a];
    heapPriority[a] = heapPriority[b];
    heapPriority[b] = p;
    heapPosition[heapNode[a]] = a;
    heapPosition[heapNode[b]] = b;
  }

  public void enqueue(int node) {
    if (size == heapNode.length) throw new IllegalStateException("BFS queue overflow");
    heapNode[queueTail] = node;
    queueTail = (queueTail + 1) % heapNode.length;
    size++;
  }

  public int dequeue() {
    int n = heapNode[queueHead];
    queueHead = (queueHead + 1) % heapNode.length;
    size--;
    return n;
  }

  public long storageBytes() {
    return dist.length * 28L;
  }
}
