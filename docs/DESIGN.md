# Design

## Scenario and Goal

The intended user is an academic advisor. The system converts rough advising notes into a short summary and action list while preventing selected sensitive information from being sent outside the local privacy boundary.

Supported categories are `NAME`, `EMAIL`, and `STUDENT_ID`.

## Architecture

The final pipeline is:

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
- `GatewayTests` contains automated project tests.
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

Method signatures also create clear boundaries between stages. The mapper receives detections, policy, and request state, while the validator receives the provider response and the current request context.

### State Lifetime

Most processing is local and short-lived. The main mutable security-sensitive state is the placeholder mapping inside `RequestContext`. Keeping it request-local limits accidental cross-request restoration.

### Effects

Detection, policy lookup, mapping, validation, and restoration operate locally. The provider call is treated as the external boundary, although the final project uses an offline mock provider. Console input/output is handled by `Main`.

### Interfaces and Responsibilities

Separate classes with small public methods are used instead of one large gateway class. This keeps responsibilities visible and makes failure cases easier to test independently.

### Error Handling

Controlled gateway failures use `GatewayException`. Invalid input, invalid policy, provider failures, and invalid provider responses stop the pipeline instead of falling back to an unmasked request.

## Prompt Design

Prompt V1 asks for a short advising summary and follow-up information while preserving placeholders.

Prompt V2 adds a fixed `Advising Summary` / `Action Items` structure and explicitly tells the model not to invent unsupported information or placeholders.

The same three synthetic cases were evaluated with both prompts. Prompt V2 was selected because it produced a more consistent format and contained stronger instructions against unsupported information.

## Language Choice

Java was selected because static typing and class-based organization fit a pipeline with explicit categories, policies, request state, and validation stages.

Python would require less code for some string-processing tasks, but Java's compile-time checking and clearer component boundaries are useful for keeping the gateway organized and predictable.

## M4 Programming Paradigm Comparison

For the final design comparison, I considered how the `ResponseValidator` component could be expressed using object-oriented, functional, imperative, and logic programming approaches.

### Object-Oriented Approach

The current implementation treats response validation as a separate responsibility represented by the `ResponseValidator` class. Its `validate` method receives the provider response and the current `RequestContext`.

This fits the rest of the Java project because request state is already represented by an object. `RequestContext` manages the request ID and authorized placeholder mapping, while `ResponseValidator` focuses only on deciding whether a provider response is valid.

An advantage of this design is that responsibilities remain separated. Placeholder rules can be changed without modifying the detector, mapper, provider, or restoration components.

The main disadvantage is that the object-oriented version requires more classes and structure than a smaller implementation. For this project, that extra organization is useful because validation is part of the privacy boundary.

### Functional Approach

A functional design could treat validation as a transformation from immutable inputs to a validation result.

Instead of throwing `GatewayException`, a function could receive the response and authorized placeholders and return either a valid result or an error value.

Individual rules could also be separated into smaller functions for checking syntax, request IDs, and authorized placeholders.

This could make each rule easier to test and reduce reliance on mutable state. However, the current Java project already uses `RequestContext` and exception-based error handling throughout the gateway. Changing only the validator to a strongly functional style would make the design less consistent.

### Object-Oriented vs. Functional

Both approaches can enforce the same privacy rules.

The object-oriented design emphasizes separate components and responsibilities. The functional design would emphasize immutable values and composition of smaller validation rules.

For the current Java gateway, the object-oriented approach is a better fit because it matches the language, the existing architecture, and the project's exception-based error handling.

### Imperative Approach

The current validator also uses imperative programming internally. It performs checks in sequence, uses loops and conditionals, records observed placeholders, and throws an error when a rule fails.

This is straightforward for validation because the order of the checks is easy to follow. Placing all of this logic directly inside `Main`, however, would make the overall pipeline harder to understand.

### Logic Approach

A logic-programming approach could describe validation as a set of rules. For example, a placeholder could be considered authorized when its request ID matches the current request, its category is valid, and it exists in the current mapping.

This could express the rules clearly, but it would not fit naturally with the rest of the Java project and would add unnecessary complexity for this component.

### Final Design Choice

The object-oriented design remains the best fit for this project. It keeps response validation separate from provider behavior and restoration and works naturally with Java's type and exception systems.

The comparison also shows that each paradigm has useful ideas. Functional programming could improve immutability and composition, imperative programming makes sequential checks easy to follow, and logic programming could describe authorization rules declaratively.

## Current Limitations

- Names are limited to the local synthetic term list.
- Student IDs are limited to nine-digit values.
- Email detection is regex-based.
- The evaluation dataset is small and synthetic.
- The mock provider is deterministic and does not interpret prompt meaning.
- The Java program does not integrate a live external AI API.
- The current CLI handles one request at a time.
- The separate course JSON I/O Contract was not available in the materials used for this revision, so this implementation does not claim conformance to unspecified JSON fields.