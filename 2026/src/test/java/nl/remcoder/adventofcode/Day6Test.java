package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.model.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day6Test {
    private Day6 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day6();
    }

    @Test
    void part1Case1() {
        String data = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        assertEquals(6, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(1562, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day6/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        testSubject.setWantedCoordinate1(new Coordinate(11, 20));
        testSubject.setWantedCoordinate2(new Coordinate(10, 22));
        testSubject.setWantedCoordinate3(new Coordinate(12, 20));
        testSubject.setWantedId(7);

        assertEquals("12,22", testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals("33,38", testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day6/input"))));
    }
}