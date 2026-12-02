package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day2Test {
    private Day2 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day2();
    }

    @Test
    void part1Case1() {
        String data = """
                   obbvb
                   """;

        assertEquals(16, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case2() {
        String data = """
                   roygbv
                   """;

        assertEquals(11, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case3() {
        String data = """
                   vbgyor
                   """;

        assertEquals(30, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case4() {
        String data = """
                   vvvvvv
                   """;

        assertEquals(35, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(3341, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day2/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                   rybryb
                   """;

        assertEquals(32, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case2() {
        String data = """
                   vrvbvg
                   """;

        assertEquals(33, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case3() {
        String data = """
                   groovyyoyo
                   """;

        assertEquals(55, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case4() {
        String data = """
                   roygbvroygbvroygbv
                   """;

        assertEquals(103, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(5497, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day2/input"))));
    }
}