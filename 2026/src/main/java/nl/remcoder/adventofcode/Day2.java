package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Day2 implements AdventOfCodeSolution<Integer> {
    @Override
    public Integer handlePart1(Stream<String> input) {
        return input.flatMapToInt(String::chars)
                .map(this::charToPosition)
                .boxed()
                .gather(Gatherer.<Integer, AtomicInteger, Integer>ofSequential(AtomicInteger::new, (state, element, downstream) -> {
                    var previous = state.get();
                    int steps;

                    if (previous < element) {
                        steps = element - previous;
                    } else {
                        steps = 6 - (previous - element);
                    }

                    downstream.push(steps);
                    state.set(element);
                    return true;
                }))
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public Integer handlePart2(Stream<String> input) {
        return input.flatMapToInt(String::chars)
                .map(this::charToPosition)
                .boxed()
                .gather(Gatherer.<Integer, Map<Integer, Integer>, Integer>of(HashMap::new, (state, element, _) -> {
                    state.merge(element, 1, Math::addExact);
                            return true;
                        }

                        , (map1, map2) -> {
                            for (var key : map2.keySet()) {
                                map1.merge(key, map2.get(key), Math::addExact);
                            }
                            return map1;
                        }, (map, downstream) -> {
                            var timesRed = map.get(0);
                            for (var i = 0; i < timesRed; i++) {
                                downstream.push(0);
                            }

                            for (var i = 5; i > 0; i--) {
                                if (map.containsKey(i)) {
                                    var times = map.get(i);
                                    for (var j = 0; j < times; j++) {
                                        downstream.push(i);
                                    }
                                }
                            }
                        }))
                .gather(Gatherer.<Integer, AtomicInteger, Integer>ofSequential(AtomicInteger::new, (state, element, downstream) -> {
                    var previous = state.get();
                    int steps;

                    if (previous < element) {
                        steps = element - previous;
                    } else {
                        steps = 6 - (previous - element);
                    }

                    downstream.push(steps);
                    state.set(element);
                    return true;
                }))
                .mapToInt(Integer::intValue)
                .sum();
    }

    private int charToPosition(int c) {
        return switch (c) {
            case 'r' -> 0;
            case 'o' -> 1;
            case 'y' -> 2;
            case 'g' -> 3;
            case 'b' -> 4;
            case 'v' -> 5;
            default -> throw new AssertionError("Eek!");
        };
    }
}
