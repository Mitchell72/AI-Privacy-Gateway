public class MockProvider {

    public enum Mode {
        NORMAL,
        MALFORMED_RESPONSE,
        ERROR,
        TIMEOUT
    }

    private String lastReceivedText;
    private String lastPrompt;
    private int requestCount;

    public String generateResponse(String maskedNotes, String prompt, Mode mode) {
        lastReceivedText = maskedNotes;
        lastPrompt = prompt;
        requestCount++;

        if (mode == Mode.ERROR) {
            throw new GatewayException("Simulated provider error.");
        }

        if (mode == Mode.TIMEOUT) {
            throw new GatewayException("Simulated provider timeout.");
        }

        if (mode == Mode.MALFORMED_RESPONSE) {

            int closing = maskedNotes.indexOf("]]");

            if (closing >= 0) {
                return maskedNotes.substring(0, closing) + maskedNotes.substring(closing + 2);
            }

            return "Malformed provider response [[";
        }

        return "Advising Summary:\n" + maskedNotes + "\n\nAction Items:\n" + "- Review registration requirements.\n" + "- Complete any required forms before registration.";
    }

    public String getLastReceivedText() {
        return lastReceivedText;
    }

    public String getLastPrompt() {
        return lastPrompt;
    }

    public int getRequestCount() {
        return requestCount;
    }
}