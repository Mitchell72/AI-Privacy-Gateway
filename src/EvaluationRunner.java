import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvaluationRunner {

    public static void main(String[] args) {

        List<LabeledCase> cases = buildCases();

        SensitiveDataDetector detector = new SensitiveDataDetector();

        int tp = 0;
        int fp = 0;
        int fn = 0;
        int leaks = 0;
        int requestNumber = 1;

        for (LabeledCase testCase : cases) {

            List<DetectedValue> actual = detector.detect(testCase.input);

            Map<String, Integer> expectedCounts = countExpected(testCase.expected);

            Map<String, Integer> actualCounts = countActual(actual);

            for (String key : unionKeys(expectedCounts, actualCounts)) {
                int expected = expectedCounts.getOrDefault(key, 0);

                int detected = actualCounts.getOrDefault(key, 0);

                tp += Math.min(expected, detected);

                fp += Math.max(detected - expected, 0);

                fn += Math.max(expected - detected, 0);
            }

            RequestContext context = new RequestContext("eval" + requestNumber++);

            try {

                MaskingResult masked = new PlaceholderMapper().apply(testCase.input, actual, new PolicyManager(), context);

                for (ExpectedItem expected : testCase.expected) {
                    leaks += countOccurrences(masked.getMaskedText(), expected.value);
                }

            } finally {
                context.release();
            }
        }

        double precision = tp + fp == 0 ? 0.0 : (double) tp / (tp + fp);

        double recall = tp + fn == 0 ? 0.0 : (double) tp / (tp + fn);

        System.out.println("Detection TP: " + tp);
        System.out.println("Detection FP: " + fp);
        System.out.println("Detection FN: " + fn);
        System.out.printf("Precision: %.3f%n", precision);
        System.out.printf("Recall: %.3f%n", recall);
        System.out.println("Outbound privacy leaks: " + leaks);
    }

    private static List<LabeledCase> buildCases() {

        List<LabeledCase> cases = new ArrayList<>();

        cases.add(new LabeledCase("Met with Jordan Lee, student ID 123456789. Email jordan.lee@example.com.", List.of(new ExpectedItem(SensitiveCategory.NAME, "Jordan Lee"), new ExpectedItem(SensitiveCategory.STUDENT_ID, "123456789"), new ExpectedItem(SensitiveCategory.EMAIL, "jordan.lee@example.com"))));

        cases.add(new LabeledCase("Jordan Lee met again with Jordan Lee. Contact jordan.lee@example.com.", List.of(new ExpectedItem(SensitiveCategory.NAME, "Jordan Lee"), new ExpectedItem(SensitiveCategory.NAME, "Jordan Lee"), new ExpectedItem(SensitiveCategory.EMAIL, "jordan.lee@example.com"))));

        cases.add(new LabeledCase("Discussed résumé requirements with Morgan Smith; no ID was provided.", List.of(new ExpectedItem(SensitiveCategory.NAME, "Morgan Smith"))));

        cases.add(new LabeledCase("Discussed international Jordanian studies and registration deadlines.", List.of()));

        return cases;
    }

    private static Map<String, Integer> countExpected(List<ExpectedItem> expected) {

        Map<String, Integer> counts = new HashMap<>();

        for (ExpectedItem item : expected) {

            counts.merge(key(item.category, item.value), 1, Integer::sum);
        }

        return counts;
    }

    private static Map<String, Integer> countActual(List<DetectedValue> actual) {

        Map<String, Integer> counts = new HashMap<>();

        for (DetectedValue item : actual) {

            counts.merge(key(item.getCategory(), item.getValue()), 1, Integer::sum);
        }

        return counts;
    }

    private static List<String> unionKeys(Map<String, Integer> expected, Map<String, Integer> actual) {

        List<String> keys = new ArrayList<>(expected.keySet());

        for (String key : actual.keySet()) {

            if (!keys.contains(key)) {
                keys.add(key);
            }
        }

        return keys;
    }

    private static String key(SensitiveCategory category, String value) {

        return category + "|" + value;
    }

    private static int countOccurrences(String text, String value) {

        int count = 0;

        int start = text.indexOf(value);

        while (start >= 0) {

            count++;

            start = text.indexOf(value, start + value.length());
        }

        return count;
    }

    private static class LabeledCase {

        private final String input;

        private final List<ExpectedItem> expected;

        private LabeledCase(String input, List<ExpectedItem> expected) {

            this.input = input;
            this.expected = expected;
        }
    }

    private static class ExpectedItem {

        private final SensitiveCategory category;

        private final String value;

        private ExpectedItem(SensitiveCategory category, String value) {

            this.category = category;
            this.value = value;
        }
    }
}