package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;

import java.util.HashMap;
import java.util.stream.Gatherer;
import java.util.stream.Stream;
import java.util.Map;

public class Day1 implements AdventOfCodeSolution<Integer> {

    @Override
    public Integer handlePart1(Stream<String> input) {
        return input.gather(Gatherer.<String, Map<String, Integer>, Integer>of(HashMap::new, (state, element, _) -> {
                    state.merge(element, 1, Math::addExact);
                    return true;
                }, (stringIntegerMap, stringIntegerMap2) -> {
                    for (var key : stringIntegerMap2.keySet()) {
                        stringIntegerMap.merge(key, stringIntegerMap2.get(key), Math::addExact);
                    }
                    return stringIntegerMap;
                }, (stringIntegerMap, downstream) -> {
                    stringIntegerMap.entrySet()
                            .stream()
                            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                            .limit(3)
                            .map(Map.Entry::getKey)
                            .mapToInt(Integer::parseInt)
                            .forEach(downstream::push);
                }))
                .reduce(Math::multiplyExact)
                .orElseThrow(() -> new AssertionError("Eek!"));
    }

    @Override
    public Integer handlePart2(Stream<String> input) {
        return input.gather(Gatherer.<String, Map<String, Integer>, Integer>of(HashMap::new, (state, element, _) -> {
                    state.merge(element, 1, Math::addExact);
                    return true;
                }, (stringIntegerMap, stringIntegerMap2) -> {
                    for (var key : stringIntegerMap2.keySet()) {
                        stringIntegerMap.merge(key, stringIntegerMap2.get(key), Math::addExact);
                    }
                    return stringIntegerMap;
                }, (stringIntegerMap, downstream) -> {
                    stringIntegerMap.entrySet()
                            .stream()
                            .sorted(Map.Entry.comparingByValue())
                            .limit(3)
                            .map(Map.Entry::getKey)
                            .mapToInt(Integer::parseInt)
                            .forEach(downstream::push);
                }))
                .reduce(Math::multiplyExact)
                .orElseThrow(() -> new AssertionError("Eek!"));
    }
}
