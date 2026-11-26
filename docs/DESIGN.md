# Design

## Scenario and Goal

The intended user is an academic advisor. The system converts rough advising notes into a short summary and action list while preventing selected sensitive information from being sent outside the local privacy boundary.

Supported categories are `NAME`, `EMAIL`, and `STUDENT_ID`.

## Architecture

The M3 pipeline is:

`Advisor Notes -> Input Validation -> Detection -> Policy -> Mapping/Masking -> Offline Mock Provider -> Response Validation -> Local Restoration -> Final Output`

Main components:

- `InputValidator` rejects blank input and reserved placeholder syntax.
- `SensitiveDataDetector` finds supported names, email addresses, and nine-digit student IDs.
- `PolicyManager` applies `MASK` or `REMOVE`. Missing policy entries default to `MASK`.
- `PlaceholderMapper` creates request-specific placeholders and preserves repeated values.
- `RequestContext` owns the current request ID and placeholder mapping.
- `MockProvider` provides deterministic offline behavior and simulated failures.
- `ResponseValidator` rejects malformed, unknown, modified, missing, or foreign-request placeholders.
- `Restorer` restores authorized values after validation.
- `GatewayTests` contains automated M3 tests.
- `EvaluationRunner` reports detection and outbound-privacy metrics.
- `PromptLibrary` stores Prompt V1 and Prompt V2.

## Detection and Overlaps

Names are matched from a small local synthetic term list. Email addresses and student IDs are detected with regular-expression patterns.

Overlaps are resolved deterministically. Candidates are ordered by starting position and then by longer match first. For example, `Jordan Lee` is selected instead of the shorter overlapping `Jordan`.

## Placeholder Format

```text
[[requestID:CATEGORY:number]]
```

Examples:

```text
[[r1:NAME:1]]
[[r1:EMAIL:1]]
[[r1:STUDENT_ID:1]]
```

Repeated occurrences of the same category/value pair reuse the same placeholder within a request.

## Policy

- `MASK` replaces the protected value with a placeholder.
- `REMOVE` removes the protected value from the outbound text.

If no policy is configured, the category defaults to `MASK`. Invalid policy text produces a controlled `GatewayException`.

Values removed by `REMOVE` are not stored in the placeholder map and are not restored later.

## Request State and Lifetime

`RequestContext` keeps the placeholder mapping local to one request. The request ID is included in each placeholder so a response containing a placeholder from another request can be rejected.

At the end of processing, `release()` clears the mapping and marks the context as released.

## Programming-Language Design

### Types and Contracts

`SensitiveCategory` and `Policy` are enums, which limit the program to known category and policy values. `DetectedValue` stores a category, matched value, and source positions. `MaskingResult` carries the masked text and request context.

Method signatures also create clear boundaries between stages. For example, the mapper receives detections, policy, and request state, while the validator receives the provider response and only the current request context.

### State Lifetime

Most processing is local and short-lived. The main mutable security-sensitive state is the placeholder mapping inside `RequestContext`. Keeping it request-local limits accidental cross-request restoration.

### Effects

Detection, policy lookup, mapping, validation, and restoration operate locally. The provider call is treated as the external boundary, although M3 uses an offline mock. Console input/output is handled by `Main`.

### Interfaces and Responsibilities

Separate classes with small public methods are used instead of one large gateway class. This keeps responsibilities visible and makes failure cases easier to test independently.

### Error Handling

Controlled gateway failures use `GatewayException`. Invalid input, invalid policy, provider failures, and invalid provider responses stop the pipeline instead of falling back to an unmasked request.

## Prompt Design

Prompt V1 asks for a short advising summary and follow-up information while preserving placeholders.

Prompt V2 adds a fixed `Advising Summary` / `Action Items` structure and explicitly tells the model not to invent unsupported information or placeholders.

The same three synthetic cases were evaluated with both prompts. Prompt V2 was selected because it produced a more consistent format and contained stronger instructions against unsupported information.

## Language Choice

Java was selected because static typing and class-based organization fit a pipeline with explicit categories, policies, request state, and validation stages. Python would require less code for some string-processing tasks, but Java's compile-time checking and clearer component boundaries are useful for this project.

## Current Limitations

- Names are limited to the local synthetic term list.
- Student IDs are limited to nine-digit values.
- Email detection is regex-based.
- The evaluation dataset is small and synthetic.
- The mock provider is deterministic and does not interpret prompt meaning.
- The Java program does not integrate a live external AI API.
- The current CLI handles one request at a time.
- The separate course JSON I/O Contract was not available in the materials used for this revision, so this implementation does not claim conformance to unspecified JSON fields.