package nl.remcoder.adventofcode;

import nl.remcoder.adventofcode.library.AdventOfCodeSolution;
import nl.remcoder.adventofcode.library.pathfinding.Dijkstra;
import nl.remcoder.adventofcode.library.pathfinding.Node;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class Day10 implements AdventOfCodeSolution<Long> {

    @Override
    public Long handlePart1(Stream<String> input) {
        return input.map(this::createState)
                    .map(machine -> Dijkstra.findShortestDistance(List.of(machine),
                                                                  MachineState::isAtWantedState))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .mapToLong(Node::getDistance)
                    .sum();
    }

    @Override
    public Long handlePart2(Stream<String> input) {
        return input.map(this::createState)
                    .mapToLong(MachineState::calculateJoltagePresses)
                    .sum();
    }

    private MachineState createState(String line) {
        var split = line.split(" ");

        var stateDescription = split[0];

        var wantedState = new boolean[stateDescription.length() - 2];
        for (var i = 1; i < stateDescription.length() - 1; i++) {
            var c = stateDescription.charAt(i);
            wantedState[i - 1] = c == '#';
        }

        var joltageDescription = split[split.length - 1].substring(1, split[split.length - 1].length() - 1);
        var joltageSplit = joltageDescription.split(",");

        var joltageRequirements = new int[joltageSplit.length];
        for (int i = 0; i < joltageSplit.length; i++) {
            joltageRequirements[i] = Integer.parseInt(joltageSplit[i]);
        }

        var initialState = new boolean[stateDescription.length() - 2];

        var buttons = new ArrayList<List<Integer>>();

        for (var i = 1; i < split.length - 1; i++) {
            var wiringDescription = split[i].substring(1, split[i].length() - 1);
            var wiringSplit = wiringDescription.split(",");

            var button = new ArrayList<Integer>();
            for (var wiring : wiringSplit) {
                button.add(Integer.parseInt(wiring));
            }
            buttons.add(button);
        }

        var state = new MachineState(initialState, wantedState, joltageRequirements, buttons, new HashMap<>());
        state.setDistance(0);
        return state;
    }

    private static class MachineState extends Node<MachineState> {

        private final boolean[] state;

        private final boolean[] wantedState;

        private final int[] joltageRequirements;

        private final List<List<Integer>> buttons;

        private final Map<List<Boolean>, MachineState> states;

        private MachineState(boolean[] state, boolean[] wantedState, int[] joltageRequirements, List<List<Integer>> buttons, Map<List<Boolean>, MachineState> states) {
            this.state = state;
            this.wantedState = wantedState;
            this.joltageRequirements = joltageRequirements;
            this.buttons = buttons;
            this.states = states;
        }

        @Override
        public Map<MachineState, Long> getNeighbors() {
            var nextStates = new HashMap<MachineState, Long>();

            for (var button : buttons) {
                var newState = Arrays.copyOf(state, state.length);
                for (var toggle : button) {
                    newState[toggle] = !newState[toggle];
                }
                var nextState = states.computeIfAbsent(joltagesList(newState),
                                                       _ -> new MachineState(newState, wantedState,
                                                                                 joltageRequirements, buttons, states));

                nextStates.put(nextState, 1L);
            }

            return nextStates;
        }

        @Override
        public void printStateInformation() {

        }

        @Override
        public String toString() {
            return "MachineState{" +
                    "state=" + Arrays.toString(state) +
                    ", buttons=" + buttons +
                    '}';
        }

        public boolean isAtWantedState() {
            return Arrays.equals(state, wantedState);
        }

        /**
         * The order of pressing does not matter, only how often each button is pressed. Every such amount is either
         * odd or even, so any solution can be split in two parts:
         * <ul>
         *     <li>the buttons with an odd amount of presses, each pressed once</li>
         *     <li>what is left after that, where every button has an even amount of presses</li>
         * </ul>
         * The first part has to make every counter odd or even exactly like the wanted joltage, which is the same
         * puzzle as the lights of part 1. The second part is some set of presses done twice, and that set of presses
         * is a solution for the remaining joltages divided by 2: a smaller version of the same problem.
         * <p>
         * So: try every combination of buttons pressed once that fits the odd/even pattern, halve what remains and
         * solve that the same way, until all counters are at 0.
         */
        public long calculateJoltagePresses() {
            var combinationsByParity = new HashMap<Integer, List<ButtonCombination>>();

            for (var pressedButtons = 0; pressedButtons < 1 << buttons.size(); pressedButtons++) {
                var joltages = new int[joltageRequirements.length];
                for (var button = 0; button < buttons.size(); button++) {
                    if ((pressedButtons & (1 << button)) != 0) {
                        for (var counter : buttons.get(button)) {
                            joltages[counter]++;
                        }
                    }
                }

                combinationsByParity.computeIfAbsent(determineParity(joltages), _ -> new ArrayList<>())
                                    .add(new ButtonCombination(Integer.bitCount(pressedButtons), joltages));
            }

            var presses = calculateFewestPresses(joltageRequirements, combinationsByParity, new HashMap<>());

            if (presses == IMPOSSIBLE) {
                throw new AssertionError("Eek!");
            }

            return presses;
        }

        private long calculateFewestPresses(int[] joltages, Map<Integer, List<ButtonCombination>> combinationsByParity,
                                            Map<List<Integer>, Long> knownResults) {
            if (Arrays.stream(joltages).allMatch(joltage -> joltage == 0)) {
                return 0;
            }

            var key = Arrays.stream(joltages).boxed().toList();
            var knownResult = knownResults.get(key);
            if (knownResult != null) {
                return knownResult;
            }

            var fewestPresses = IMPOSSIBLE;

            for (var combination : combinationsByParity.getOrDefault(determineParity(joltages), List.of())) {
                var remaining = combination.halveRemaining(joltages);
                if (remaining == null) {
                    continue;
                }

                var remainingPresses = calculateFewestPresses(remaining, combinationsByParity, knownResults);
                if (remainingPresses != IMPOSSIBLE) {
                    fewestPresses = Math.min(fewestPresses, combination.presses() + 2 * remainingPresses);
                }
            }

            knownResults.put(key, fewestPresses);

            return fewestPresses;
        }

        /**
         * One bit per counter, set when the joltage of that counter is odd.
         */
        private static int determineParity(int[] joltages) {
            var parity = 0;
            for (var counter = 0; counter < joltages.length; counter++) {
                if (joltages[counter] % 2 != 0) {
                    parity |= 1 << counter;
                }
            }
            return parity;
        }

        private static final long IMPOSSIBLE = Long.MAX_VALUE;

        /**
         * A set of buttons that are each pressed once, with the joltage this adds to every counter.
         */
        private record ButtonCombination(int presses, int[] joltages) {
            /**
             * @return the joltages that are still needed after this combination, divided by 2, or null when this
             * combination pushes a counter over the wanted joltage
             */
            private int[] halveRemaining(int[] wantedJoltages) {
                var remaining = new int[wantedJoltages.length];
                for (var counter = 0; counter < wantedJoltages.length; counter++) {
                    var left = wantedJoltages[counter] - joltages[counter];
                    if (left < 0) {
                        return null;
                    }
                    remaining[counter] = left / 2;
                }
                return remaining;
            }
        }

        private List<Boolean> joltagesList(boolean[] newState) {
            var result = new ArrayList<Boolean>();
            for (var joltage : newState) {
                result.add(joltage);
            }
            return result;
        }
    }
}
