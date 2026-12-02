package catan.entity;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** The resources each kind of structure costs to build. */
public final class BuildCost {
  private BuildCost() {}

  /** Returns the read-only cost of building one structure of this type. */
  public static Map<ResourceType, Integer> of(StructureType type) {
    Map<ResourceType, Integer> cost = new EnumMap<>(ResourceType.class);
    switch (type) {
      case ROAD -> {
        cost.put(ResourceType.LUMBER, 1);
        cost.put(ResourceType.BRICK, 1);
      }
      case SETTLEMENT -> {
        cost.put(ResourceType.LUMBER, 1);
        cost.put(ResourceType.BRICK, 1);
        cost.put(ResourceType.WOOL, 1);
        cost.put(ResourceType.GRAIN, 1);
      }
      case CITY -> {
        cost.put(ResourceType.GRAIN, 2);
        cost.put(ResourceType.ORE, 3);
      }
      default -> throw new IllegalArgumentException("Unknown structure: " + type);
    }
    return Collections.unmodifiableMap(cost);
  }
}
