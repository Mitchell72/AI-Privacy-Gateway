# Evaluation

## Final Testing

The final project uses automated tests for normal behavior, edge cases, request isolation, policies, and provider failures.

The test suite covers:

- normal masking and restoration
- repeated sensitive values
- no sensitive information
- multiple entities
- deterministic overlap handling
- reserved placeholder syntax
- default `MASK`
- `REMOVE`
- invalid policy
- independent requests and cleanup
- foreign-request placeholders
- unknown or modified placeholders
- malformed or incomplete placeholders
- missing placeholders
- provider error
- provider timeout
- malformed provider response
- punctuation
- name-boundary false positives
- one Unicode case

The normal workflow also checks that protected values are restored after successful validation.

Final verified result:

```text
Tests Passed: 20
Tests Failed: 0
```

The runner exits with a nonzero status if a test fails.

## Detection and Privacy Metrics

`EvaluationRunner.java` uses four labeled synthetic cases containing supported names, emails, student IDs, repeated values, Unicode text, and one boundary case.

Final verified result:

```text
Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

These results describe only the included synthetic cases and should not be interpreted as general real-world detection accuracy.

A protected-value occurrence remaining in the outbound payload is counted as a privacy leak. No such occurrences were observed in the labeled cases.

## Policy and Request Validation

The tests verify that missing policy entries default to `MASK`, `REMOVE` prevents the protected value from being sent outbound, and invalid policy text returns a controlled error.

Independent requests use separate `RequestContext` objects, and mappings are released after use.

The response validator rejects placeholders that are foreign, unknown, modified, malformed, incomplete, or missing from the response. Repeated valid placeholders are allowed.

## Provider Failure Evaluation

The offline mock provider can simulate a normal response, malformed response, provider error, or timeout.

Failure tests confirm that the gateway stops with a controlled error and does not resend the original unmasked input.

## Prompt Comparison

Two prompts were compared using the same three synthetic advising cases.

Prompt V1 asks for a short advising summary and important follow-up information while preserving placeholders.

Prompt V2 asks for a concise `Advising Summary` followed by `Action Items`, requires every placeholder to remain unchanged, and tells the model not to invent unsupported facts or placeholders.

### Offline Mock Result

The Java mock produced the same deterministic output for V1 and V2 because it records the prompt but does not interpret its meaning. This limitation was not used to claim that one prompt was better.

### Manual ChatGPT Comparison

The same three masked synthetic cases were manually evaluated in ChatGPT outside the Java program.

Both prompts preserved placeholders, retained the required advising information, and did not add unsupported facts in the tested cases.

Prompt V2 produced the more consistent output structure and included stronger instructions against unsupported information.

### Selected Prompt

Prompt V2 was selected for the final workflow.

## Final M4 Verification

Before final submission, the complete test suite, evaluation runner, and official demo were run again.

Automated test result:

```text
Tests Passed: 20
Tests Failed: 0
```

Detection and privacy evaluation:

```text
Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

The official final demo used:

```text
Met with Jordan Lee, student ID 123456789. Jordan Lee needs to complete prerequisite paperwork. Follow-up should be sent to jordan.lee@example.com.
```

The demo successfully masked the name, repeated name, student ID, and email before the provider stage. The provider response passed validation, the protected values were restored locally, and the program finished with exit code 0.

## Limitations

- The synthetic name list is small.
- Student ID detection assumes exactly nine digits.
- Email detection is regex-based.
- The evaluation dataset is small.
- The mock provider does not evaluate prompt meaning.
- Manual ChatGPT prompt results are separate from the Java implementation.
- No live AI API is integrated.
- The current workflow is single-turn.