package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.GridFactory;
import nl.remcoder.adventofcode.library.model.Coordinate;
import nl.remcoder.adventofcode.library.model.Direction;
import nl.remcoder.adventofcode.library.model.Grid;
import nl.remcoder.adventofcode.library.pathfinding.Dijkstra;
import nl.remcoder.adventofcode.library.pathfinding.Node;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Day12 implements AdventOfCodeSolution<Long> {
    private int recursionSteps = 9;

    @Override
    public Long handlePart1(Stream<String> input) {
        var rooms = input.gather(Gatherer.<String, GathererState, Room>ofSequential
                                                 (GathererState::new, (state, element, downstream) -> {
                                                      if (element.isBlank()) {
                                                          if (state.getId() != null) {
                                                              var newMode = switch (state.getCurrentMode()) {
                                                                  case ID -> Mode.RECURSIVE;
                                                                  case RECURSIVE -> Mode.MUNDANE;
                                                                  case MUNDANE -> Mode.ID;
                                                              };
                                                              state.setCurrentMode(newMode);
                                                              if (newMode == Mode.ID) {
                                                                  downstream.push(createRoom(state));
                                                                  state.setId(null);
                                                                  state.getRecursiveDiagram().clear();
                                                                  state.getMundaneDiagram().clear();
                                                              }
                                                          }
                                                      } else {
                                                          switch (state.getCurrentMode()) {
                                                              case ID -> state.setId(element.charAt(6));
                                                              case RECURSIVE -> state.getRecursiveDiagram().add(element);
                                                              case MUNDANE -> state.getMundaneDiagram().add(element);
                                                          }
                                                      }

                                                      return true;
                                                  }
                                                         , (state, downstream) -> downstream.push(createRoom(state))))
                         .collect(Collectors.toMap(Room::id, Function.identity()));

        return calculateDistance(rooms.get('T'), rooms, Set.of(Direction.LEFT, Direction.RIGHT), recursionSteps, new HashMap<>())
                .orElseThrow(() -> new AssertionError("Eek!"));
    }

    private Room createRoom(GathererState state) {
        return new Room(state.getId(),
                        GridFactory.createCharacterGridFromInput(state.getRecursiveDiagram().stream()),
                        GridFactory.createCharacterGridFromInput(state.getMundaneDiagram().stream()));
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        return 0L;
    }

    public void setRecursionSteps(int recursionSteps) {
        this.recursionSteps = recursionSteps;
    }

    private static Optional<Long> calculateDistance(Room room, Map<Character, Room> rooms, Set<Direction> directions, int recursionDepth, Map<MemoKey, Optional<Long>> memo) {
        if (recursionDepth == 0) {
            return Optional.ofNullable(room.getMundaneDistances().get(directions));
        } else {
            var memoKey = new MemoKey(room, directions, recursionDepth);
            if (memo.containsKey(memoKey)) {
                return memo.get(memoKey);
            } else {
                var startDirection = directions.stream().findFirst().orElseThrow(() -> new AssertionError("Aak!"));
                var exitDirection = directions.stream().filter(Predicate.not(startDirection::equals)).findFirst().orElseThrow(() -> new AssertionError("Aak!"));
                var startingPoint = findStartingPoint(room, startDirection);
                var exitPoint = findStartingPoint(room, exitDirection);
                var start = new RoomWalkStep(room, rooms.get(room.recursiveDiagram().get(startingPoint)), memo, startDirection.flip(), recursionDepth,
                                             startingPoint, new HashMap<>(), rooms, exitPoint);
                start.setDistance(0L);
                Optional<Long> result =
                        Dijkstra.findShortestDistance(List.of(start), node -> ((RoomWalkStep) node).isAtExitPoint(exitDirection))
                                .map(Node::getDistance)
                                .map(aLong -> aLong - 1);
                memo.put(memoKey, result);
                return result;
            }
        }
    }

    private static Coordinate findStartingPoint(Room room, Direction direction) {
        return switch (direction) {
            case UP -> new Coordinate(room.recursiveDiagram().getEndx() / 2, 0);
            case DOWN -> new Coordinate(room.recursiveDiagram().getEndx() / 2, room.recursiveDiagram().getEndy());
            case LEFT -> new Coordinate(0, room.recursiveDiagram().getEndy() / 2);
            case RIGHT -> new Coordinate(room.recursiveDiagram().getEndx(), room.recursiveDiagram().getEndy() / 2);
            default -> throw new AssertionError("Iik!");
        };
    }

    private static class RoomWalkStep extends Node<RoomWalkStep> {
        private final Room parentRoom;
        private final Room currentRoom;
        private final Map<MemoKey, Optional<Long>> memo;
        private final Direction direction;
        private final int depth;
        private final Coordinate currentPoint;
        private final Map<MapKey, RoomWalkStep> foundNodes;
        private final Map<Character, Room> rooms;
        private final Coordinate exitPoint;

        private RoomWalkStep(Room parentRoom, Room currentRoom, Map<MemoKey, Optional<Long>> memo, Direction direction, int depth,
                             Coordinate currentPoint, Map<MapKey, RoomWalkStep> foundNodes,
                             Map<Character, Room> rooms, Coordinate exitPoint) {
            this.parentRoom = parentRoom;
            this.currentRoom = currentRoom;
            this.memo = memo;
            this.direction = direction;
            this.depth = depth;
            this.currentPoint = currentPoint;
            this.foundNodes = foundNodes;
            this.rooms = rooms;
            this.exitPoint = exitPoint;
        }

        @Override
        public Map<RoomWalkStep, Long> getNeighbors() {
            if (currentRoom == null) {
                return Collections.emptyMap();
            }
            var neighbors = new HashMap<RoomWalkStep, Long>();
            for  (Direction nextDirection : Direction.straightDirections()) {
                //do not walk back
                if (nextDirection != direction.flip()) {
                    var distance =
                            Day12.calculateDistance(currentRoom, rooms, Set.of(direction.flip(), nextDirection), depth - 1, memo);
                    if (distance.isPresent()) {
                        var nextPoint = currentPoint.getNeighbor(nextDirection);
                        var mapKey = new MapKey(nextPoint, nextDirection);
                        if (foundNodes.containsKey(mapKey)) {
                            neighbors.put(foundNodes.get(mapKey), distance.get() + 1L);
                        } else {
                            var neighbor = new RoomWalkStep(parentRoom, rooms.get(
                                    parentRoom.recursiveDiagram().get(nextPoint)), memo, nextDirection, depth,
                                                            nextPoint, foundNodes, rooms, exitPoint);
                            foundNodes.put(mapKey, neighbor);
                            neighbors.put(neighbor, distance.get() + 1L);
                        }
                    }
                }
            }
            return neighbors;
        }

        @Override
        public void printStateInformation() {

        }

        public boolean isAtExitPoint(Direction exitDirection) {
            return currentPoint.equals(exitPoint.getNeighbor(exitDirection));
        }

        private record MapKey(Coordinate coordinate, Direction direction) {}
    }

    private static class GathererState {
        private Mode currentMode;
        private Character id;
        private final List<String> recursiveDiagram;
        private final List<String> mundaneDiagram;

        public GathererState() {
            currentMode = Mode.ID;
            recursiveDiagram = new ArrayList<>();
            mundaneDiagram = new ArrayList<>();
        }

        public Mode getCurrentMode() {
            return currentMode;
        }

        public void setCurrentMode(Mode currentMode) {
            this.currentMode = currentMode;
        }

        public Character getId() {
            return id;
        }

        public void setId(Character id) {
            this.id = id;
        }

        public List<String> getRecursiveDiagram() {
            return recursiveDiagram;
        }

        public List<String> getMundaneDiagram() {
            return mundaneDiagram;
        }
    }

    private enum Mode {
        ID,
        RECURSIVE,
        MUNDANE
    }

    private static final class Room {
        private final char id;
        private final Grid<Character> recursiveDiagram;
        private final Grid<Character> mundaneDiagram;
        private final Coordinate topDoor;
        private final Coordinate rightDoor;
        private final Coordinate bottomDoor;
        private final Coordinate leftDoor;
        private final Map<Set<Direction>, Long> mundaneDistances;

        private Room(char id, Grid<Character> recursiveDiagram, Grid<Character> mundaneDiagram) {
            this.id = id;
            this.recursiveDiagram = recursiveDiagram;
            this.mundaneDiagram = mundaneDiagram;
            topDoor = findDoorX(0);
            rightDoor = findDoorY(mundaneDiagram.getEndx());
            bottomDoor = findDoorX(mundaneDiagram.getEndy());
            leftDoor = findDoorY(0);
            mundaneDistances = calculateDistances();
        }

        private Map<Set<Direction>, Long> calculateDistances() {
            var result = new HashMap<Set<Direction>, Long>();
            var leftDoorDistances = getDistances(leftDoor);
            var topDoorDistances = getDistances(topDoor);
            var rightDoorDistances = getDistances(rightDoor);
            if (leftDoorDistances.containsKey(topDoor)) {
                result.put(EnumSet.of(Direction.LEFT, Direction.UP), leftDoorDistances.get(topDoor));
            }
            if (leftDoorDistances.containsKey(rightDoor)) {
                result.put(EnumSet.of(Direction.LEFT, Direction.RIGHT), leftDoorDistances.get(rightDoor));
            }
            if (leftDoorDistances.containsKey(bottomDoor)) {
                result.put(EnumSet.of(Direction.LEFT, Direction.DOWN), leftDoorDistances.get(bottomDoor));
            }
            if (topDoorDistances.containsKey(rightDoor)) {
                result.put(EnumSet.of(Direction.UP, Direction.RIGHT), topDoorDistances.get(rightDoor));
            }
            if (topDoorDistances.containsKey(bottomDoor)) {
                result.put(EnumSet.of(Direction.UP, Direction.DOWN), topDoorDistances.get(bottomDoor));
            }
            if (rightDoorDistances.containsKey(bottomDoor)) {
                result.put(EnumSet.of(Direction.RIGHT, Direction.DOWN), rightDoorDistances.get(bottomDoor));
            }
            return result;
        }

        private Map<Coordinate, Long> getDistances(Coordinate start) {
            var result = new HashMap<Coordinate, Long>();
            result.put(start, 0L);
            var toVisit = new ArrayDeque<Coordinate>();
            toVisit.add(start);
            while (!toVisit.isEmpty()) {
                var current = toVisit.poll();
                for (var neighbor : current.getStraightNeighbours()) {
                    if (!result.containsKey(neighbor) && mundaneDiagram.isCoordinateInGrid(neighbor) && mundaneDiagram.get(neighbor) == '.') {
                        result.put(neighbor, result.get(current) + 1);
                        toVisit.offer(neighbor);
                    }
                }
            }
            return result;
        }

        public char id() {
            return id;
        }

        public Grid<Character> recursiveDiagram() {
            return recursiveDiagram;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj == null || obj.getClass() != this.getClass()) {
                return false;
            }
            var that = (Room) obj;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            //Grid.toString() already ends every row, including the last one, with a line break
            return "Room \"" + id + "\":\n\n" +
                   recursiveDiagram + "\n" +
                   mundaneDiagram;
        }

        private Coordinate findDoorX(int y) {
            for (var x = 0; x <= mundaneDiagram.getEndx(); x++) {
                if (mundaneDiagram.get(x, y) == '.') {
                    return new Coordinate(x, y);
                }
            }
            throw new AssertionError("Eek!");
        }

        private Coordinate findDoorY(int x) {
            for (var y = 0; y <= mundaneDiagram.getEndy(); y++) {
                if (mundaneDiagram.get(x, y) == '.') {
                    return new Coordinate(x, y);
                }
            }
            throw new AssertionError("Eek!");
        }

        public Map<Set<Direction>, Long> getMundaneDistances() {
            return mundaneDistances;
        }
    }

    private record MemoKey(Room room, Set<Direction> directions, int depth) {}
}
