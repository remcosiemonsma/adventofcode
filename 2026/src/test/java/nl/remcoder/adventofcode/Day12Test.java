package nl.remcoder.adventofcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Day12Test {
    private Day12 testSubject;

    @BeforeEach
    void setUp() {
        testSubject = new Day12();
    }

    @Test
    void part1Case1() {
        String data = """
                      Room "T":
                      
                      92tt9
                      2929t
                      TTt2T
                      ttt29
                      99t9t
                      
                      ##.##
                      ##..#
                      ..#..
                      #...#
                      ##.##
                      
                      
                      Room "t":
                      
                      t9tt9
                      9t2tt
                      t9t9t
                      tt22t
                      9tt29
                      
                      ##.##
                      ##..#
                      ..#..
                      #..##
                      ##.##
                      
                      
                      Room "9":
                      
                      92229
                      ttt9t
                      t2ttt
                      t9t29
                      9tt9t
                      
                      ##.##
                      ###.#
                      ..#..
                      #.###
                      ##.##
                      
                      
                      Room "2":
                      
                      92299
                      222t2
                      222t2
                      9t222
                      29229
                      
                      ##.##
                      #..##
                      ..#..
                      ##..#
                      ##.##
                      """;

        testSubject.setRecursionSteps(0);

        assertEquals(6, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case2() {
        String data = """
                      Room "T":
                      
                      92tt9
                      2929t
                      TTt2T
                      ttt29
                      99t9t
                      
                      ##.##
                      ##..#
                      ..#..
                      #...#
                      ##.##
                      
                      
                      Room "t":
                      
                      t9tt9
                      9t2tt
                      t9t9t
                      tt22t
                      9tt29
                      
                      ##.##
                      ##..#
                      ..#..
                      #..##
                      ##.##
                      
                      
                      Room "9":
                      
                      92229
                      ttt9t
                      t2ttt
                      t9t29
                      9tt9t
                      
                      ##.##
                      ###.#
                      ..#..
                      #.###
                      ##.##
                      
                      
                      Room "2":
                      
                      92299
                      222t2
                      222t2
                      9t222
                      29229
                      
                      ##.##
                      #..##
                      ..#..
                      ##..#
                      ##.##
                      """;

        testSubject.setRecursionSteps(1);

        assertEquals(40, testSubject.handlePart1(data.lines()));
    }

    @Test
    void part1Case3() {
        String data = """
                      Room "T":
                      
                      92tt9
                      2929t
                      TTt2T
                      ttt29
                      99t9t
                      
                      ##.##
                      ##..#
                      ..#..
                      #...#
                      ##.##
                      
                      
                      Room "t":
                      
                      t9tt9
                      9t2tt
                      t9t9t
                      tt22t
                      9tt29
                      
                      ##.##
                      ##..#
                      ..#..
                      #..##
                      ##.##
                      
                      
                      Room "9":
                      
                      92229
                      ttt9t
                      t2ttt
                      t9t29
                      9tt9t
                      
                      ##.##
                      ###.#
                      ..#..
                      #.###
                      ##.##
                      
                      
                      Room "2":
                      
                      92299
                      222t2
                      222t2
                      9t222
                      29229
                      
                      ##.##
                      #..##
                      ..#..
                      ##..#
                      ##.##
                      """;

        assertEquals(19472200, testSubject.handlePart1(data.lines()));
    }

    @Test
    void testPart1Input() throws Exception {
        assertEquals(814758789113324L, testSubject.handlePart1(
                Files.lines(Paths.get("../aoc-inputs/2026/day12/input"))));
    }

    @Test
    void testPart2Input() throws Exception {
        assertEquals(0L, testSubject.handlePart2(
                Files.lines(Paths.get("../aoc-inputs/2026/day12/input"))));
    }
}