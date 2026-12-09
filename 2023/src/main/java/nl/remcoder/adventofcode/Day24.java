package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Optional;
import java.util.stream.Stream;

public class Day24 implements AdventOfCodeSolution<Long> {
    private long minIntersectionPoint;
    private long maxIntersectionPoint;

    public void setMinIntersectionPoint(long minIntersectionPoint) {
        this.minIntersectionPoint = minIntersectionPoint;
    }

    public void setMaxIntersectionPoint(long maxIntersectionPoint) {
        this.maxIntersectionPoint = maxIntersectionPoint;
    }

    @Override
    public Long handlePart1(Stream<String> input) {
        var hailStones = input.map(this::mapHailStone)
                              .toList();

        var amountCollide = 0L;

        for (int i = 0; i < hailStones.size(); i++) {
            HailStone hailStone = hailStones.get(i);
            for (int j = i + 1; j < hailStones.size(); j++) {
                if (doHailStonesCollideInFuture(hailStone, hailStones.get(j))) {
                    amountCollide++;
                }
            }
        }

        return amountCollide;
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        var hailStones = input.map(this::mapHailStone)
                              .toList();

        //Three hailstones are enough to pin down the rock, but an unlucky trio (parallel paths for instance) gives no
        //unique answer, in that case just try the next trio.
        for (var i = 0; i + 2 < hailStones.size(); i++) {
            var rock = findRock(hailStones.get(i), hailStones.get(i + 1), hailStones.get(i + 2));
            if (rock.isPresent()) {
                var position = rock.get();
                return position[0].add(position[1]).add(position[2]).longValueExact();
            }
        }

        throw new AssertionError("Eek!");
    }

    /**
     * Finds the rock (position P, velocity V) that hits all three hailstones.
     * <p>
     * The rock hits hailstone i (position p, velocity v) at time t when P + t * V = p + t * v, or rewritten:
     * P - p = -t * (V - v). So (P - p) and (V - v) point along the same line, which means their cross product is 0:
     * <pre>(P - p) x (V - v) = 0   ->   P x V - P x v - p x V + p x v = 0</pre>
     * The only part where two unknowns are multiplied is P x V, and that part is the same for every hailstone. So
     * subtracting the equation of hailstone j from the one of hailstone i removes it:
     * <pre>P x (vi - vj) + (pi - pj) x V = pi x vi - pj x vj</pre>
     * Every pair of hailstones gives 3 of these plain linear equations (one per axis). Two pairs give 6 equations
     * for the 6 unknowns Px, Py, Pz, Vx, Vy, Vz, which can be solved by elimination.
     *
     * @return the first six values of the solution are Px, Py, Pz, Vx, Vy, Vz, empty when these hailstones do not
     * lead to exactly one whole numbered rock
     */
    private Optional<BigInteger[]> findRock(HailStone first, HailStone second, HailStone third) {
        var equations = new BigInteger[6][];

        System.arraycopy(createEquations(first, second), 0, equations, 0, 3);
        System.arraycopy(createEquations(first, third), 0, equations, 3, 3);

        return solve(equations);
    }

    /**
     * Each equation is a row of 7 numbers: the amount of Px, Py, Pz, Vx, Vy and Vz on the left of the equals sign,
     * followed by the number on the right of it.
     */
    private BigInteger[][] createEquations(HailStone a, HailStone b) {
        var dvx = a.vx() - b.vx();
        var dvy = a.vy() - b.vy();
        var dvz = a.vz() - b.vz();
        var dpx = a.x() - b.x();
        var dpy = a.y() - b.y();
        var dpz = a.z() - b.z();

        var crossA = cross(a);
        var crossB = cross(b);

        return new BigInteger[][]{
                toRow(0, dvz, -dvy, 0, -dpz, dpy, crossA[0].subtract(crossB[0])),
                toRow(-dvz, 0, dvx, dpz, 0, -dpx, crossA[1].subtract(crossB[1])),
                toRow(dvy, -dvx, 0, -dpy, dpx, 0, crossA[2].subtract(crossB[2]))
        };
    }

    private BigInteger[] toRow(long px, long py, long pz, long vx, long vy, long vz, BigInteger result) {
        return new BigInteger[]{BigInteger.valueOf(px), BigInteger.valueOf(py), BigInteger.valueOf(pz),
                                BigInteger.valueOf(vx), BigInteger.valueOf(vy), BigInteger.valueOf(vz), result};
    }

    /**
     * The cross product of the position and the velocity of a hailstone, with BigIntegers since the positions are
     * too large to multiply safely as longs.
     */
    private BigInteger[] cross(HailStone hailStone) {
        var x = BigInteger.valueOf(hailStone.x());
        var y = BigInteger.valueOf(hailStone.y());
        var z = BigInteger.valueOf(hailStone.z());
        var vx = BigInteger.valueOf(hailStone.vx());
        var vy = BigInteger.valueOf(hailStone.vy());
        var vz = BigInteger.valueOf(hailStone.vz());

        return new BigInteger[]{y.multiply(vz).subtract(z.multiply(vy)),
                                z.multiply(vx).subtract(x.multiply(vz)),
                                x.multiply(vy).subtract(y.multiply(vx))};
    }

    /**
     * Solves the equations by elimination: for every unknown pick an equation that contains it and use that one to
     * remove the unknown from all the other equations. In the end every equation has a single unknown left.
     * <p>
     * To remove an unknown both rows are multiplied instead of divided, so everything stays a whole number and
     * there are no rounding errors.
     */
    private Optional<BigInteger[]> solve(BigInteger[][] equations) {
        var unknowns = equations.length;

        for (var unknown = 0; unknown < unknowns; unknown++) {
            var pivot = unknown;
            while (pivot < unknowns && equations[pivot][unknown].signum() == 0) {
                pivot++;
            }
            if (pivot == unknowns) {
                //None of the remaining equations has this unknown, so there is no single solution
                return Optional.empty();
            }

            var pivotRow = equations[pivot];
            equations[pivot] = equations[unknown];
            equations[unknown] = pivotRow;

            for (var other = 0; other < unknowns; other++) {
                if (other != unknown && equations[other][unknown].signum() != 0) {
                    equations[other] = eliminate(equations[other], pivotRow, unknown);
                }
            }
        }

        var solution = new BigInteger[unknowns];
        for (var unknown = 0; unknown < unknowns; unknown++) {
            var divided = equations[unknown][unknowns].divideAndRemainder(equations[unknown][unknown]);
            if (divided[1].signum() != 0) {
                //The rock has to start on a whole numbered position with a whole numbered velocity
                return Optional.empty();
            }
            solution[unknown] = divided[0];
        }

        return Optional.of(solution);
    }

    private BigInteger[] eliminate(BigInteger[] row, BigInteger[] pivotRow, int unknown) {
        var result = new BigInteger[row.length];
        var divisor = BigInteger.ZERO;

        for (var i = 0; i < row.length; i++) {
            result[i] = row[i].multiply(pivotRow[unknown]).subtract(pivotRow[i].multiply(row[unknown]));
            divisor = divisor.gcd(result[i]);
        }

        //Dividing the whole equation by what all its numbers have in common keeps the numbers small
        if (divisor.signum() != 0) {
            for (var i = 0; i < result.length; i++) {
                result[i] = result[i].divide(divisor);
            }
        }

        return result;
    }

    private boolean doHailStonesCollideInFuture(HailStone hailStone1, HailStone hailStone2) {
        var x1 = hailStone1.x();
        var y1 = hailStone1.y();
        var x2 = hailStone1.x() + hailStone1.vx();
        var y2 = hailStone1.y() + hailStone1.vy();
        var x3 = hailStone2.x();
        var y3 = hailStone2.y();
        var x4 = hailStone2.x() + hailStone2.vx();
        var y4 = hailStone2.y() + hailStone2.vy();

        var denominator = hailStone1.vx() * hailStone2.vy() - hailStone1.vy() * hailStone2.vx();

        if (denominator == 0) {
            if (hailStone1.x() == hailStone2.x() && hailStone1.y() == hailStone2.y()) {
                System.out.println("Peep");
            }
            return false;
        }

        //The bigdecimals here implement this formula, it does not work with longs due to overflows
        //var py = ((x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4)) / (double) denominator;
        //var px = ((x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4)) / (double) denominator;

        var bdx1muly2 = BigDecimal.valueOf(x1).multiply(BigDecimal.valueOf(y2));
        var bdy1mulx2 = BigDecimal.valueOf(y1).multiply(BigDecimal.valueOf(x2));
        var bdx3subx4 = BigDecimal.valueOf(x3).subtract(BigDecimal.valueOf(x4));

        var bdx1subx2 = BigDecimal.valueOf(x1).subtract(BigDecimal.valueOf(x2));
        var bdx3muly4 = BigDecimal.valueOf(x3).multiply(BigDecimal.valueOf(y4));
        var bdy3mulx4 = BigDecimal.valueOf(y3).multiply(BigDecimal.valueOf(x4));

        var bdy3suby4 = BigDecimal.valueOf(y3).subtract(BigDecimal.valueOf(y4));
        var bdy1suby2 = BigDecimal.valueOf(y1).subtract(BigDecimal.valueOf(y2));

        var xPart1 = bdx1muly2.subtract(bdy1mulx2).multiply(bdx3subx4);
        var xPart2 = bdx1subx2.multiply(bdx3muly4.subtract(bdy3mulx4));

        var yPart1 = bdx1muly2.subtract(bdy1mulx2).multiply(bdy3suby4);
        var yPart2 = bdy1suby2.multiply(bdx3muly4.subtract(bdy3mulx4));

        var px = xPart1.subtract(xPart2).divide(BigDecimal.valueOf(denominator), new MathContext(20)).doubleValue();
        var py = yPart1.subtract(yPart2).divide(BigDecimal.valueOf(denominator), new MathContext(20)).doubleValue();


        if (isCollisionInPast(px, hailStone1) | isCollisionInPast(px, hailStone2)) {
            return false;
        }

        if (px < minIntersectionPoint || py < minIntersectionPoint ||
            px > maxIntersectionPoint || py > maxIntersectionPoint) {
            return false;
        } else {
            return true;
        }
    }

    private boolean isCollisionInPast(double px, HailStone hailStone) {
        var t = (px - hailStone.x()) / hailStone.vx();
        return t < 0;
    }

    private HailStone mapHailStone(String line) {
        var firstSplit = line.split(" @ ");
        var pointSplit = firstSplit[0].split(", ");
        var velocitySplit = firstSplit[1].split(", ");

        return new HailStone(Long.parseLong(pointSplit[0]),
                             Long.parseLong(pointSplit[1]),
                             Long.parseLong(pointSplit[2]),
                             Long.parseLong(velocitySplit[0]),
                             Long.parseLong(velocitySplit[1]),
                             Long.parseLong(velocitySplit[2]));
    }

    private record HailStone(long x, long y, long z, long vx, long vy, long vz) {}
}
