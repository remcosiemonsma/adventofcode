package nl.remcoder.adventofcode.library.model;

import java.util.*;

public record Coordinate(int x, int y) implements Comparable<Coordinate> {
    public static Coordinate ORIGIN = new Coordinate(0, 0);

    public Set<Coordinate> getStraightNeighbours() {
        return Set.of(above(), below(), right(), left());
    }

    public Set<Coordinate> getAllNeighbours() {
        return Set.of(above(), below(), right(), left(), topLeft(), topRight(), bottomLeft(), bottomRight());
    }

    public Set<Coordinate> getTopRightNeighbours() {
        return Set.of(above(), right(), topRight());
    }

    public Set<Coordinate> getTopLeftNeighbours() {
        return Set.of(above(), left(), topLeft());
    }

    public Set<Coordinate> getBottomLeftNeighbours() {
        return Set.of(below(), left(), bottomLeft());
    }

    public Set<Coordinate> getBottomRightNeighbours() {
        return Set.of(below(), right(), bottomRight());
    }

    public Set<Coordinate> getTopNeighbours() {
        return Set.of(above(), topRight(), topLeft());
    }

    public Set<Coordinate> getLeftNeighbours() {
        return Set.of(left(), bottomLeft(), topLeft());
    }

    public Set<Coordinate> getRightNeighbours() {
        return Set.of(right(), topRight(), bottomRight());
    }

    public Set<Coordinate> getBottomNeighbours() {
        return Set.of(below(), bottomLeft(), bottomRight());
    }

    public Set<Coordinate> getAllAtDistance(int distance) {
        var coordinates = new HashSet<Coordinate>();
        for (int dx = -distance; dx <= distance; dx++) {
            int dy = distance - Math.abs(dx);

            coordinates.add(new Coordinate(x + dx, y + dy));
            coordinates.add(new Coordinate(x + dx, y - dy));
        }
        return coordinates;
    }

    public Coordinate getAtDirections(int[] directions) {
        return new Coordinate(x + directions[0], y + directions[1]);
    }

    public List<Coordinate> getAllBetween(Coordinate other) {
        var coordinates = new ArrayList<Coordinate>();

        if (this.x == other.x) {
            if (y <= other.y) {
                for (int y = this.y; y <= other.y; y++) {
                    coordinates.add(new Coordinate(x, y));
                }
            } else {
                for (int y = other.y; y <= this.y; y++) {
                    coordinates.add(new Coordinate(x, y));
                }
            }
        } else if (this.y == other.y) {
            if (x <= other.x) {
                for (int x = this.x; x <= other.x; x++) {
                    coordinates.add(new Coordinate(x, y));
                }
            } else {
                for (int x = other.x; x <= this.x; x++) {
                    coordinates.add(new Coordinate(x, y));
                }
            }
        } else {
            throw new UnsupportedOperationException("Diagonal lines are not supported!");
        }

        return coordinates;
    }

    public Coordinate above() {
        return new Coordinate(x, y - 1);
    }

    public Coordinate below() {
        return new Coordinate(x, y + 1);
    }

    public Coordinate left() {
        return new Coordinate(x - 1, y);
    }

    public Coordinate right() {
        return new Coordinate(x + 1, y);
    }

    public Coordinate topLeft() {
        return new Coordinate(x - 1, y - 1);
    }

    public Coordinate topRight() {
        return new Coordinate(x + 1, y - 1);
    }

    public Coordinate bottomLeft() {
        return new Coordinate(x - 1, y + 1);
    }

    public Coordinate bottomRight() {
        return new Coordinate(x + 1, y + 1);
    }

    public Coordinate getNeighbor(Direction direction) {
        return switch (direction) {
            case UP -> above();
            case UPLEFT -> topLeft();
            case LEFT -> left();
            case DOWNLEFT -> bottomLeft();
            case DOWN -> below();
            case DOWNRIGHT -> bottomRight();
            case RIGHT -> right();
            case UPRIGHT -> topRight();
        };
    }

    public Direction getDirection(Coordinate other) {
        if (this.equals(other)) {
            throw new IllegalArgumentException("Cannot determine direction for same coordinate!");
        }

        if (x == other.x) {
            if (y < other.y) {
                return Direction.DOWN;
            } else if (y > other.y) {
                return Direction.UP;
            }
        }

        if (y == other.y) {
            if (x < other.x) {
                return Direction.RIGHT;
            } else if (x > other.x) {
                return Direction.LEFT;
            }
        }

        if (x < other.x && y < other.y) {
            return Direction.DOWNRIGHT;
        }

        if (x > other.x && y > other.y) {
            return Direction.UPLEFT;
        }

        if (x > other.x && y < other.y) {
            return Direction.DOWNLEFT;
        }

        if (x < other.x && y > other.y) {
            return Direction.UPRIGHT;
        }

        throw new IllegalArgumentException("Diagonal directions not supported!");
    }

    public int getDistanceTo(Coordinate other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    public int[] getDirectionsTo(Coordinate other) {
        return new int[]{other.x - x, other.y - y};
    }

    @Override
    public int compareTo(Coordinate o) {
        return Comparator.comparingInt(Coordinate::y)
                         .thenComparing(Coordinate::x)
                         .compare(this, o);
    }

    /**
     * The default record hash is linear in x and y (31 * x + y), which collides heavily when coordinates are
     * combined in a List or Set key: the collection hash is linear too, so different combinations cancel out.
     * Scrambling the bits here keeps those combined hashes apart.
     * <p>
     * The constants are borrowed from well-known hash functions; the kind of number matters, not the exact digits:
     * <ul>
     * <li>0x9E3779B1 is 2^32 divided by the golden ratio, rounded to a nearby prime (Knuth's multiplicative
     * hashing). It spreads neighbouring x values far apart, so adding a small y cannot make two coordinates meet.</li>
     * <li>0x85EBCA6B is the first multiplier of MurmurHash3's final mixing step, chosen by its authors so that
     * flipping one input bit changes about half of the output bits.</li>
     * <li>The shifts fold the high bits back into the low bits: a multiplication only pushes information upwards,
     * while HashMap picks its bucket mainly from the low bits. MurmurHash3 uses 16, 13 and 16; the 15 and 13 here
     * are in the same spirit and not specially tuned.</li>
     * </ul>
     * Both multipliers are odd, so no step merges two different values, and alternating multiply with xor breaks
     * the linearity that the collection hashes would otherwise cancel out. Other large odd constants with similar
     * shifts would work about as well.
     */
    @Override
    public int hashCode() {
        int hash = x * 0x9E3779B1 + y;
        hash ^= hash >>> 15;
        hash *= 0x85EBCA6B;
        hash ^= hash >>> 13;
        return hash;
    }
}
