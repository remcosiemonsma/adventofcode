package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.BiAdventOfCodeSolution;
import nl.remcoder.adventofcode.library.model.Coordinate;
import nl.remcoder.adventofcode.library.model.Direction;
import nl.remcoder.adventofcode.library.model.Grid;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Day6 implements BiAdventOfCodeSolution<Integer, String> {
    private Coordinate wantedCoordinate1 = new Coordinate(47, 30);
    private Coordinate wantedCoordinate2 = new Coordinate(29, 59);
    private Coordinate wantedCoordinate3 = new Coordinate(56, 35);
    private int wantedId = 2026;

    @Override
    public Integer handlePart1(Stream<String> input) {
        var grid = buildGrid(input);

        return grid.get(grid.getEndx() / 2, grid.getEndy() / 2).id();
    }

    @Override
    public String handlePart2(Stream<String> input) {
        var grid = buildGrid(input);

        var actualCoordinate1 = grid.findValue(new Light(1, null)).orElseThrow(() -> new AssertionError("Ook!"));
        var actualCoordinate2 = grid.findValue(new Light(2, null)).orElseThrow(() -> new AssertionError("Ook!"));
        var actualCoordinate3 = grid.findValue(new Light(3, null)).orElseThrow(() -> new AssertionError("Ook!"));

        var lightsArray = grid.toArray(Light.class);

        var rotations = 0;
        var rotatedGrid = grid;
        while ((actualCoordinate1.x() - actualCoordinate2.x() != wantedCoordinate1.x() - wantedCoordinate2.x() ||
                actualCoordinate1.x() - actualCoordinate3.x() != wantedCoordinate1.x() - wantedCoordinate3.x() ||
                actualCoordinate2.x() - actualCoordinate3.x() != wantedCoordinate2.x() - wantedCoordinate3.x() ||
                actualCoordinate1.y() - actualCoordinate2.y() != wantedCoordinate1.y() - wantedCoordinate2.y() ||
                actualCoordinate1.y() - actualCoordinate3.y() != wantedCoordinate1.y() - wantedCoordinate3.y() ||
                actualCoordinate2.y() - actualCoordinate3.y() != wantedCoordinate2.y() - wantedCoordinate3.y()) &&
                rotations < 4) {
            lightsArray = rotateRight(lightsArray);
            rotatedGrid = new Grid<>(lightsArray);

            actualCoordinate1 = rotatedGrid.findValue(new Light(1, null)).orElseThrow(() -> new AssertionError("Ook!"));
            actualCoordinate2 = rotatedGrid.findValue(new Light(2, null)).orElseThrow(() -> new AssertionError("Ook!"));
            actualCoordinate3 = rotatedGrid.findValue(new Light(3, null)).orElseThrow(() -> new AssertionError("Ook!"));

            rotations++;
        }

        if (rotations == 4) {
            lightsArray = flipUpsideDown(lightsArray);

            rotatedGrid = new Grid<>(lightsArray);
            actualCoordinate1 = rotatedGrid.findValue(new Light(1, null)).orElseThrow(() -> new AssertionError("Ook!"));
            actualCoordinate2 = rotatedGrid.findValue(new Light(2, null)).orElseThrow(() -> new AssertionError("Ook!"));
            actualCoordinate3 = rotatedGrid.findValue(new Light(3, null)).orElseThrow(() -> new AssertionError("Ook!"));

            rotations = 0;
            while ((actualCoordinate1.x() - actualCoordinate2.x() != wantedCoordinate1.x() - wantedCoordinate2.x() ||
                    actualCoordinate1.x() - actualCoordinate3.x() != wantedCoordinate1.x() - wantedCoordinate3.x() ||
                    actualCoordinate2.x() - actualCoordinate3.x() != wantedCoordinate2.x() - wantedCoordinate3.x() ||
                    actualCoordinate1.y() - actualCoordinate2.y() != wantedCoordinate1.y() - wantedCoordinate2.y() ||
                    actualCoordinate1.y() - actualCoordinate3.y() != wantedCoordinate1.y() - wantedCoordinate3.y() ||
                    actualCoordinate2.y() - actualCoordinate3.y() != wantedCoordinate2.y() - wantedCoordinate3.y()) &&
                    rotations < 4) {
                lightsArray = rotateRight(lightsArray);
                rotatedGrid = new Grid<>(lightsArray);

                actualCoordinate1 = rotatedGrid.findValue(new Light(1, null)).orElseThrow(() -> new AssertionError("Ook!"));
                actualCoordinate2 = rotatedGrid.findValue(new Light(2, null)).orElseThrow(() -> new AssertionError("Ook!"));
                actualCoordinate3 = rotatedGrid.findValue(new Light(3, null)).orElseThrow(() -> new AssertionError("Ook!"));

                rotations++;
            }
        }

        var xMove = wantedCoordinate1.x() - actualCoordinate1.x();
        var yMove = wantedCoordinate1.y() - actualCoordinate1.y();

        var checkCoordinate = rotatedGrid.findValue(new Light(wantedId, null)).orElseThrow(() -> new AssertionError("Aak!"));

        return checkCoordinate.x() + xMove + "," + (checkCoordinate.y() + yMove);
    }

    private static Grid<Light> buildGrid(Stream<String> input) {
        var lights = parseLights(input);

        var corner = lights.values()
                .stream()
                .filter(light -> light.connections().size() == 2)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Eek!"));

        corner.place();

        var grid = new Grid<Light>(0, 0, 500, 500);

        var point = new Coordinate(0, 0);
        var direction = Direction.RIGHT;

        grid.set(0, 0, corner);

        var next = corner.connections().stream().findFirst().orElseThrow(() -> new AssertionError("Ook!"));

        while (next.connections().size() == 3) {
            point = point.getNeighbor(direction);
            grid.set(point, next);
            next.place();
            next = next.connections.stream()
                    .filter(Predicate.not(Light::isPlaced))
                    .filter(light -> light.connections().size() < 4)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Aak!"));
        }

        point = point.getNeighbor(direction);
        grid.set(point, next);
        next.place();

        next = next.connections.stream()
                .filter(Predicate.not(Light::isPlaced))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Iik!"));

        while (next.connections().size() != 2) {
            direction = direction.flip();
            point = point.below();
            grid.set(point, next);
            next.place();

            var connectingPoint = point.getNeighbor(direction).above();
            next = next.connections().stream()
                    .filter(Predicate.not(Light::isPlaced))
                    .filter(light -> {
                        var other = grid.get(connectingPoint);
                        return light.connections().contains(other);
                    })
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Uuk!"));

            while (next.connections().size() == 4) {
                point = point.getNeighbor(direction);
                grid.set(point, next);
                next.place();

                var connectingPoint1 = point.getNeighbor(direction).above();
                next = next.connections().stream()
                        .filter(Predicate.not(Light::isPlaced))
                        .filter(light -> {
                            var other = grid.get(connectingPoint1);
                            return light.connections().contains(other);
                        })
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("Uuk!"));
            }

            point = point.getNeighbor(direction);
            grid.set(point, next);
            next.place();

            next = next.connections.stream()
                    .filter(Predicate.not(Light::isPlaced))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Uuk!"));
        }

        direction = direction.flip();
        point = point.below();
        grid.set(point, next);
        next.place();

        next = next.connections.stream()
                .filter(Predicate.not(Light::isPlaced))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Uuk!"));

        while (next.connections().size() == 3) {
            point = point.getNeighbor(direction);
            grid.set(point, next);
            next.place();
            next = next.connections.stream()
                    .filter(Predicate.not(Light::isPlaced))
                    .filter(light -> light.connections().size() < 4)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Aak!"));
        }

        point = point.getNeighbor(direction);
        grid.set(point, next);
        next.place();

        grid.calculateSize();

        return grid;
    }

    private static HashMap<Integer, Light> parseLights(Stream<String> input) {
        var lights = new HashMap<Integer, Light>();

        input.forEach(s -> {
            var first = s.split("-");
            var second = first[1].split(",");

            var light = lights.computeIfAbsent(Integer.parseInt(first[0]), id -> new Light(id, new HashSet<>()));

            Arrays.stream(second)
                    .map(Integer::parseInt)
                    .map(id -> lights.computeIfAbsent(id, _ -> new Light(id, new HashSet<>())))
                    .forEach(otherLight -> {
                        light.connections().add(otherLight);
                        otherLight.connections().add(light);
                    });
        });
        return lights;
    }

    public void setWantedCoordinate1(Coordinate wantedCoordinate1) {
        this.wantedCoordinate1 = wantedCoordinate1;
    }

    public void setWantedCoordinate2(Coordinate wantedCoordinate2) {
        this.wantedCoordinate2 = wantedCoordinate2;
    }

    public void setWantedCoordinate3(Coordinate wantedCoordinate3) {
        this.wantedCoordinate3 = wantedCoordinate3;
    }

    public void setWantedId(int wantedId) {
        this.wantedId = wantedId;
    }

    private static final class Light {
        private final int id;
        private final Set<Light> connections;
        private boolean placed = false;

        private Light(int id, Set<Light> connections) {
            this.id = id;
            this.connections = connections;
        }

        public int id() {
            return id;
        }

        public Set<Light> connections() {
            return connections;
        }

        public boolean isPlaced() {
            return placed;
        }

        public void place() {
            this.placed = true;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Light light = (Light) o;
            return id == light.id;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "" + id;
        }
    }

    private static Light[][] rotateRight(Light[][] lights) {
        var size = lights.length;
        var ret = new Light[size][size];

        for (var i = 0; i < size; ++i) {
            for (var j = 0; j < size; ++j) {
                ret[i][j] = lights[size - j - 1][i];
            }
        }

        return ret;
    }

    private Light[][] flipUpsideDown(Light[][] lights) {
        var newArray = new Light[lights.length][];
        for (var i = 0; i < lights.length; i++) {
            newArray[i] = lights[lights.length - 1 - i];
        }
        return newArray;
    }
}
