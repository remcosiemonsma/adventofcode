package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day8Test {
    private Day8 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day8();
    }

    @Test
    void part1Case1() {
        String data = """
                Seed: abcde
                Password start: 60
                Password length: 8
                """;

        assertEquals("dceacbed", testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals("ckscvtksgnvtkwks", testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day8/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                Seed: abcde
                Password start: 60
                Password length: 8
                """;

        assertEquals("edebcaac", testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals("kwcgnvvcsgnvtkwc", testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day8/input"))));
    }
}