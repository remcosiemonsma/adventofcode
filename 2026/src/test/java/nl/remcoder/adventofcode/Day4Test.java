package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day4Test {
    private Day4 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day4();
    }

    @Test
    void part1Case1() {
        String data = """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
                """;

        assertEquals(16, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(8117, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day4/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
                """;

        assertEquals(16, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(1898, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day4/input"))));
    }
}