import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SensitiveDataDetector {

    private final List<String> knownNames = Arrays.asList("Jordan Lee", "Jordan", "Alex Carter", "Morgan Smith");

    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("\\b\\d{9}\\b");

    public List<DetectedValue> detect(String input) {
        List<DetectedValue> candidates = new ArrayList<>();

        detectNames(input, candidates);

        detectPattern(input, EMAIL_PATTERN, SensitiveCategory.EMAIL, candidates);

        detectPattern(input, STUDENT_ID_PATTERN, SensitiveCategory.STUDENT_ID, candidates);

        return resolveOverlaps(candidates);
    }

    private void detectNames(String input, List<DetectedValue> candidates) {

        for (String name : knownNames) {
            int start = input.indexOf(name);

            while (start >= 0) {
                int end = start + name.length();

                if (hasNameBoundaries(input, start, end)) {
                    candidates.add(new DetectedValue(SensitiveCategory.NAME, name, start, end));
                }

                start = input.indexOf(name, start + 1);
            }
        }
    }

    private boolean hasNameBoundaries(String input, int start, int end) {

        boolean leftBoundary = start == 0 || !Character.isLetterOrDigit(input.charAt(start - 1));

        boolean rightBoundary = end == input.length() || !Character.isLetterOrDigit(input.charAt(end));

        return leftBoundary && rightBoundary;
    }

    private void detectPattern(String input, Pattern pattern, SensitiveCategory category, List<DetectedValue> candidates) {
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            candidates.add(new DetectedValue(category, matcher.group(), matcher.start(), matcher.end()));
        }
    }

    private List<DetectedValue> resolveOverlaps(List<DetectedValue> candidates) {

        candidates.sort(Comparator.comparingInt(DetectedValue::getStart).thenComparing(Comparator.comparingInt(DetectedValue::length).reversed()).thenComparing(match -> match.getCategory().name()));

        List<DetectedValue> resolved = new ArrayList<>();

        int acceptedEnd = -1;

        for (DetectedValue candidate : candidates) {
            if (candidate.getStart() >= acceptedEnd) {
                resolved.add(candidate);
                acceptedEnd = candidate.getEnd();
            }
        }

        return resolved;
    }
}