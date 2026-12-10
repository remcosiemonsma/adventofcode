package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.GridFactory;
import nl.remcoder.adventofcode.library.model.Coordinate;
import nl.remcoder.adventofcode.library.model.Direction;
import nl.remcoder.adventofcode.library.model.Grid;
import nl.remcoder.adventofcode.library.pathfinding.Dijkstra;
import nl.remcoder.adventofcode.library.pathfinding.Node;

import java.util.*;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

/**
 * --- Day 10: Icy Expanse ---
 * <p>
 * The train comes to rest alongside a large frozen lake. The thick layer of ice makes the lakebed an ideal location for harvesting time crystals, which are absolutely critical for... actually, nobody seems to know what they're for. But you apparently need a lot of them.
 * <p>
 * The time crystals are harvested by groups of robots; to prevent interference, each group of robots is isolated from the others. Before time crystals can be safely collected from a particular group of robots, all of the robots need to be simultaneously safe in specially-shielded shelters.
 * <p>
 * Each robot's area is mildly labyrinthian; after hearing stories of your adventures on Neptune, the Elves have asked if you can help navigate the robots to safety. They would like to minimize the amount of time that the delicate harvesting operations are disrupted.
 * <p>
 * Fortunately, the Elves already have a complete map of the region managed by each group of robots (your puzzle input). Regions are separated by blank lines; each region consists of paths (.), crystals (#), robots (@), and shelters (S). (Robots are shown in their starting position; each robot starts on a path tile.) For example:
 * <p>
 * ###################
 * #@#...#@....#@....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * #########################
 * #@..#.#@....#@..#.#@....#
 * #.###.#.#####.#.#.#####.#
 * #.....#.#...#.#.#.#.#...#
 * #####.#.#.###.###.#.#.###
 * #....S#....S#....S#....S#
 * #########################
 * <p>
 * #########################
 * #@..#...#@....#.#@......#
 * #.#.#.#.#.#####.#.#.#####
 * #.#...#.#.#.....#.#.....#
 * #.#######.#.###.#.#####.#
 * #...#...#.#...#.#.#...#.#
 * #.#.#.###.###.#.#.###.#.#
 * #.#....S#.....#S#...#..S#
 * #########################
 * <p>
 * As many times as you need to, you can send any single robot an instruction to move up, down, left, or right. For each region, you need to determine the fewest instructions required to move all robots onto a shelter. Robots may only occupy paths or shelters; they will never move onto crystals, as doing so would disrupt them. Two robots may not simultaneously occupy the same path or shelter.
 * <p>
 * Consider the first region in the above example:
 * <p>
 * ###################
 * #@#...#@....#@....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * This region contains three robots and three shelters. The fewest instructions required to place all three robots in separate shelters is 28; one way to do this is:
 * <p>
 * The leftmost robot can move to a shelter in 8 instructions: DDDDRRRR
 * The middle robot can move to a shelter in 8 instructions: RRRRDDDD
 * The last robot can move to a shelter in 12 instructions: DDDDRRUURRDD
 * <p>
 * The second region contains four robots. The fewest instructions required to place all four robots in shelters is 36.
 * <p>
 * The third region contains three robots. The fewest instructions required to place all three robots in shelters is 48.
 * <p>
 * Due to issues with signal interference, the Elves need to know what you get if you multiply together the minimum instructions required for each region. In this example, this product is 28 * 36 * 48 = 48384.
 * <p>
 * For each region, determine the minimum number of instructions required to move every robot in that region into its own shelter. What do you get if you multiply these values together?
 * <p>
 * Your puzzle answer was 34749388800.
 * <p>
 * The first half of this puzzle is complete! It provides one gold star: *
 * --- Part Two ---
 * <p>
 * Unfortunately, transmitting the instruction sequences you've proposed would generate too much interference and risk destabilizing the time crystals.
 * <p>
 * There is an alternative that could reduce the amount of transmitted data, but it's experimental and harder to use: broadcast mode.
 * <p>
 * In broadcast mode, you can no longer send instructions to a single robot. Instead, you can only send an instruction to all robots in a group. So, if you send a group an instruction to move right, every robot in the group will move right if it is able to do so (and will otherwise do nothing).
 * <p>
 * For each group, you need to find the minimum number of instructions required so that every robot is in a shelter at the same time. Robots don't all need to enter the shelter at the same time; robots can wait in shelters while other robots in the group finish their journey. However, robots still follow instructions while in a shelter; if a robot is in a shelter but receives an instruction it can follow, it will leave the shelter, and will need to be instructed to return to it.
 * <p>
 * Using broadcast mode, the group of robots in the first region of the above example can be moved into shelters after only 21 instructions. One way to achieve this is via RRRRDLLLLDDDDRRUURRDD:
 * <p>
 * Initial state:
 * ###################
 * #@#...#@....#@....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 1 (right):
 * ###################
 * #@#...#.@...#.@...#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 2 (right):
 * ###################
 * #@#...#..@..#..@..#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 3 (right):
 * ###################
 * #@#...#...@.#...@.#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 4 (right):
 * ###################
 * #@#...#....@#....@#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 5 (down):
 * ###################
 * #.#...#.....#....@#
 * #@#.#.#.###@#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 6 (left):
 * ###################
 * #.#...#.....#...@.#
 * #@#.#.#.###@#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 7 (left):
 * ###################
 * #.#...#.....#..@..#
 * #@#.#.#.###@#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 8 (left):
 * ###################
 * #.#...#.....#.@...#
 * #@#.#.#.###@#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 9 (left):
 * ###################
 * #.#...#.....#@....#
 * #@#.#.#.###@#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 10 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#@#####
 * #@..#.#.#.#@#.#...#
 * #.#####.#.#.#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 11 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#@#...#
 * #@#####.#.#@#.#.#.#
 * #....S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 12 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#@#.#.#
 * #@...S#...#@#...#S#
 * ###################
 * <p>
 * After instruction 13 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #@...S#...#@#@..#S#
 * ###################
 * <p>
 * After instruction 14 (right):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #.@..S#...#@#.@.#S#
 * ###################
 * <p>
 * After instruction 15 (right):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #..@.S#...#@#..@#S#
 * ###################
 * <p>
 * After instruction 16 (up):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#@#.#@#.#
 * #..@.S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 17 (up):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#@#.#@..#
 * #.#####.#.#.#.#.#.#
 * #..@.S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 18 (right):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#@#.#.@.#
 * #.#####.#.#.#.#.#.#
 * #...@S#...#S#...#S#
 * ###################
 * <p>
 * After instruction 19 (right):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#@#.#..@#
 * #.#####.#.#.#.#.#.#
 * #....@#...#S#...#S#
 * ###################
 * <p>
 * After instruction 20 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#@#.#.#@#
 * #....@#...#S#...#S#
 * ###################
 * <p>
 * After instruction 21 (down):
 * ###################
 * #.#...#.....#.....#
 * #.#.#.#.###.#.#####
 * #...#.#.#.#.#.#...#
 * #.#####.#.#.#.#.#.#
 * #....@#...#@#...#@#
 * ###################
 * <p>
 * In the second region of the example, the fewest instructions required to place all four robots in shelters is 16; one way to do this is by broadcasting the instruction sequence DDRRRRDDLLDRDRRR.
 * <p>
 * In the third region of the example, the fewest instructions required to place all three robots in shelters is 34; one way to do this is by broadcasting the instruction sequence RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD.
 * <p>
 * Using broadcast mode, for each region, determine the minimum number of instructions required to move every robot in that region into its own shelter. What do you get if you multiply these values together?
 */
public class Day10 implements AdventOfCodeSolution<Long> {
    @Override
    public Long handlePart1(Stream<String> input) {
        var grids = parseGrids(input);

        return grids.stream().mapToLong(grid -> {
                        var robots = grid.findValues('@');

                        robots.forEach(robot -> grid.set(robot, '.'));

                        return robots.stream()
                                     .map(robot -> {
                                         var foundStates = new HashMap<Coordinate, RobotStatePart1>();
                                         var start = new RobotStatePart1(robot, grid, foundStates);
                                         start.setDistance(0L);
                                         foundStates.put(robot, start);
                                         return start;
                                     })
                                     .mapToLong(
                                             start -> Dijkstra.findShortestDistance(List.of(start),
                                                                                    node -> ((RobotStatePart1) node).isAtShelter())
                                                              .orElseThrow(() -> new AssertionError("Eek!")).getDistance())
                                     .sum();
                    })
                    .reduce(1L, (left, right) -> left * right);
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        var grids = parseGrids(input);

        return grids.stream().mapToLong(grid -> {
                        var robots = grid.findValues('@');

                        robots.forEach(robot -> grid.set(robot, '.'));

                        var distanceGrid = createDistanceGrid(grid);

                        var shelters = new HashSet<>(grid.findValues('S'));

                        var foundStates = new HashMap<List<Coordinate>, RobotStatePart2>();
                        var start = new RobotStatePart2(robots, grid, distanceGrid, foundStates, shelters);
                        start.setDistance(0L);
                        foundStates.put(robots, start);

                        return Dijkstra.findShortestDistance(List.of(start), node -> ((RobotStatePart2) node).areAllAtShelter())
                                       .orElseThrow(() -> new AssertionError("Eek!"))
                                       .getDistance();
                    })
                    .reduce(1L, (left, right) -> left * right);
    }

    private List<Grid<Character>> parseGrids(Stream<String> input) {
        return input.gather(Gatherer.<String, List<String>, Grid<Character>>ofSequential(
                            ArrayList::new, (state, element, downstream) -> {
                                if (element.isBlank()) {
                                    var grid = GridFactory.createCharacterGridFromInput(state.stream());
                                    downstream.push(grid);
                                    state.clear();
                                } else {
                                    state.add(element);
                                }
                                return true;
                            }, (state, downstream) -> {
                                var grid = GridFactory.createCharacterGridFromInput(state.stream());
                                downstream.push(grid);
                            }))
                    .toList();
    }

    private Grid<Integer> createDistanceGrid(Grid<Character> grid) {
        var distanceGrid = new Grid<Integer>(grid.getStartx(), grid.getStarty(), grid.getEndx(), grid.getEndy());

        for (var wall : grid.findValues('#')) {
            distanceGrid.set(wall, -1);
        }

        for (var shelter : grid.findValues('S')) {
            distanceGrid.set(shelter, 0);

            var toVisit = new ArrayDeque<Coordinate>();
            toVisit.add(shelter);

            while (!toVisit.isEmpty()) {
                var current = toVisit.remove();
                var nextDistance = distanceGrid.get(current) + 1;

                for (var neighbor : current.getStraightNeighbours()) {
                    // Walls are -1 and visited cells already have a distance, so null means open and unvisited
                    if (distanceGrid.get(neighbor) == null) {
                        distanceGrid.set(neighbor, nextDistance);
                        toVisit.add(neighbor);
                    }
                }
            }
        }

        return distanceGrid;
    }

    private static class RobotStatePart1 extends Node<RobotStatePart1> {
        private final Coordinate currentRobotPoint;
        private final Grid<Character> grid;
        private final Map<Coordinate, RobotStatePart1> foundStates;

        private RobotStatePart1(Coordinate currentRobotPoint, Grid<Character> grid,
                                Map<Coordinate, RobotStatePart1> foundStates) {
            this.currentRobotPoint = currentRobotPoint;
            this.grid = grid;
            this.foundStates = foundStates;
        }

        @Override
        public Map<RobotStatePart1, Long> getNeighbors() {
            var neighbors = new HashMap<RobotStatePart1, Long>();
            for (var neighbor : currentRobotPoint.getStraightNeighbours()) {
                if (grid.get(neighbor) == '.' || grid.get(neighbor) == 'S') {
                    if (foundStates.containsKey(neighbor)) {
                        neighbors.put(foundStates.get(neighbor), 1L);
                    } else {
                        var next = new RobotStatePart1(neighbor, grid, foundStates);
                        foundStates.put(neighbor, next);
                        neighbors.put(next, 1L);
                    }
                }
            }
            return neighbors;
        }

        @Override
        public void printStateInformation() {
            grid.set(currentRobotPoint, '@');

            System.out.println(grid);

            grid.set(currentRobotPoint, '.');
        }

        public boolean isAtShelter() {
            return grid.get(currentRobotPoint) == 'S';
        }
    }

    private static class RobotStatePart2 extends Node<RobotStatePart2> {
        private final List<Coordinate> currentRobotPoints;
        private final Grid<Character> grid;
        private final Grid<Integer> distanceGrid;
        private final Map<List<Coordinate>, RobotStatePart2> foundStates;
        private final Set<Coordinate> shelters;
        private final int bound;

        private RobotStatePart2(List<Coordinate> currentRobotPoints, Grid<Character> grid, Grid<Integer> distanceGrid,
                                Map<List<Coordinate>, RobotStatePart2> foundStates, Set<Coordinate> shelters) {
            this.currentRobotPoints = currentRobotPoints;
            this.grid = grid;
            this.distanceGrid = distanceGrid;
            this.foundStates = foundStates;
            this.shelters = shelters;

            bound = currentRobotPoints.stream()
                                      .mapToInt(distanceGrid::get)
                                      .max().orElseThrow(() -> new AssertionError("Ook!"));
        }

        @Override
        public Map<RobotStatePart2, Long> getNeighbors() {
            var neighbors = new HashMap<RobotStatePart2, Long>();
            for (var direction : Direction.straightDirections()) {
                var nextRobotPoints = currentRobotPoints.stream()
                                                        .map(robotPoint -> {
                                                            var next = robotPoint.getNeighbor(direction);
                                                            if (grid.get(next) != '.' && grid.get(next) != 'S') {
                                                                return robotPoint;
                                                            }
                                                            return next;
                                                        })
                                                        .toList();
                if (foundStates.containsKey(nextRobotPoints)) {
                    neighbors.put(foundStates.get(nextRobotPoints), 1L);
                } else {
                    RobotStatePart2 next =
                            new RobotStatePart2(nextRobotPoints, grid, distanceGrid, foundStates, shelters);
                    neighbors.put(next, 1L);
                    foundStates.put(nextRobotPoints, next);
                }
            }

            return neighbors;
        }

        @Override
        public void printStateInformation() {

        }

        @Override
        public int compareTo(RobotStatePart2 o) {
            var comparedWithBound = Long.compare(getDistance() + bound, o.getDistance() + o.bound);
            return comparedWithBound != 0 ? comparedWithBound : Integer.compare(bound, o.bound);
        }

        public boolean areAllAtShelter() {
            return bound == 0;
        }
    }
}
