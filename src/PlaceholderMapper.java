import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlaceholderMapper {

    public MaskingResult apply(String input, List<DetectedValue> detections, PolicyManager policyManager, RequestContext context) {

        Map<SensitiveCategory, Integer> counters = new EnumMap<>(SensitiveCategory.class);

        for (SensitiveCategory category : SensitiveCategory.values()) {
            counters.put(category, 0);
        }

        Map<String, String> valueToPlaceholder = new HashMap<>();

        StringBuilder outbound = new StringBuilder();

        int cursor = 0;

        for (DetectedValue detection : detections) {

            outbound.append(input, cursor, detection.getStart());

            Policy policy = policyManager.getPolicy(detection.getCategory());

            if (policy == Policy.MASK) {

                String valueKey = detection.getCategory() + "\u0000" + detection.getValue();

                String placeholder = valueToPlaceholder.get(valueKey);

                if (placeholder == null) {

                    int number = counters.get(detection.getCategory()) + 1;

                    counters.put(detection.getCategory(), number);

                    placeholder = "[[" + context.getRequestId() + ":" + detection.getCategory() + ":" + number + "]]";

                    valueToPlaceholder.put(valueKey, placeholder);

                    context.addMapping(placeholder, detection.getValue());
                }

                outbound.append(placeholder);
            }

            cursor = detection.getEnd();
        }

        outbound.append(input.substring(cursor));

        return new MaskingResult(outbound.toString(), context);
    }
}