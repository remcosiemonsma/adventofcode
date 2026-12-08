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
        String data = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        assertEquals("12,22", testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals("33,38", testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day7/input"))));
    }
}