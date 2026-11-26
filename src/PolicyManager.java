import java.util.EnumMap;
import java.util.Map;

public class PolicyManager {

    private final Map<SensitiveCategory, Policy> policies = new EnumMap<>(SensitiveCategory.class);

    public void setPolicy(SensitiveCategory category, Policy policy) {

        if (category == null || policy == null) {
            throw new GatewayException("Category and policy must not be null.");
        }

        policies.put(category, policy);
    }

    public void setPolicy(SensitiveCategory category, String policyText) {

        if (category == null) {
            throw new GatewayException("Category must not be null.");
        }

        if (policyText == null || policyText.isBlank()) {
            policies.remove(category);
            return;
        }

        try {
            policies.put(category, Policy.valueOf(policyText.trim().toUpperCase()));
        } catch (IllegalArgumentException error) {
            throw new GatewayException("Invalid policy for " + category + ": " + policyText);
        }
    }

    public Policy getPolicy(SensitiveCategory category) {
        return policies.getOrDefault(category, Policy.MASK);
    }
}