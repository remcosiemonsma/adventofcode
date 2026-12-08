package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.util.stream.Stream;

public class Day8 implements AdventOfCodeSolution<String> {
    @Override
    public String handlePart1(Stream<String> input) {
        var lines = input.toList();

        var seed = lines.getFirst().substring(6);
        var start = Integer.parseInt(lines.get(1).substring(16));
        var length = Integer.parseInt(lines.get(2).substring(17));

        var passPasswordWord = seed;

        var neededLength = start + length;

        var iterations = 1;

        while (passPasswordWord.length() < neededLength) {
            passPasswordWord = engorgePassPasswordWord(passPasswordWord, iterations++);
        }

        return passPasswordWord.substring(start - 1, start + length - 1);
    }

    @Override
    public String handlePart2(Stream<String> input) {
        var lines = input.toList();

        var seed = lines.getFirst().substring(6);
        var start = Integer.parseInt(lines.get(1).substring(16)) + 100000000000000L;
        var length = Integer.parseInt(lines.get(2).substring(17));

        var passPasswordWord = new StringBuilder();

        for (var i = 0; i < length; i++) {
            passPasswordWord.append(determineCharacter(start + i, seed));
        }

        return passPasswordWord.toString();
    }

    private char determineCharacter(long position, String seed) {
        while (position > seed.length()) {
            var block = blockOf(position, seed.length());
            var placeInBlock = placeInBlock(position, block, seed.length());
            position = 2 * block - placeInBlock;
        }
        return seed.charAt((int)position - 1);
    }

    private long placeInBlock(long position, long block, int seedLength) {
        return position - seedLength - block * (block - 1) / 2;
    }

    private long blockOf(long position, int seedLength) {
        long q = position - seedLength;                       // offset past the seed, >= 1
        long n = (long) ((Math.sqrt(8.0 * q + 1) - 1) / 2);   // estimate, rounded down
        while (n * (n + 1) / 2 < q) {
            n++;                      // block n ends before q: too small
        }
        while (n * (n - 1) / 2 >= q) {
            n--;                     // block n-1 already covers q: too big
        }
        return n;
    }

    private String engorgePassPasswordWord(String passPasswordWord, int iterations) {
        var appendix = passPasswordWord.substring(iterations - 1, iterations - 1 + iterations);


        StringBuilder builder = new StringBuilder(appendix);
        builder.reverse();

        return passPasswordWord + builder;
    }
}
