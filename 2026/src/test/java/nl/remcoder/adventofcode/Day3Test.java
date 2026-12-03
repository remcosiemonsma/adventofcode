package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day3Test {
    private Day3 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day3();
    }

    @Test
    void part1Case1() {
        String data = """
                #...#
                .....
                .....
                .....
                #...#
                """;

        assertEquals(1, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case2() {
        String data = """
                .#..#
                .....
                .....
                .#..#
                .....
                """;

        assertEquals(1, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case3() {
        String data = """
                .....
                .....
                .##..
                .##..
                .....
                """;

        assertEquals(1, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case4() {
        String data = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """;

        assertEquals(1, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case5() {
        String data = """
                #..#
                .##.
                .##.
                #..#
                """;

        assertEquals(2, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case6() {
        String data = """
                #...#
                .....
                ..#.#
                .....
                #.#.#
                """;

        assertEquals(2, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case7() {
        String data = """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
                """;

        assertEquals(2, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case8() {
        String data = """
                .##..
                .##.#
                .....
                #.##.
                ..##.
                """;

        assertEquals(2, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case9() {
        String data = """
                #.#.#
                .....
                #.#.#
                .....
                #.#.#
                """;

        assertEquals(5, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case10() {
        String data = """
                #####
                #####
                #####
                #####
                #####
                """;

        assertEquals(30, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(357, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day3/input"))));
    }

    @Test
    void part2Case1() {
        String data = """
                #...#
                .....
                .....
                .....
                #...#
                """;

        assertEquals(1, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case2() {
        String data = """
                .#...
                ....#
                .....
                #....
                ...#.
                """;

        assertEquals(1, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case3() {
        String data = """
                ..#..
                .....
                #...#
                .....
                ..#..
                """;

        assertEquals(1, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case4() {
        String data = """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
                """;

        assertEquals(1, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case5() {
        String data = """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
                """;

        assertEquals(6, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case6() {
        String data = """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
                """;

        assertEquals(6, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case7() {
        String data = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """;

        assertEquals(5, testSubject.handlePart2(data.lines()));
    }

    @Test
    void part2Case8() {
        String data = """
                #######
                #######
                #######
                #######
                #######
                #######
                #######
                """;

        assertEquals(196, testSubject.handlePart2(data.lines()));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(1588, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day3/input"))));
    }
}