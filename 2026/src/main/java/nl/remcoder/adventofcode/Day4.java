package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.util.stream.Stream;

public class Day4 implements AdventOfCodeSolution<Integer> {
    @Override
    public Integer handlePart1(Stream<String> input) {
        return input.mapToInt(this::determineSequence)
                .sum();
    }

    @Override
    public Integer handlePart2(Stream<String> input) {
        var s = input.reduce("", String::concat);

        return determineSequence(s);
    }

    private int determineSequence(String s) {
        if (s.matches("^(\\?+)?([a-z]?)((\\?+)?(\\2+)?(\\?*))*$")) {
            return 1;
        }

        for (int i = 2; i < s.length(); i++) {
            var foundchars = new char[i];
            var pos = 0;
            var match = true;
            outer: while (pos < s.length()) {
                for (var j = 0; j < i && pos + j < s.length(); j++) {
                    var character = s.charAt(pos + j);
                    if (character != '?') {
                        if (foundchars[j] == 0) {
                            foundchars[j] = character;
                        } else {
                            if (foundchars[j] != character) {
                                match = false;
                                break outer;
                            }
                        }
                    }
                }
                pos += i;
            }
            if (match) {
                return i;
            }
        }

        return s.length();
    }
}
