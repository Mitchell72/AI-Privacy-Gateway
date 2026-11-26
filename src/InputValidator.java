public class InputValidator {
    public void validate(String input) {
        if (input == null || input.isBlank()){
            throw new GatewayException("Input must not be blank.");
        }

        if (input.contains("[[") || input.contains("]]")) {
            throw new GatewayException("Reserved placeholder syntax is not allowed in user input.");
        }
    }
}
