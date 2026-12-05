package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.util.*;
import java.util.stream.Stream;

public class Day5 implements AdventOfCodeSolution<Integer> {
    @Override
    public Integer handlePart1(Stream<String> input) {
        var line = input.findFirst().orElseThrow(() -> new AssertionError("Eek!"));

        var buttons = parseButtons(line);

        return determineUniqueNumbersPart1(0, 3, buttons).stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public Integer handlePart2(Stream<String> input) {
        var line = input.findFirst().orElseThrow(() -> new AssertionError("Eek!"));

        var buttons = parseButtons(line);

        var numbers = determineUniqueNumbersPart2(buttons);

        return numbers.stream().reduce(0, Integer::sum);
    }

    private Set<Integer> determineUniqueNumbersPart1(int value, int presses, List<Button> buttons) {
        presses--;
        var numbers = new HashSet<Integer>();
        for (var button : buttons) {
            var newValue = button.performAction(value);
            if (presses > 0) {
                numbers.addAll(determineUniqueNumbersPart1(newValue, presses, buttons));
            } else {
                numbers.add(newValue);
            }
        }
        return numbers;
    }

    private Set<Integer> determineUniqueNumbersPart2(List<Button> buttons) {
        var numbers = new HashSet<Integer>();
        numbers.add(0);

        var previousNumbersValue = 1;
        do {
            previousNumbersValue = numbers.size();
            for (var button : buttons) {
                var newNumbers = new HashSet<Integer>();
                for (var value : numbers) {
                    var newValue = button.performAction(value);
                    if (newValue < 10000) {
                        newNumbers.add(newValue);
                    }
                }
                numbers.addAll(newNumbers);
            }
        } while (numbers.size() != previousNumbersValue);
        return numbers;
    }

    private List<Button> parseButtons(String s) {
        var split = s.substring(1, s.length() - 1).split("] \\[");

        return Arrays.stream(split).map(this::parseButton).toList();
    }

    private Button parseButton(String s) {
        if ("bksp".equals(s)) {
            return new Backspace();
        }
        if ("oct".equals(s)) {
            return new Oct();
        }
        if (s.charAt(0) == '*') {
            return new Multiply(Integer.parseInt(s.substring(1)));
        }
        if (s.charAt(0) == '/') {
            return new Divide(Integer.parseInt(s.substring(1)));
        }
        if (s.contains("->")) {
            var split = s.split("->");
            return new Replace(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
        }
        return new Append(Integer.parseInt(s));
    }

    private interface Button {
        int performAction(int number);
    }

    private static class Append implements Button {
        private final int value;

        private Append(int value) {
            this.value = value;
        }

        @Override
        public int performAction(int number) {
            return number * 10 + value;
        }
    }

    private static class Multiply implements Button {
        private final int value;

        private Multiply(int value) {
            this.value = value;
        }

        @Override
        public int performAction(int number) {
            return number * value;
        }
    }

    private static class Divide implements Button {
        private final int value;

        private Divide(int value) {
            this.value = value;
        }

        @Override
        public int performAction(int number) {
            return Math.floorDiv(number, value);
        }
    }

    private static class Replace implements Button {
        private final char A;
        private final char B;

        private Replace(int a, int b) {
            A = Character.forDigit(a, 10);
            B = Character.forDigit(b, 10);
        }

        @Override
        public int performAction(int number) {
            String s = Integer.toString(number);
            return Integer.parseInt(s.replace(A, B));
        }
    }

    private static class Oct implements Button {
        @Override
        public int performAction(int number) {
            return Integer.parseInt(Integer.toString(number, 8));
        }
    }

    private static class Backspace implements Button {
        @Override
        public int performAction(int number) {
            return Math.floorDiv(number, 10);
        }
    }
}
