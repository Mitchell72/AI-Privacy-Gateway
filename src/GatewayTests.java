import java.util.List;

public class GatewayTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        testNormalInputAndRestoration();
        testRepeatedValues();
        testNoSensitiveInformation();
        testDifferentEntities();
        testOverlapHandling();
        testReservedPlaceholderInput();
        testMaskPolicyDefault();
        testRemovePolicy();
        testInvalidPolicy();
        testForeignRequestPlaceholder();
        testUnknownPlaceholder();
        testMalformedPlaceholder();
        testMissingPlaceholder();
        testIndependentRequestsAndCleanup();
        testProviderErrorNoUnmaskedFallback();
        testProviderTimeoutNoUnmaskedFallback();
        testMalformedProviderResponse();
        testPunctuationCase();
        testNameBoundaryFalsePositive();
        testUnicodeCase();

        System.out.println("\nTests Passed: " + passed);

        System.out.println("Tests Failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(boolean condition, String testName) {

        if (condition) {
            System.out.println("PASS: " + testName);
            passed++;

        } else {

            System.out.println("FAIL: " + testName);
            failed++;
        }
    }

    private static void testNormalInputAndRestoration() {

        String input = "Met with Jordan Lee, student ID 123456789. Email: jordan.lee@example.com.";
        RequestContext context = new RequestContext("r1");

        try {
            SensitiveDataDetector detector = new SensitiveDataDetector();

            PlaceholderMapper mapper = new PlaceholderMapper();

            PolicyManager policies = new PolicyManager();

            MockProvider provider = new MockProvider();

            ResponseValidator validator = new ResponseValidator();

            Restorer restorer = new Restorer();

            MaskingResult result = mapper.apply(input, detector.detect(input), policies, context);

            String response = provider.generateResponse(result.getMaskedText(), PromptLibrary.V1, MockProvider.Mode.NORMAL);

            validator.validate(response, context);

            String restored = restorer.restore(response, context);

            boolean correct = result.getMaskedText().contains("[[r1:NAME:1]]")
                    && result.getMaskedText().contains("[[r1:STUDENT_ID:1]]")
                    && result.getMaskedText().contains("[[r1:EMAIL:1]]")
                    && !result.getMaskedText().contains("Jordan Lee")
                    && !result.getMaskedText().contains("123456789")
                    && !result.getMaskedText().contains("jordan.lee@example.com")
                    && restored.contains("Jordan Lee")
                    && restored.contains("123456789")
                    && restored.contains("jordan.lee@example.com");

            check(correct, "Normal Input and Restored Output");

        } finally {

            context.release();
        }
    }

    private static void testRepeatedValues() {
        String input = "Jordan Lee met with the advisor. Jordan Lee asked about registration.";

        RequestContext context = new RequestContext("r2");

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            int first = result.getMaskedText().indexOf("[[r2:NAME:1]]");

            int second = result.getMaskedText().indexOf("[[r2:NAME:1]]", first + 1);

            check(first >= 0 && second >= 0, "Repeated Sensitive Values");

        } finally {

            context.release();
        }
    }

    private static void testNoSensitiveInformation() {

        String input = "Discussed registration requirements for next semester.";

        RequestContext context = new RequestContext("r3");

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            check(result.getMaskedText().equals(input) && context.getPlaceholderMap().isEmpty(), "No Sensitive Information");

        } finally {

            context.release();
        }
    }

    private static void testDifferentEntities() {

        String input = "Jordan Lee and Alex Carter both attended advising.";

        RequestContext context = new RequestContext("r4");

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            check(result.getMaskedText().contains("[[r4:NAME:1]]") && result.getMaskedText().contains("[[r4:NAME:2]]"), "Different Entities");

        } finally {

            context.release();
        }
    }

    private static void testOverlapHandling() {

        String input = "Jordan Lee attended advising.";

        List<DetectedValue> detections = new SensitiveDataDetector().detect(input);

        boolean oneName = detections.size() == 1 && detections.get(0).getCategory() == SensitiveCategory.NAME && detections.get(0).getValue().equals("Jordan Lee");

        check(oneName, "Overlapping Matches Prefer Longer Match");
    }

    private static void testReservedPlaceholderInput() {
        boolean errorCaught = false;

        try {

            new InputValidator().validate("Student entered [[r1:NAME:1]] in the notes.");

        } catch (GatewayException error) {

            errorCaught = true;
        }

        check(errorCaught, "Reject Reserved Placeholder Input");
    }

    private static void testMaskPolicyDefault() {

        String input = "Email jordan.lee@example.com.";

        RequestContext context = new RequestContext("r5");

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            check(result.getMaskedText().contains("[[r5:EMAIL:1]]"), "Missing Policy Defaults to MASK");

        } finally {

            context.release();
        }
    }

    private static void testRemovePolicy() {

        String input = "Email jordan.lee@example.com for follow-up.";

        PolicyManager policies = new PolicyManager();

        policies.setPolicy(SensitiveCategory.EMAIL, Policy.REMOVE);

        RequestContext context = new RequestContext("r6");

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), policies, context);

            boolean correct = !result.getMaskedText().contains("jordan.lee@example.com") && !result.getMaskedText().contains("[[r6:EMAIL:") && context.getPlaceholderMap().isEmpty();

            check(correct, "REMOVE Policy Does Not Restore Value");

        } finally {

            context.release();
        }
    }

    private static void testInvalidPolicy() {

        boolean errorCaught = false;

        try {

            new PolicyManager().setPolicy(SensitiveCategory.EMAIL, "HIDE");

        } catch (GatewayException error) {

            errorCaught = true;
        }

        check(errorCaught, "Invalid Policy Controlled Error");
    }

    private static void testForeignRequestPlaceholder() {

        RequestContext context = createSingleNameContext("r7", "Jordan Lee");

        boolean errorCaught = false;

        try {

            new ResponseValidator().validate("Summary: [[r6:NAME:1]]", context);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        check(errorCaught, "Reject Foreign-Request Placeholder");
    }

    private static void testUnknownPlaceholder() {

        RequestContext context = createSingleNameContext("r8", "Jordan Lee");

        boolean errorCaught = false;

        try {

            new ResponseValidator().validate("Summary: [[r8:NAME:99]]", context);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        check(errorCaught, "Reject Unknown Placeholder");
    }

    private static void testMalformedPlaceholder() {

        RequestContext context = createSingleNameContext("r9", "Jordan Lee");

        boolean errorCaught = false;

        try {

            new ResponseValidator().validate("Summary: [[r9:NAME:1", context);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        check(errorCaught, "Reject Incomplete Response Token");
    }

    private static void testMissingPlaceholder() {

        RequestContext context = createSingleNameContext("r10", "Jordan Lee");

        boolean errorCaught = false;

        try {

            new ResponseValidator().validate("Summary with the placeholder removed.", context);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        check(errorCaught, "Reject Missing Placeholder");
    }

    private static void testIndependentRequestsAndCleanup() {

        RequestContext first = createSingleNameContext("r11", "Jordan Lee");

        RequestContext second = createSingleNameContext("r12", "Alex Carter");

        boolean separateBeforeRelease = first.containsPlaceholder("[[r11:NAME:1]]") && !second.containsPlaceholder("[[r11:NAME:1]]") && second.containsPlaceholder("[[r12:NAME:1]]");

        first.release();
        second.release();

        check(separateBeforeRelease && first.isReleased() && second.isReleased(), "Independent Requests and Mapping Cleanup");
    }

    private static void testProviderErrorNoUnmaskedFallback() {

        providerFailureTest("r13", "Jordan Lee", MockProvider.Mode.ERROR, "Provider Error Has No Unmasked Fallback");
    }

    private static void testProviderTimeoutNoUnmaskedFallback() {

        providerFailureTest("r14", "Alex Carter", MockProvider.Mode.TIMEOUT, "Provider Timeout Has No Unmasked Fallback");
    }

    private static void providerFailureTest(String requestId, String name, MockProvider.Mode mode, String testName) {

        String input = "Met with " + name + " about registration.";

        MockProvider provider = new MockProvider();

        RequestContext context = new RequestContext(requestId);

        boolean errorCaught = false;

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            provider.generateResponse(result.getMaskedText(), PromptLibrary.V1, mode);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        boolean privateOutbound = provider.getLastReceivedText() != null && !provider.getLastReceivedText().contains(name) && provider.getRequestCount() == 1;

        check(errorCaught && privateOutbound, testName);
    }

    private static void testMalformedProviderResponse() {

        String input = "Met with Jordan Lee about registration.";

        RequestContext context = new RequestContext("r15");

        boolean errorCaught = false;

        try {

            MaskingResult result = new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

            String response = new MockProvider().generateResponse(result.getMaskedText(), PromptLibrary.V1, MockProvider.Mode.MALFORMED_RESPONSE);

            new ResponseValidator().validate(response, context);

        } catch (GatewayException error) {

            errorCaught = true;

        } finally {

            context.release();
        }

        check(errorCaught, "Malformed Provider Response Controlled Error");
    }

    private static void testPunctuationCase() {

        String input = "Jordan Lee's email is jordan.lee@example.com, ID 123456789.";

        List<DetectedValue> detections = new SensitiveDataDetector().detect(input);

        boolean correct = detections.size() == 3;

        check(correct, "Punctuation Around Sensitive Values");
    }

    private static void testNameBoundaryFalsePositive() {

        String input = "Discussed Jordanian studies and registration.";

        List<DetectedValue> detections = new SensitiveDataDetector().detect(input);

        check(detections.isEmpty(), "Name Term Does Not Match Inside Larger Word");
    }

    private static void testUnicodeCase() {

        String input = "Discussed résumé requirements with Morgan Smith.";

        List<DetectedValue> detections = new SensitiveDataDetector().detect(input);

        boolean detectedName = detections.stream().anyMatch(item -> item.getCategory() == SensitiveCategory.NAME && item.getValue().equals("Morgan Smith"));

        check(detectedName, "Unicode Text Case");
    }

    private static RequestContext createSingleNameContext(String requestId, String name) {

        String input = "Met with " + name + ".";

        RequestContext context = new RequestContext(requestId);

        new PlaceholderMapper().apply(input, new SensitiveDataDetector().detect(input), new PolicyManager(), context);

        return context;
    }
}