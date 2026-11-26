public class PromptLibrary {

    public static final String V1 = "Summarize these academic advising notes into a short summary, add a list of important follow-up information, preserve all placeholders exactly as they are given. Do not modify, remove, or create any placeholders.";

    public static final String V2 = "Create a concise academic advising summary followed by an Action Items section. Include only information supported by the notes. Preserve every placeholder exactly, do not invent placeholders, and do not add facts that are not present in the notes.";

    private PromptLibrary() {
    }
}