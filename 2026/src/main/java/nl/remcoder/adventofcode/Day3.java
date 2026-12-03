package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.GridFactory;
import nl.remcoder.adventofcode.library.model.Coordinate;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day3 implements AdventOfCodeSolution<Integer> {
    @Override
    public Integer handlePart1(Stream<String> input) {
        var grid = GridFactory.createCharacterGridFromInput(input);

        var trees = grid.findValues('#');

        var treesByX = trees.stream().collect(Collectors.groupingBy(Coordinate::x));

        var squares = new HashSet<Set<Coordinate>>();

        for (var tree : trees) {
            var treesOnSameX = treesByX.get(tree.x());
            for (var xtree : treesOnSameX) {
                if (!xtree.equals(tree)) {
                    var distance = tree.getDistanceTo(xtree);
                    if (distance > 0 && tree.x() + distance <= grid.getEndx()) {
                        var ytree = new Coordinate(tree.x() + distance, tree.y());
                        if (grid.get(ytree) == '#') {
                            if (grid.get(ytree.x(), xtree.y()) == '#') {
                                squares.add(Set.of(tree, xtree, ytree, new Coordinate(ytree.x(), xtree.y())));
                            }
                        }
                    }
                }
            }
        }

        return squares.size();
    }

    @Override
    public Integer handlePart2(Stream<String> input) {
        var grid = GridFactory.createCharacterGridFromInput(input);

        var trees = grid.findValues('#');

        var squares = new HashSet<Set<Coordinate>>();

        for (var tree : trees) {
            for (var other : trees) {
                if (tree.equals(other)) {
                    continue;
                }

                var xDistance = other.x() - tree.x();
                var yDistance = other.y() - tree.y();

                if (xDistance >= 0 && yDistance >= 0) {
                    var newX = tree.x() - yDistance;
                    var newY = tree.y() + xDistance;
                    var lowerLeft = new Coordinate(newX, newY);
                    var lowerRight = new Coordinate(newX + xDistance, newY + yDistance);

                    if (grid.isCoordinateInGrid(lowerLeft) && grid.isCoordinateInGrid(lowerRight) && grid.get(lowerLeft) == '#' && grid.get(lowerRight) == '#') {
                        squares.add(Set.of(tree, other, lowerLeft, lowerRight));
                    }
                }
            }
        }

        return squares.size();
    }
}
