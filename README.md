# AI Privacy Gateway

## Overview

The AI Privacy Gateway is a Java command-line project for academic advising notes. It detects selected sensitive information locally, applies privacy policy, sends only protected text to a deterministic offline mock provider, validates the response, and restores authorized values locally.

Supported sensitive categories:

- `NAME`
- `EMAIL`
- `STUDENT_ID`

The project uses synthetic data only.

## Final Project Status

The final project includes deterministic overlap handling, `MASK` and `REMOVE` policies, request-local mappings and cleanup, strict placeholder validation, simulated provider failures, automated tests, detection/privacy metrics, a two-prompt comparison, and a documented final demo.

## Main Pipeline

`Input -> Validation -> Detection -> Policy -> Mapping/Masking -> Offline Mock Provider -> Response Validation -> Local Restoration -> Output`

Sensitive values remain local during the provider step.

## Requirements

- Java / OpenJDK 24.0.2

## Compile and Run

From the `src` directory:

```text
javac *.java
java Main
```

Example input:

```text
Met with Jordan Lee, student ID 123456789. Jordan Lee needs to complete prerequisite paperwork. Follow-up should be sent to jordan.lee@example.com.
```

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

Run the evaluation with:

```text
java EvaluationRunner
```

Final verified metrics:

```text
Detection TP: 7
Detection FP: 0
Detection FN: 0
Precision: 1.000
Recall: 1.000
Outbound privacy leaks: 0
```

These metrics apply only to the documented synthetic evaluation cases.

## Documentation

- `docs/DESIGN.md` - architecture and programming-language design decisions
- `docs/USER_GUIDE.md` - running and using the program
- `docs/EVALUATION.md` - tests, metrics, prompt comparison, and limitations
- `docs/ASSISTANCE.md` - important AI assistance and verification

## M4 Final Demo

The final project demo uses the main command-line workflow.

Run:

```text
java Main
```

Use this synthetic advising input:

```text
Met with Jordan Lee, student ID 123456789. Jordan Lee needs to complete prerequisite paperwork. Follow-up should be sent to jordan.lee@example.com.
```

The demo shows:

- `Jordan Lee` masked as a `NAME`
- the repeated name using the same placeholder
- `123456789` masked as a `STUDENT_ID`
- `jordan.lee@example.com` masked as an `EMAIL`
- only the masked request reaching the provider stage
- response validation
- local restoration of the protected values
- successful final advising output

This demo uses synthetic information only and does not contact a live AI service.

## Current Limitations

The detector uses a small synthetic name list, student IDs are limited to nine-digit values, and email detection uses a regular expression. The Java program uses an offline mock provider rather than a live AI API and handles one request at a time.