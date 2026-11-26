public class MaskingResult {

    private final String maskedText;
    private final RequestContext requestContext;

    public MaskingResult(String maskedText, RequestContext requestContext) {
        this.maskedText = maskedText;
        this.requestContext = requestContext;
    }

    public String getMaskedText() {
        return maskedText;
    }

    public RequestContext getRequestContext() {
        return requestContext;
    }
}