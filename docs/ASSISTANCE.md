# Assistance

## Milestone 1

AI suggested using request-specific placeholders such as `[[r1:NAME:1]]` instead of a generic redaction token.

I accepted the suggestion because unique placeholders allow different values to be tracked and restored safely. I checked the format against the project requirements and used it in the planned cases.

## Milestone 2

AI helped organize the prototype into separate responsibilities for masking, provider behavior, response processing, pipeline coordination, and tests.

I used the suggested separation because it made the pipeline easier to understand and test.

Observed M2 result:

```text
Tests Passed: 5
Tests Failed: 0
```

## Milestone 3

### Refactoring

AI suggested separating detection, policy handling, placeholder mapping, request state, provider behavior, response validation, and restoration.

I implemented these responsibilities in separate classes. The small `SensitiveCategory` and `Policy` enums were kept together in `GatewayTypes.java`.

I verified the refactor through compilation, manual execution, and automated tests.

Observed result:

```text
Tests Passed: 20
Tests Failed: 0
```

### Testing and Evaluation

AI suggested additional cases for overlaps, policy behavior, request isolation, invalid placeholders, provider failures, punctuation, Unicode text, and restoration checks.

I implemented and ran the relevant cases locally.

AI also suggested reporting TP, FP, FN, precision, recall, and protected-value occurrences in the outbound payload.

Observed evaluation:

```text
Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

These values were treated only as results for the included synthetic cases.

### Prompt Comparison

AI helped create Prompt V2 with a more consistent output structure and stronger instructions to preserve placeholders and avoid unsupported information.

I compared V1 and V2 using the same three synthetic cases. The offline mock produced identical outputs because it does not interpret prompt meaning.

I also manually evaluated the same masked cases in ChatGPT outside the Java program. Both prompts preserved placeholders in the tested cases, but V2 produced a more consistent `Advising Summary` / `Action Items` structure.

I selected Prompt V2 for the final workflow.

## Milestone 4

### Programming Paradigm Comparison

AI suggested using `ResponseValidator` for the final programming-paradigm comparison because it has a clear responsibility and can be explained using several programming styles.

I used object-oriented and functional programming for the detailed comparison and briefly considered imperative and logic approaches.

I checked the comparison against the actual Java implementation, including `ResponseValidator`, `RequestContext`, and `GatewayException`.

### Final Demo Planning

AI suggested using the Jordan Lee example as the reliable final demo because one run demonstrates all three supported sensitive categories, repeated-value handling, masking, validation, and restoration.

The final demo input was:

```text
Met with Jordan Lee, student ID 123456789. Jordan Lee needs to complete prerequisite paperwork. Follow-up should be sent to jordan.lee@example.com.
```

I verified the demo by running the final program. The protected values were masked correctly, the repeated name reused the same placeholder, the final output restored the original values, and the program finished with exit code 0.

I also reran the automated tests and evaluation before final submission.

Final results:

```text
Tests Passed: 20
Tests Failed: 0

Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

## Verification

I verified important AI suggestions before including them in the project. Checks included compilation, manual execution, automated tests, detection/privacy metrics, and comparison with the project requirements.