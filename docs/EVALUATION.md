# Evaluation

## M3 Testing

Milestone 3 uses automated tests for normal behavior, edge cases, request isolation, policies, and provider failures.

The test suite covers:

- normal masking and restoration
- repeated sensitive values
- no sensitive information
- multiple entities
- deterministic overlap handling
- reserved placeholder syntax in user input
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

The normal workflow also asserts that original protected values are restored after validation.

Observed result:

```text
Tests Passed: 20
Tests Failed: 0
```

The runner exits with a nonzero status if a test fails.

## Detection and Privacy Metrics

`EvaluationRunner.java` uses four labeled synthetic cases containing supported names, emails, student IDs, repeated values, Unicode text, and one boundary case.

Observed result:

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

The same three masked synthetic cases were also manually evaluated in ChatGPT outside the Java program.

Both prompts preserved placeholders, retained the required advising information, and did not add unsupported facts in the tested cases.

Prompt V2 produced the more consistent output structure and included stronger instructions against unsupported information.

### Selected Prompt

Prompt V2 was selected for the current workflow.

## Limitations

- The synthetic name list is small.
- Student ID detection assumes exactly nine digits.
- Email detection is regex-based.
- The evaluation dataset is small.
- The mock provider does not evaluate prompt meaning.
- Manual ChatGPT prompt results are separate from the Java implementation.
- No live AI API is integrated.
- The current workflow is single-turn.