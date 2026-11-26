import java.util.Map;

public class Restorer {

    public String restore(String response, RequestContext context) {

        String restored = response;

        for (Map.Entry<String, String> entry : context.getPlaceholderMap().entrySet()) {
            restored = restored.replace(entry.getKey(), entry.getValue());
        }

        return restored;
    }
}