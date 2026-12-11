package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.model.Pair;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day11 implements AdventOfCodeSolution<Long> {
    private static final Pattern DIGITS_PATTERN = Pattern.compile("-?\\d+");

    @Override
    public Long handlePart1(Stream<String> input) {
        var accumulator = new AtomicLong(2026);

        input.forEach(line -> accumulator.set(processLine(line, accumulator.get())));

        return accumulator.get();
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        var ranges = input.reduce(List.of(new Range(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2, 1)),
                                  this::processLine,
                                  (_, _) -> {
                                      throw new AssertionError("Eek!");
                                  });

        return ranges.stream()
                     .filter(this::contains2026)
                     .findFirst()
                     .orElseThrow(() -> new AssertionError("Uuk!"))
                     .count();
    }

    private List<Range> processLine(List<Range> ranges, String line) {
        var amount = getAmount(line);
        UnaryOperator<Range> operator;
        if (line.contains("+")) {
            operator = range -> move(range, amount);
        } else if (line.contains("-")) {
            operator = range -> mirror(range, amount);

        } else {
            throw new AssertionError("Ook!");
        }
        List<Range> rangesToProcess;
        List<Range> rangesToIgnore;
        if (line.contains("if")) {
            var check = getCheck(line);
            if (line.contains(">")) {
                var toIgnore = ranges.stream()
                                     .filter(range -> range.end() <= check)
                                     .toList();
                var toProcess = ranges.stream()
                                      .filter(range -> range.end() > check)
                                      .toList();

                if (toProcess.isEmpty()) {
                    rangesToProcess = List.of();
                    rangesToIgnore = toIgnore;
                } else {
                    var rangeToPossiblySplit = toProcess.getFirst();
                    if (containsValue(rangeToPossiblySplit, check)) {
                        var split = split(rangeToPossiblySplit, check + 1);

                        rangesToIgnore = Stream.concat(toIgnore.stream(), split.stream().limit(1))
                                               .sorted()
                                               .toList();
                        rangesToProcess = Stream.concat(split.stream().skip(1), toProcess.stream().skip(1))
                                                .sorted()
                                                .toList();
                    } else {
                        rangesToProcess = toProcess;
                        rangesToIgnore = toIgnore;
                    }
                }
            } else if (line.contains("<")) {
                var toIgnore = ranges.stream()
                                     .filter(range -> range.start() >= check)
                                     .toList();
                var toProcess = ranges.stream()
                                      .filter(range -> range.start() < check)
                                      .toList();

                if (toProcess.isEmpty()) {
                    rangesToProcess = List.of();
                    rangesToIgnore = toIgnore;
                } else {
                    var rangeToPossiblySplit = toProcess.getLast();
                    if (containsValue(rangeToPossiblySplit, check)) {
                        var split = split(rangeToPossiblySplit, check);
                        rangesToIgnore = Stream.concat(toIgnore.stream(), split.stream().skip(1))
                                               .sorted()
                                               .toList();
                        rangesToProcess = Stream.concat(split.stream().limit(1), toProcess.stream().limit(toProcess.size() - 1))
                                                .sorted()
                                                .toList();
                    } else {
                        rangesToProcess = toProcess;
                        rangesToIgnore = toIgnore;
                    }
                }
            } else {
                throw new AssertionError("Aak!");
            }
        } else {
            rangesToProcess = ranges;
            rangesToIgnore = List.of();
        }
        var processedRanges = rangesToProcess.stream()
                                             .map(operator)
                                             .sorted()
                                             .toList();

        var combined = Stream.concat(processedRanges.stream(), rangesToIgnore.stream())
                             .sorted()
                             .toList();


        var result = new ArrayList<Range>();
        result.add(combined.getFirst());

        for (var i = 1; i < combined.size(); i++) {
            var next = combined.get(i);
            var current = result.getLast();
            if (next.start() <= current.end()) {
                var overlapped = processOverlap(new Pair<>(current, next));
                result.removeLast();
                overlapped.stream()
                        .filter(this::isValid)
                        .forEach(result::add);
            } else {
                result.add(next);
            }
        }

        return List.copyOf(result);
    }

    private long processLine(String line, long accumulator) {
        if (line.contains("if")) {
            long check = getCheck(line);
            if (line.contains(">")) {
                if (accumulator > check) {
                    return calculateAccumulatorValue(line, accumulator);
                } else {
                    return accumulator;
                }
            } else if (line.contains("<")) {
                if (accumulator < check) {
                    return calculateAccumulatorValue(line, accumulator);
                } else {
                    return accumulator;
                }
            } else {
                throw new AssertionError("Aak!");
            }
        } else {
            return calculateAccumulatorValue(line, accumulator);
        }
    }

    private boolean containsValue(Range range, long value) {
        return range.start() <= value && value <= range.end();
    }

    private boolean contains2026(Range range) {
        return containsValue(range, 2026);
    }

    private static long calculateAccumulatorValue(String line, long accumulator) {
        long amount = getAmount(line);
        if (line.contains("+")) {
            return accumulator + amount;
        } else if (line.contains("-")) {
            return amount - accumulator;
        } else {
            throw new AssertionError("Ook!");
        }
    }

    private static long getCheck(String line) {
        var matcher = DIGITS_PATTERN.matcher(line);
        //move to the first set of digits which we ignore for now, they will be needed later
        matcher.find();
        long check;
        if (matcher.find()) {
            check = Long.parseLong(matcher.group());
        } else {
            throw new AssertionError("Iik!");
        }
        return check;
    }

    private static long getAmount(String line) {
        var matcher = DIGITS_PATTERN.matcher(line);
        long amount;
        if (matcher.find()) {
            amount = Long.parseLong(matcher.group());
        } else {
            throw new AssertionError("Eek!");
        }
        return amount;
    }

    private List<Range> processOverlap(Pair<Range, Range> overlappingRanges) {
        if (isCompletelyContained(overlappingRanges)) {
            return List.of(new Range(overlappingRanges.left().start(), overlappingRanges.right().start() - 1,
                                     overlappingRanges.left().count()),
                           new Range(overlappingRanges.right().start(), overlappingRanges.right().end(),
                                     overlappingRanges.left().count() + overlappingRanges.right().count()),
                           new Range(overlappingRanges.right().end() + 1, overlappingRanges.left().end(),
                                     overlappingRanges.left().count()));
        } else {
            return List.of(new Range(overlappingRanges.left().start(), overlappingRanges.right().start() - 1,
                                     overlappingRanges.left().count()),
                           new Range(overlappingRanges.right().start(), overlappingRanges.left().end(),
                                     overlappingRanges.left().count() + overlappingRanges.right().count()),
                           new Range(overlappingRanges.left().end() + 1, overlappingRanges.right().end(),
                                     overlappingRanges.right().count()));
        }
    }

    private boolean isCompletelyContained(Pair<Range, Range> overlappingRanges) {
        return overlappingRanges.right().end() < overlappingRanges.left().end();
    }

    private List<Range> split(Range range, long boundary) {
        return List.of(new Range(range.start(), boundary - 1, range.count()),
                       new Range(boundary, range.end(), range.count()));
    }

    private Range move(Range range, long amount) {
        return new Range(range.start() + amount, range.end() + amount, range.count());
    }

    private Range mirror(Range range, long amount) {
        return new Range(amount - range.end(), amount - range.start(), range.count());
    }

    private boolean isValid(Range range) {
        return range.start() <= range.end();
    }

    private record Range(long start, long end, long count) implements Comparable<Range> {
        @Override
        public int compareTo(Range o) {
            return Comparator.comparing(Range::start)
                             .thenComparing(Range::end)
                             .compare(this, o);
        }
    }
}
