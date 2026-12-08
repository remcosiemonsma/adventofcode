package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.model.Coordinate;

import java.math.BigInteger;
import java.util.HashMap;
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
        var solver = new LinearSolver();

        input.map(this::parseEquation)
                .forEach(solver::add);

        var x = solver.resolve("X");

        if (!x.isConstant()) {
            throw new AssertionError("X still depends on unknown locations: " + x.terms().keySet());
        }

        return x.x().toIntegerString() + "," + x.y().toIntegerString();
    }

    /**
     * Every instruction is a linear equation over the locations. With all locations moved to the left side:
     *
     *     X is at 123,456        ->  X         = (123,456)
     *     Y is -2,+8 from X      ->  Y - X     = (-2,+8)
     *     Z is between X and Y   ->  2Z - X - Y = (0,0)
     *
     * Which side of the instruction a location is on no longer matters this way.
     */
    private Expression parseEquation(String line) {
        var fixedLocationMatcher = FIXED_LOCATION_PATTERN.matcher(line);
        if (fixedLocationMatcher.matches()) {
            return Expression.constant(Fraction.of(Long.parseLong(fixedLocationMatcher.group(2))),
                            Fraction.of(Long.parseLong(fixedLocationMatcher.group(3))))
                    .plus(Expression.variable(fixedLocationMatcher.group(1)), Fraction.ONE.negate())
                    .times(Fraction.ONE.negate());
        }
        var relativeLocationMatcher = RELATIVE_LOCATION_PATTERN.matcher(line);
        if (relativeLocationMatcher.matches()) {
            return Expression.constant(Fraction.of(Long.parseLong(relativeLocationMatcher.group(2))),
                            Fraction.of(Long.parseLong(relativeLocationMatcher.group(3))))
                    .plus(Expression.variable(relativeLocationMatcher.group(1)), Fraction.ONE.negate())
                    .plus(Expression.variable(relativeLocationMatcher.group(4)), Fraction.ONE)
                    .times(Fraction.ONE.negate());
        }
        var betweenLocationMatcher = BETWEEN_LOCATION_PATTERN.matcher(line);
        if (betweenLocationMatcher.matches()) {
            return Expression.variable(betweenLocationMatcher.group(1)).times(Fraction.of(2))
                    .plus(Expression.variable(betweenLocationMatcher.group(2)), Fraction.ONE.negate())
                    .plus(Expression.variable(betweenLocationMatcher.group(3)), Fraction.ONE.negate());
        }
        throw new AssertionError("Eek!");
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

    /**
     * Solves the equations by substitution (Gaussian elimination). Every equation that is added is first rewritten
     * in terms of the locations that are still unknown, and then used to express one of those unknowns in terms of
     * the others. A location is fully known as soon as nothing unknown is left in its expression.
     */
    private static class LinearSolver {
        private final Map<String, Expression> solved = new HashMap<>();

        /**
         * @param equation an expression which must be equal to 0,0
         */
        void add(Expression equation) {
            var reduced = substitute(equation);

            if (reduced.terms().isEmpty()) {
                if (!reduced.x().isZero() || !reduced.y().isZero()) {
                    throw new AssertionError("Instructions contradict each other");
                }
                // Nothing new, this instruction could already be derived from the earlier ones.
                return;
            }

            // a*V + rest = 0  ->  V = rest * (-1/a)
            var term = reduced.terms().entrySet().iterator().next();
            var variable = term.getKey();
            var coefficient = term.getValue();

            solved.put(variable, reduced.without(variable).times(Fraction.ONE.negate().divide(coefficient)));
        }

        Expression resolve(String variable) {
            var resolved = substitute(Expression.variable(variable));
            if (solved.containsKey(variable)) {
                solved.put(variable, resolved);
            }
            return resolved;
        }

        /**
         * Replaces every solved location in the expression by its own expression. A location is only ever expressed
         * in locations that were unsolved at the time, so this always terminates.
         */
        private Expression substitute(Expression expression) {
            var result = expression;
            var changed = true;
            while (changed) {
                changed = false;
                for (var variable : List.copyOf(result.terms().keySet())) {
                    var replacement = solved.get(variable);
                    // An earlier substitution in this round may have cancelled this location out already.
                    var coefficient = result.terms().get(variable);
                    if (replacement != null && coefficient != null) {
                        result = result.without(variable).plus(replacement, coefficient);
                        changed = true;
                    }
                }
            }
            return result;
        }
    }

    /**
     * x,y + sum of (coefficient * location)
     */
    private record Expression(Fraction x, Fraction y, Map<String, Fraction> terms) {
        static Expression constant(Fraction x, Fraction y) {
            return new Expression(x, y, Map.of());
        }

        static Expression variable(String id) {
            return new Expression(Fraction.ZERO, Fraction.ZERO, Map.of(id, Fraction.ONE));
        }

        boolean isConstant() {
            return terms.isEmpty();
        }

        /**
         * @return this + other * factor
         */
        Expression plus(Expression other, Fraction factor) {
            var newTerms = new HashMap<>(terms);
            other.terms.forEach((id, coefficient) -> {
                var sum = newTerms.getOrDefault(id, Fraction.ZERO).add(coefficient.multiply(factor));
                if (sum.isZero()) {
                    newTerms.remove(id);
                } else {
                    newTerms.put(id, sum);
                }
            });
            return new Expression(x.add(other.x.multiply(factor)), y.add(other.y.multiply(factor)), newTerms);
        }

        Expression times(Fraction factor) {
            return constant(Fraction.ZERO, Fraction.ZERO).plus(this, factor);
        }

        Expression without(String id) {
            var newTerms = new HashMap<>(terms);
            newTerms.remove(id);
            return new Expression(x, y, newTerms);
        }
    }

    /**
     * Exact fraction, always normalized with a positive denominator. Halving and substituting would lose precision
     * with ints or doubles.
     */
    private record Fraction(BigInteger numerator, BigInteger denominator) {
        static final Fraction ZERO = of(0);
        static final Fraction ONE = of(1);

        Fraction {
            if (denominator.signum() == 0) {
                throw new ArithmeticException("Division by zero");
            }
            if (denominator.signum() < 0) {
                numerator = numerator.negate();
                denominator = denominator.negate();
            }
            var gcd = numerator.gcd(denominator);
            numerator = numerator.divide(gcd);
            denominator = denominator.divide(gcd);
        }

        static Fraction of(long value) {
            return new Fraction(BigInteger.valueOf(value), BigInteger.ONE);
        }

        Fraction add(Fraction other) {
            return new Fraction(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                    denominator.multiply(other.denominator));
        }

        Fraction multiply(Fraction other) {
            return new Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
        }

        Fraction divide(Fraction other) {
            return new Fraction(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
        }

        Fraction negate() {
            return new Fraction(numerator.negate(), denominator);
        }

        boolean isZero() {
            return numerator.signum() == 0;
        }

        String toIntegerString() {
            if (!denominator.equals(BigInteger.ONE)) {
                throw new AssertionError("Not a whole number: " + numerator + "/" + denominator);
            }
            return numerator.toString();
        }
    }
}
