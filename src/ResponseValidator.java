import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResponseValidator {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\[\\[([A-Za-z0-9_-]+):([A-Z_]+):([1-9]\\d*)\\]\\]");

    public void validate(String response, RequestContext context) {

        if (response == null || response.isBlank()) {
            throw new GatewayException("Provider response is empty or malformed.");
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(response);

        Set<String> seenPlaceholders = new HashSet<>();

        String responseWithoutValidTokens = matcher.replaceAll("");

        if (responseWithoutValidTokens.contains("[[") || responseWithoutValidTokens.contains("]]")) {
            throw new GatewayException("Malformed or incomplete placeholder in provider response.");
        }

        matcher.reset();

        while (matcher.find()) {
            String placeholder = matcher.group();

            String requestId = matcher.group(1);

            String categoryText = matcher.group(2);

            if (!requestId.equals(context.getRequestId())) {
                throw new GatewayException("Foreign-request placeholder returned: " + placeholder);
            }

            try {
                SensitiveCategory.valueOf(categoryText);
            } catch (IllegalArgumentException error) {

                throw new GatewayException("Invalid placeholder category returned: " + placeholder);
            }

            if (!context.containsPlaceholder(placeholder)) {

                throw new GatewayException("Unknown or modified placeholder returned: " + placeholder);
            }

            seenPlaceholders.add(placeholder);
        }

        for (String expected : context.getPlaceholders()) {

            if (!seenPlaceholders.contains(expected)) {

                throw new GatewayException("Expected placeholder missing from provider response: " + expected);
            }
        }
    }
}