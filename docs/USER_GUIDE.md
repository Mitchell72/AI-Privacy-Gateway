# User Guide

## Purpose

The AI Privacy Gateway accepts one line of synthetic academic-advising notes, protects supported sensitive values locally, sends the protected text through an offline mock provider, validates the response, and restores authorized values locally.

Do not use real student records.

## Requirements

- OpenJDK 24.0.2

## Compile

From the `src` directory:

```text
javac *.java
```

## Run

```text
java Main
```

Example input:

```text
Met with Jordan Lee, student ID 123456789. Jordan Lee needs to complete prerequisite paperwork. Follow-up should be sent to jordan.lee@example.com.
```

Example masked request:

```text
Met with [[r1:NAME:1]], student ID [[r1:STUDENT_ID:1]]. [[r1:NAME:1]] needs to complete prerequisite paperwork. Follow-up should be sent to [[r1:EMAIL:1]].
```

After the provider response passes validation, the original values are restored in the final local output.

## Supported Data

### Names

Names are currently limited to the local synthetic list, including:

- Jordan Lee
- Jordan
- Alex Carter
- Morgan Smith

When matches overlap, the longer match is preferred.

### Student IDs

Student IDs are detected as exactly nine digits.

### Email Addresses

Common email-address formats are detected with a regular expression.

## Privacy Policies

Each category can use `MASK` or `REMOVE`.

If no policy is specified, the category defaults to `MASK`. Invalid policy text produces a controlled error.

The current `Main` workflow uses the configured/default policy rather than an interactive policy menu.

## Placeholder Rules

The syntax `[[...]]` is reserved for the gateway. User input containing reserved placeholder syntax is rejected.

Provider responses are rejected when placeholders are malformed, unknown, modified, missing, or belong to another request.

## Tests

Run:

```text
java GatewayTests
```

Final verified result:

```text
Tests Passed: 20
Tests Failed: 0
```

The test program returns a nonzero exit code if any check fails.

## Evaluation

Run:

```text
java EvaluationRunner
```

Final verified result:

```text
Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

These values apply only to the included synthetic evaluation cases.

## Troubleshooting

If the program reports a placeholder error, verify that the provider response preserved every placeholder exactly.

If compilation fails, confirm that all source files are in the same `src` directory and check:

```text
java -version
javac -version
```