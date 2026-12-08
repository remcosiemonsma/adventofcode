package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.model.Coordinate;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day7 implements AdventOfCodeSolution<String> {
    private final Pattern FIXED_LOCATION_PATTERN = Pattern.compile("(\\w+) is at (\\d+),(\\d+)");
    private final Pattern RELATIVE_LOCATION_PATTERN = Pattern.compile("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)");
    private final Pattern BETWEEN_LOCATION_PATTERN = Pattern.compile("(\\w+) is between (\\w+) and (\\w+)");

    @Override
    public String handlePart1(Stream<String> input) {
        var points = input.map(this::parseLine)
                .collect(Collectors.groupingBy(Point::getId));

        points.values().forEach(points1 -> points1.forEach(point -> point.setPoints(points)));

        var shovel = points.get("SHOVEL").getFirst();

        return shovel.getLocation().x() + "," + shovel.getLocation().y();
    }

    @Override
    public String handlePart2(Stream<String> input) {
        return "";
    }

    private Point parseLine(String line) {
        var fixedLocationMatcher = FIXED_LOCATION_PATTERN.matcher(line);
        if (fixedLocationMatcher.matches()) {
            return new FixedLocation(fixedLocationMatcher.group(1),
                    new Coordinate(Integer.parseInt(fixedLocationMatcher.group(2)),
                            Integer.parseInt(fixedLocationMatcher.group(3))));
        }
        var relativeLocationMatcher = RELATIVE_LOCATION_PATTERN.matcher(line);
        if (relativeLocationMatcher.matches()) {
            return new RelativeLocation(relativeLocationMatcher.group(1),
                    relativeLocationMatcher.group(4),
                    new Offset(Integer.parseInt(relativeLocationMatcher.group(2)),
                            Integer.parseInt(relativeLocationMatcher.group(3))));
        }
        var betweenLocationMatcher = BETWEEN_LOCATION_PATTERN.matcher(line);
        if (betweenLocationMatcher.matches()) {
            return new BetweenLocation(betweenLocationMatcher.group(1),
                    betweenLocationMatcher.group(2),
                    betweenLocationMatcher.group(3));
        }
        throw new AssertionError("Eek!");
    }

    private interface Point {
        String getId();
        Coordinate getLocation();
        void setPoints(Map<String, List<Point>> points);
    }

    private static class FixedLocation implements Point {
        private final String id;
        private final Coordinate location;

        private FixedLocation(String id, Coordinate location) {
            this.id = id;
            this.location = location;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public Coordinate getLocation() {
            return location;
        }

        public void setPoints(Map<String, List<Point>> points) {}

        @Override
        public String toString() {
            return "FixedLocation{" +
                    "id='" + id + '\'' +
//                    ", location=" + location +
                    '}';
        }
    }

    private static class RelativeLocation implements Point {
        private final String id;
        private final String otherPointId;
        private final Offset offset;
        private Map<String, List<Point>> points;
        private Coordinate location;

        private RelativeLocation(String id, String otherPointId, Offset offset) {
            this.id = id;
            this.otherPointId = otherPointId;
            this.offset = offset;
        }

        @Override
        public String getId() {
            return id;
        }

        public void setPoints(Map<String, List<Point>> points) {
            this.points = points;
        }

        @Override
        public Coordinate getLocation() {
            if (location == null) {
                var otherPoints = points.get(otherPointId);

                Coordinate otherLocation;
                if (otherPoints.size() > 1) {
                    if (otherPoints.stream().anyMatch(FixedLocation.class::isInstance)) {
                        otherLocation = otherPoints.stream().filter(FixedLocation.class::isInstance).findFirst().orElseThrow().getLocation();
                    } else {
                        System.out.println("Help from relative: " + id);
                        otherLocation = otherPoints.getFirst().getLocation();
                    }
                } else {
                    otherLocation = otherPoints.getFirst().getLocation();
                }

                location = new Coordinate(otherLocation.x() + offset.xOffset(), otherLocation.y() + offset.yOffset());
            }

            return location;
        }

        @Override
        public String toString() {
            return "RelativeLocation{" +
                    "id='" + id + '\'' +
//                    ", location=" + getLocation() +
                    '}';
        }
    }

    private static class BetweenLocation implements Point {
        private final String id;
        private final String firstPointId;
        private final String secondPointId;
        private Map<String, List<Point>> points;
        private Coordinate location;

        private BetweenLocation(String id, String firstPointId, String secondPointId) {
            this.id = id;
            this.firstPointId = firstPointId;
            this.secondPointId = secondPointId;
        }

        @Override
        public String getId() {
            return id;
        }

        public void setPoints(Map<String, List<Point>> points) {
            this.points = points;
        }

        @Override
        public Coordinate getLocation() {
            if (location == null) {
                var firstPoints = points.get(firstPointId);
                var secondPoints = points.get(secondPointId);
                Coordinate firstLocation;
                Coordinate secondLocation;

                if (firstPoints.size() > 1) {
                    if (firstPoints.stream().anyMatch(FixedLocation.class::isInstance)) {
                        firstLocation = firstPoints.stream().filter(FixedLocation.class::isInstance).findFirst().orElseThrow().getLocation();
                    } else {
                        System.out.println("Help from between: " + id);
                        firstLocation = firstPoints.getFirst().getLocation();
                    }
                } else {
                    firstLocation = firstPoints.getFirst().getLocation();
                }

                if (secondPoints.size() > 1) {
                    if (secondPoints.stream().anyMatch(FixedLocation.class::isInstance)) {
                        secondLocation = secondPoints.stream().filter(FixedLocation.class::isInstance).findFirst().orElseThrow().getLocation();
                    } else {
                        System.out.println("Help from between: " + id);
                        secondLocation = secondPoints.getFirst().getLocation();
                    }
                } else {
                    secondLocation = secondPoints.getFirst().getLocation();
                }

                var diffX = Math.abs(firstLocation.x() - secondLocation.x()) / 2;
                var diffY = Math.abs(firstLocation.y() - secondLocation.y()) / 2;

                var largestX = Math.max(firstLocation.x(), secondLocation.x());
                var largestY = Math.max(firstLocation.y(), secondLocation.y());

                var newX = largestX - diffX;
                var newY = largestY - diffY;

                location = new Coordinate(newX, newY);
            }

            return location;
        }

        @Override
        public String toString() {
            return "betweenLocation{" +
                    "id='" + id + '\'' +
//                    ", location=" + getLocation() +
                    '}';
        }
    }

    private record Offset(int xOffset, int yOffset) {
    }
}
