package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.GridFactory;
import nl.remcoder.adventofcode.library.model.Coordinate;
import nl.remcoder.adventofcode.library.model.Direction;
import nl.remcoder.adventofcode.library.model.Grid;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day9 implements AdventOfCodeSolution<Long> {
    @Override
    public Long handlePart1(Stream<String> input) {
        var mainboard = GridFactory.createTypedGridFromInput(input, this::parseTrace);

        repairMainboard(mainboard, Map.of());

        return calculateMainboardCost(mainboard);
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        var mainboard = GridFactory.createTypedGridFromInput(input, this::parseTrace);

        //first iteration for easier start
        var knownBlockedDirections = new HashMap<Coordinate, Set<Direction>>();
        repairMainboard(mainboard, knownBlockedDirections);

        while (!mainboard.findValues(Trace.DAMAGED).isEmpty()) {
            var currentDamagedCount = mainboard.findValues(Trace.DAMAGED).size();
            var tracesToVisit = new ArrayList<>(mainboard.findValues(trace -> trace != Trace.DAMAGED && trace != Trace.BLOCK));

            while (!tracesToVisit.isEmpty()) {
                var pointOnBoard = tracesToVisit.removeFirst();
                var trace = mainboard.get(pointOnBoard);

                var tmp = trace.getPossibleConnections().stream().toList();

                var firstNextDirection = tmp.getFirst();
                var secondNextDirection = tmp.get(1);
                var firstNextDamagedPoint = findNextDamagedPoint(firstNextDirection, pointOnBoard, mainboard, tracesToVisit);
                var secondNextDamagedPoint = findNextDamagedPoint(secondNextDirection, pointOnBoard, mainboard, tracesToVisit);

                if (firstNextDamagedPoint.getStraightNeighbours().contains(secondNextDamagedPoint)) {
                    var direction1 = firstNextDamagedPoint.getDirection(secondNextDamagedPoint);
                    var direction2 = secondNextDamagedPoint.getDirection(firstNextDamagedPoint);

                    knownBlockedDirections.compute(firstNextDamagedPoint, (_, blockedDirections) -> {
                        if (blockedDirections == null) {
                            blockedDirections = new HashSet<>();
                        }
                        blockedDirections.add(direction1);
                        return blockedDirections;
                    });
                    knownBlockedDirections.compute(secondNextDamagedPoint, (_, blockedDirections) -> {
                        if (blockedDirections == null) {
                            blockedDirections = new HashSet<>();
                        }
                        blockedDirections.add(direction2);
                        return blockedDirections;
                    });
                }
            }
            repairMainboard(mainboard, knownBlockedDirections);

            var afterDamagedCount = mainboard.findValues(Trace.DAMAGED).size();

            if (currentDamagedCount == afterDamagedCount) {
                throw new AssertionError("Eek!");
            }
        }

        return calculateMainboardCost(mainboard);
    }

    private Coordinate findNextDamagedPoint(Direction direction, Coordinate start, Grid<Trace> mainboard, List<Coordinate> tracesToVisit) {
        var currentPoint = start.getNeighbor(direction);
        var currentDirection = direction;
        var currentTrace = mainboard.get(currentPoint);

        while (currentTrace != Trace.DAMAGED) {
            tracesToVisit.remove(currentPoint);
            var finalCurrentNextDirection = currentDirection;
            currentDirection = currentTrace.getPossibleConnections()
                                          .stream()
                                          .filter(possibleDirection -> possibleDirection != finalCurrentNextDirection.flip())
                                          .findFirst()
                                          .orElseThrow(() -> new AssertionError("Ook!"));
            currentPoint = currentPoint.getNeighbor(currentDirection);
            currentTrace = mainboard.get(currentPoint);
        }

        return currentPoint;
    }

    private void repairMainboard(Grid<Trace> mainboard, Map<Coordinate, Set<Direction>> knownBlockedConnections) {
        var mainboardChanged = false;

        do {
            var changes = new HashMap<Coordinate, Trace>();
            mainboardChanged = false;
            var damagedSpots = mainboard.findValues(Trace.DAMAGED);

            for (var damagedSpot : damagedSpots) {
                var above = mainboard.get(damagedSpot.above());
                var below = mainboard.get(damagedSpot.below());
                var left = mainboard.get(damagedSpot.left());
                var right = mainboard.get(damagedSpot.right());

                var knownConnectableConnections = determineKnownConnectableConnections(above, below, left, right);
                if (knownConnectableConnections.size() > 2) {
                    throw new AssertionError("Eek!");
                }
                if (knownConnectableConnections.size() == 2) {
                    var trace = Arrays.stream(Trace.values())
                                      .filter(possibleTrace -> possibleTrace.getPossibleConnections().equals(knownConnectableConnections))
                                      .findFirst()
                                      .orElseThrow(() -> new AssertionError("Ook!"));

                    changes.put(damagedSpot, trace);
                }

                var knownBlockedDirections = determineKnownBlockedDirections(above, below, left, right, knownBlockedConnections.getOrDefault(damagedSpot, Set.of()));
                if (knownBlockedDirections.size() > 2) {
                    throw new AssertionError("Aak!");
                }
                if (knownBlockedDirections.size() == 2) {
                    if (knownBlockedDirections.equals(Set.of(Direction.UP, Direction.DOWN))) {
                        changes.put(damagedSpot, Trace.HORIZONTAL);
                    } else if (knownBlockedDirections.equals(Set.of(Direction.RIGHT, Direction.LEFT))) {
                        changes.put(damagedSpot, Trace.VERTICAL);
                    } else {
                        var connectableConnections = knownBlockedDirections.stream().map(Direction::flip).collect(
                                Collectors.toSet());
                        var trace = Arrays.stream(Trace.values())
                                          .filter(possibleTrace -> possibleTrace.getPossibleConnections()
                                                                                .equals(connectableConnections))
                                          .findFirst()
                                          .orElseThrow(() -> new AssertionError("Ook!"));

                        changes.put(damagedSpot, trace);
                    }
                }
            }
            if (!changes.isEmpty()) {
                mainboardChanged = true;
                for (var damagedSpot : changes.keySet()) {
                    mainboard.set(damagedSpot, changes.get(damagedSpot));
                }
            }
        } while (mainboardChanged);
    }

    private static HashSet<Direction> determineKnownBlockedDirections(Trace above, Trace below, Trace left, Trace right, Set<Direction> alreadyKnownBlockedConnections) {
        var knownBlockedDirections = new HashSet<>(alreadyKnownBlockedConnections);
        if (above == null || above == Trace.BLOCK || !above.getPossibleConnections().contains(Direction.DOWN)) {
            knownBlockedDirections.add(Direction.UP);
        }
        if (below == null || below == Trace.BLOCK || !below.getPossibleConnections().contains(Direction.UP)) {
            knownBlockedDirections.add(Direction.DOWN);
        }
        if (left == null || left == Trace.BLOCK || !left.getPossibleConnections().contains(Direction.RIGHT)) {
            knownBlockedDirections.add(Direction.LEFT);
        }
        if (right == null || right == Trace.BLOCK || !right.getPossibleConnections().contains(Direction.LEFT)) {
            knownBlockedDirections.add(Direction.RIGHT);
        }
        return knownBlockedDirections;
    }

    private static HashSet<Direction> determineKnownConnectableConnections(Trace above, Trace below, Trace left, Trace right) {
        var knownConnectableConnections = new HashSet<Direction>();

        if (above != null && above != Trace.BLOCK && above != Trace.DAMAGED && above.getPossibleConnections().contains(Direction.DOWN)) {
            knownConnectableConnections.add(Direction.UP);
        }
        if (below != null && below != Trace.BLOCK && below != Trace.DAMAGED && below.getPossibleConnections().contains(Direction.UP)) {
            knownConnectableConnections.add(Direction.DOWN);
        }
        if (left != null && left != Trace.BLOCK && left != Trace.DAMAGED && left.getPossibleConnections().contains(Direction.RIGHT)) {
            knownConnectableConnections.add(Direction.LEFT);
        }
        if (right != null && right != Trace.BLOCK && right != Trace.DAMAGED && right.getPossibleConnections().contains(Direction.LEFT)) {
            knownConnectableConnections.add(Direction.RIGHT);
        }
        return knownConnectableConnections;
    }

    private long calculateMainboardCost(Grid<Trace> mainboard) {
        return mainboard.coordinates()
                 .stream()
                 .mapToLong(point -> calculateTraceCost(point, mainboard.get(point)))
                 .sum();
    }

    private long calculateTraceCost(Coordinate point, Trace trace) {
        if (trace == Trace.BLOCK || trace == Trace.DAMAGED) {
            return 0;
        }
        return trace.getBasePrintTime() * (1 + point.y() + (point).x() * 1000L);
    }

    private Trace parseTrace(int trace) {
        return switch (trace) {
            case '#' -> Trace.BLOCK;
            case '.' -> Trace.DAMAGED;
            case '|' -> Trace.VERTICAL;
            case '-' -> Trace.HORIZONTAL;
            case 'F' -> Trace.F;
            case '7' -> Trace.SEVEN;
            case 'L' -> Trace.L;
            case 'J' -> Trace.J;
            default -> throw new AssertionError("Eek!");
        };
    }

    private enum Trace {
        BLOCK(Set.of(), 0),
        DAMAGED(Set.of(Direction.DOWN, Direction.UP, Direction.LEFT, Direction.RIGHT), 0),
        VERTICAL(Set.of(Direction.DOWN, Direction.UP), 2),
        HORIZONTAL(Set.of(Direction.LEFT, Direction.RIGHT), 3),
        F(Set.of(Direction.DOWN, Direction.RIGHT), 5),
        SEVEN(Set.of(Direction.DOWN, Direction.LEFT), 7),
        L(Set.of(Direction.UP, Direction.RIGHT), 11),
        J(Set.of(Direction.UP, Direction.LEFT), 13);

        private final Set<Direction> possibleConnections;
        private final long basePrintTime;

        Trace(Set<Direction> possibleConnections, long basePrintTime) {
            this.possibleConnections = possibleConnections;
            this.basePrintTime = basePrintTime;
        }

        public Set<Direction> getPossibleConnections() {
            return possibleConnections;
        }

        public long getBasePrintTime() {
            if (this == BLOCK || this == DAMAGED) {
                throw new IllegalStateException("Block and Damaged do not have a print time!");
            }
            return basePrintTime;
        }

        @Override
        public String toString() {
            return switch (this) {
                case BLOCK -> "#";
                case DAMAGED -> ".";
                case VERTICAL -> "|";
                case HORIZONTAL -> "-";
                case F -> "F";
                case SEVEN -> "7";
                case L -> "L";
                case J -> "J";
            };
        }
    }
}
