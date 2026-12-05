package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day5Test {
    private Day5 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day5();
    }

    @Test
    void part1Case1() {
        String data = """
                [9] [*9] [/2] [1->9] [oct] [bksp]
                """;

        assertEquals(4268, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(18957, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day5/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                [9] [*9] [/2] [1->9] [oct] [bksp]
                """;

        assertEquals(35332647, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(40767683, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day5/input"))));
    }
}