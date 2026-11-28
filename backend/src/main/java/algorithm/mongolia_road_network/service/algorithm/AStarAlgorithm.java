package algorithm.mongolia_road_network.service.algorithm;

public final class AStarAlgorithm extends Algorithm {
  @Override
  protected boolean breadthFirst() {
    return false;
  }

  @Override
  protected boolean usesHeuristic() {
    return true;
  }
}
