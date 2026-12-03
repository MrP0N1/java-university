package ua.edu.java.automaton;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class TestRecognizerTest {
    private final TestRecognizer recognizer = new TestRecognizer();

    @ParameterizedTest
    @CsvSource({
            "'', S", "abc, S", "T, 1", "TE, 2", "abcTES, 3", "TEST, F",
            "abcTESTabc, F", "TESTTEST, F", "TeST, 1", "TESX, S",
            "TT, 1", "TET, 1", "TTEST, F", "TETEST, F", "abTTETESTx, F",
            "TEX, S", "TX, S", "TEST!, F", "ТEST, 1"
    })
    void returnsExpectedState(String input, String expectedState) {
        assertEquals(expectedState, recognizer.recognize(input).label());
    }

    @Test
    void rejectsMissingInput() {
        assertThrows(NullPointerException.class, () -> recognizer.recognize(null));
    }
}
