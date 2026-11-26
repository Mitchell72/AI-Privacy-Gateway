public class DetectedValue {
    private final SensitiveCategory category;
    private final String value;
    private final int start;
    private final int end;

    public DetectedValue(SensitiveCategory category, String value, int start, int end) {
        this.category = category;
        this.value = value;
        this.start = start;
        this.end = end;
    }

    public SensitiveCategory getCategory() {
        return category;
    }

    public String getValue() {
        return value;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public int length() {
        return end - start;
    }
}
