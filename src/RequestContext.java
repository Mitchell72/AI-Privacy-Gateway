import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class RequestContext {

    private final String requestId;

    private final Map<String, String> placeholderMap = new LinkedHashMap<>();

    private boolean released = false;

    public RequestContext(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            throw new GatewayException("Request ID must not be blank.");
        }

        this.requestId = requestId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void addMapping(String placeholder, String originalValue) {
        ensureActive();

        placeholderMap.put(placeholder, originalValue);
    }

    public boolean containsPlaceholder(String placeholder) {
        ensureActive();

        return placeholderMap.containsKey(placeholder);
    }

    public Set<String> getPlaceholders() {
        ensureActive();

        return Collections.unmodifiableSet(placeholderMap.keySet());
    }

    public Map<String, String> getPlaceholderMap() {
        ensureActive();

        return Collections.unmodifiableMap(placeholderMap);
    }

    public void release() {
        placeholderMap.clear();
        released = true;
    }

    public boolean isReleased() {
        return released;
    }

    private void ensureActive() {
        if (released) {
            throw new GatewayException("Request mapping has already been released for " + requestId + ".");
        }
    }
}