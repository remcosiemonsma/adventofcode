package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day1Test {
    private Day1 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day1();
    }

    @Test
    void part1Case1() {
        String data = """
                   57
                   57
                   55
                   57
                   76
                   78
                   57
                   45
                   43
                   78
                   43
                   76
                   43
                   78
                   57
                   45
                   57
                   76
                   43
                   43
                   76
                   """;

        assertEquals(186276, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(118738980, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day1/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                   57
                   57
                   55
                   57
                   76
                   78
                   57
                   45
                   43
                   78
                   43
                   76
                   43
                   78
                   57
                   45
                   57
                   76
                   43
                   43
                   76
                   """;

        assertEquals(193050, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(151461720, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day1/input"))));
    }
}