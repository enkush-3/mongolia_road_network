package algorithm.mongolia_road_network.service.algorithm;

public final class BreadthFirstSearchAlgorithm extends Algorithm {
  @Override
  protected boolean breadthFirst() {
    return true;
  }

  @Override
  protected boolean usesHeuristic() {
    return false;
  }
}
