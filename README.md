# AI Code Patch Evaluator

A research-oriented framework for evaluating the correctness and reliability of AI-generated Java software patches beyond conventional test suite pass rates.

**Status:** Early-stage research project. The research protocol, initial Java outcome-classification model and first synthetic defect fixture are available. The execution harness, benchmark integration and empirical results are not yet available.

## Motivation

A generated patch may compile and pass the existing test suite while leaving the original defect unresolved, introducing a regression, or altering behaviour outside the tested cases. Passing tests provides evidence of correctness, but is not a proof of semantic equivalence or complete correctness.

This project aims to measure the gap between conventional test-suite success and the additional evidence obtained through independent validation.

## Research questions

1. Among generated patches that pass the original test suite, what proportion fail independent, defect-focused or regression tests?
2. Which failure categories are exposed by additional validation, and under what conditions?
3. What is the incremental fault-detection benefit and execution cost of targeted validation compared with broader regression testing?
4. As a secondary investigation, does the amount of source-code context supplied to a model influence independently validated patch outcomes?

These are empirical questions, not assumed findings.

## Planned evaluation protocol

- Begin with small, deterministic Java fixtures containing known defects and deliberately incorrect patches to verify the evaluator.
- Pilot a subset of public real-world Java defects from [Defects4J](https://github.com/rjust/defects4j), recording benchmark version, project, bug identifier and required runtime.
- Generate or import candidate patches under controlled conditions. Keep reference fixes and independent validation tests out of model inputs.
- Apply each candidate in a fresh isolated workspace with resource limits and no credentials. Disable network access during untrusted code execution where feasible.
- Record patch applicability, compilation status, original test outcomes, additional test outcomes and runtime separately. Retain timeouts and infrastructure failures as distinct outcomes rather than silently discarding them.
- Validate independent tests against known buggy and fixed versions where applicable; review their expected behaviour against the defect specification rather than assuming every deviation from a reference implementation is incorrect.
- Publish versioned configurations, test definitions, aggregate metrics and reproducible analysis. Do not claim measured results until experiments have been executed.

### Evidence categories

| Category | Interpretation |
| --- | --- |
| Rejected | Candidate cannot be applied, compiled or pass the original tests. Record the specific reason. |
| Independently contradicted | Original tests pass but a validated additional test demonstrates a defect or regression. |
| Supported by available tests | Original and additional tests pass; correctness is not proven. |
| Inconclusive | Validation is incomplete, infrastructure failed or the observed behavioural difference lacks a reliable oracle. |

### Primary metrics

- Original test-suite pass rate across attempted candidates, with denominator and infrastructure exclusions reported.
- Additional-test failure rate among original-test-passing candidates with completed independent validation; report incomplete validation separately.
- Incremental defects detected by each validation strategy and its execution time.
- Outcome counts by defect and model configuration, with uncertainty estimates accounting for repeated candidates on the same defect when the sample permits.

The pilot will establish feasibility before the sample size, model selection and statistical comparisons are finalised.

## Proposed architecture

```text
Public benchmark / deterministic fixtures
                 |
        Candidate patch input
                 |
      Isolated workspace runner
                 |
      Apply -> Compile -> Original tests
                 |
          Independent validation
                 |
       Structured evidence records
                 |
       Analysis and reporting
```

## Planned technology

| Component | Approach |
| --- | --- |
| Evaluation harness | Java 21 and Maven |
| Unit tests | JUnit 5 |
| Benchmark | Defects4J; benchmark-specific JDK and tool versions |
| Isolation | Docker with explicit resource and network controls |
| Evidence | Versioned machine-readable experiment records |
| Analysis | Python, with reproducible scripts |

Start with a small command-line evaluator and deterministic fixtures. Model adapters, dashboards and service infrastructure are optional later extensions, justified by experimental needs.

## Build and test

Requires JDK 21 and Maven 3.9 or later.

```bash
mvn test
```

The initial domain model records each evaluation stage and classifies the resulting evidence. Unit tests cover candidate failures, incomplete validation, operational errors, and invalid stage ordering. This code does not yet execute candidate patches or benchmark experiments.

## Synthetic fixtures

The [page-count fixture](fixtures/page-count/README.md) includes a buggy Java implementation, original and independent tests, and three hand-authored patches illustrating rejection, independent contradiction and support by available tests. These are deterministic sanity checks, not empirical AI evaluation results.

## Development roadmap

- [x] Define research scope and initial evaluation protocol.
- [x] Establish Java build and initial evidence domain model.
- [x] Add initial deterministic defect and patch fixtures.
- [ ] Implement candidate execution and structured outcome recording.
- [ ] Integrate a pinned Defects4J pilot environment.
- [ ] Implement independent validation and regression checks.
- [ ] Run a documented pilot and refine the protocol before larger experiments.
- [ ] Publish reproducible results, limitations and a technical report.

## Limitations and research integrity

Test suites are incomplete correctness oracles. Additional tests can be biased or incorrect; benchmark contamination, model variability, defect selection and execution environment differences may affect results. These limitations will be reported explicitly. The project uses public or independently created materials only; no proprietary employer or client data is included.

The project is developed with AI-assisted implementation and documentation under Faisal Hussain's direction and review. Experimental findings will be distinguished from proposals and illustrative examples.

## Licence

Original project code is licensed under the [Apache License 2.0](LICENSE). Third-party benchmark materials remain subject to their respective licences.

## Maintainer

[Faisal Hussain](https://github.com/raifaisalhussain)
