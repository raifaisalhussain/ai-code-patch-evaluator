#!/usr/bin/env bash
# AI-assisted fixture sanity check. Run only the bundled trusted candidates.
# Temporary copies prevent source mutation; this is not a security sandbox.
set -euo pipefail
fixture=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT

check_suite() {
    local suite=$1 expected=$2 log status=0 actual
    log=$(java -cp out "$suite" 2>&1) || status=$?
    if [[ $status == 0 ]]; then
        actual=pass
    elif [[ $status == 1 && $log == *'java.lang.AssertionError: Expected '* ]]; then
        actual=fail
    else
        printf '%s\n' "$log" >&2
        return 1
    fi
    printf '%s: %s (expected %s)\n' "$suite" "$actual" "$expected"
    [[ $actual == "$expected" ]]
}

check_candidate() (
    local candidate=$1 original=$2 independent=$3
    mkdir -- "$work/$candidate"
    cd -- "$work/$candidate"
    cp -R -- "$fixture/src" "$fixture/tests" .
    if [[ $candidate != baseline ]]; then
        git apply --check "$fixture/patches/$candidate.patch"
        git apply "$fixture/patches/$candidate.patch"
    fi
    mkdir out
    javac --release 21 -d out src/PageCount.java tests/OriginalTests.java tests/IndependentTests.java
    printf '%s\n' "$candidate"
    check_suite OriginalTests "$original"
    if [[ $original == pass ]]; then
        check_suite IndependentTests "$independent"
    fi
)

check_candidate baseline fail not-run
check_candidate always-round-up fail not-run
check_candidate overflow-prone pass fail
check_candidate reference-fix pass pass
