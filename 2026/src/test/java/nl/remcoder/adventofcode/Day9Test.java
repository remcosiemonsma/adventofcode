package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day9Test {
    private Day9 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day9();
    }

    @Test
    void part1Case1() {
        String data = """
                      ...#..
                      ......
                      F...F.
                      L..7..
                      ......
                      ...#..
                      """;

        assertEquals(290521, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case2() {
        String data = """
                      ..........
                      .|.F..|...
                      ..|....-..
                      ...L.F-..J
                      L...#...-.
                      .....-...|
                      ..7#L..|..
                      |.........
                      ..||..-.-.
                      ..........
                      """;

        assertEquals(1853455, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(8008943636L, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day9/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                      ...#..
                      ......
                      F...F.
                      L..7..
                      ......
                      ...#..
                      """;

        assertEquals(662985, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case2() {
        String data = """
                      ..........
                      .|.F..|...
                      ..|....-..
                      ...L.F-..J
                      L...#...-.
                      .....-...|
                      ..7#L..|..
                      |.........
                      ..||..-.-.
                      ..........
                      """;

        assertEquals(2663193, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(8781517763L, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day9/input"))));
    }
}