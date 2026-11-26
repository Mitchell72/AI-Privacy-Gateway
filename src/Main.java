import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("AI Privacy Gateway - Advising Summary");
        System.out.println("Enter advising notes:");

        String notes = scanner.nextLine();
        String requestId = "r1";

        InputValidator inputValidator = new InputValidator();
        SensitiveDataDetector detector = new SensitiveDataDetector();
        PolicyManager policyManager = new PolicyManager();
        PlaceholderMapper mapper = new PlaceholderMapper();
        MockProvider provider = new MockProvider();
        ResponseValidator responseValidator = new ResponseValidator();
        Restorer restorer = new Restorer();
        RequestContext context = new RequestContext(requestId);

        try {
            inputValidator.validate(notes);
            List<DetectedValue> detections = detector.detect(notes);

            MaskingResult maskingResult = mapper.apply(notes, detections, policyManager, context);

            System.out.println("\nMasked Request:");
            System.out.println(maskingResult.getMaskedText());

            String providerResponse = provider.generateResponse(maskingResult.getMaskedText(), PromptLibrary.V2, MockProvider.Mode.NORMAL);

            responseValidator.validate(providerResponse, context);
            String finalOutput = restorer.restore(providerResponse, context);

            System.out.println("\nFinal Output:");
            System.out.println(finalOutput);
        } catch (GatewayException error) {
            System.out.println("\nERROR:");
            System.out.println(error.getMessage());
        } finally {
            context.release();
            scanner.close();
        }
    }
}