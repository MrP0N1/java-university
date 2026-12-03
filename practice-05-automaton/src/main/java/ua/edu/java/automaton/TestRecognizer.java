package ua.edu.java.automaton;

import java.util.Objects;

public final class TestRecognizer {
    public enum State {
        START("S"), PREFIX_T("1"), PREFIX_TE("2"), PREFIX_TES("3"), FOUND("F");

        private final String label;

        State(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public State recognize(String input) {
        Objects.requireNonNull(input, "Рядок є обов'язковим.");
        State current = State.START;
        for (int i = 0; i < input.length(); i++) {
            current = next(current, input.charAt(i));
        }
        return current;
    }

    private State next(State state, char symbol) {
        return switch (state) {
            case START, PREFIX_T, PREFIX_TE -> {
                if (state == State.PREFIX_T && symbol == 'E') {
                    yield State.PREFIX_TE;
                }
                if (state == State.PREFIX_TE && symbol == 'S') {
                    yield State.PREFIX_TES;
                }
                yield symbol == 'T' ? State.PREFIX_T : State.START;
            }
            case PREFIX_TES -> symbol == 'T' ? State.FOUND : State.START;
            case FOUND -> State.FOUND;
        };
    }
}
