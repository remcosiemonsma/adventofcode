package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day7Test {
    private Day7 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day7();
    }

    @Test
    void part1Case1() {
        String data = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
                """;

        assertEquals("10185,13797", testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals("15684,14878", testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day7/input"))));
    }

    @Test
    void part2Case1() {
        // X is only on the right side, and P and Q can only be found by combining two instructions:
        // P + Q = 2M = 20,40 and P - Q = 4,-6, so P = 12,17 and Q = 8,23. X is then 2K - Q = 12,17.
        String data = """
                M is at 10,20
                M is between P and Q
                P is +4,-6 from Q
                K is at 10,20
                K is between X and Q
                """;

        assertEquals("12,17", testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2SolvesPart1Example() {
        String data = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                X is between F and C
                F is at 9960,13817
                D is between E and B
                """;

        assertEquals("10185,13797", testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals("13766,10475", testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day7/input"))));
    }
}
