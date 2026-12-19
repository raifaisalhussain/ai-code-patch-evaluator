# Synthetic fixture: page-count

Given a nonnegative number of items and a strictly positive page size,
return the minimum number of pages required to contain all items.
Inputs outside that domain are not covered by this fixture.

The buggy implementation rounds down when there is a remainder. Three
hand-written candidate patches demonstrate distinct evidence categories.

| Candidate | Original tests | Independent tests | Expected evidence |
| --- | --- | --- | --- |
| reference-fix.patch | Pass | Pass | Supported by available tests |
| overflow-prone.patch | Pass | Fail | Independently contradicted |
| always-round-up.patch | Fail | Not run | Rejected |

The overflow-prone patch uses an addition that can overflow a signed Java
integer. Its failure is exposed by boundary inputs deliberately absent
from the original tests. The original tests reject the buggy baseline.

## Manual reproduction

Use a fresh temporary copy of this fixture for each candidate. From that
copy's root, apply exactly one patch and run the original tests:

```sh
git apply --check patches/reference-fix.patch
git apply patches/reference-fix.patch
mkdir -p out
javac -d out src/PageCount.java tests/OriginalTests.java tests/IndependentTests.java
java -cp out OriginalTests
```

Only if the original tests pass, run:

```sh
java -cp out IndependentTests
```

The checks throw AssertionError on failure; no external dependencies are
required. These are synthetic evaluator sanity checks, not measurements
of AI-generated patch quality. The candidate patches were hand-authored,
and the reference fix and independent tests must not appear in inputs
to any future model-generation experiment.
