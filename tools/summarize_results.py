"""Summarize surefire results; fail only on UNEXPECTED failures.

Tests in KnownBugsTest document real product bugs and are expected to fail.
Any other failure means the framework, the environment or a previously-working feature broke.
Writes a Markdown summary to $GITHUB_STEP_SUMMARY when running in GitHub Actions.
Usage: python3 tools/summarize_results.py [target/surefire-reports]
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
cases = []
for path in glob.glob(os.path.join(report_dir, "TEST-*.xml")):
    for tc in ET.parse(path).getroot().iter("testcase"):
        cls = tc.get("classname", "").split(".")[-1]
        problem = tc.find("failure") if tc.find("failure") is not None else tc.find("error")
        skipped = tc.find("skipped") is not None
        status = "skipped" if skipped else ("failed" if problem is not None else "passed")
        msg = " ".join((problem.get("message") or "").split())[:160] if problem is not None else ""
        cases.append((cls, tc.get("name"), status, msg))

if not cases:
    print("No test results found in", report_dir)
    sys.exit(1)

total = len(cases)
passed = sum(1 for c in cases if c[2] == "passed")
failed = [c for c in cases if c[2] == "failed"]
expected = [c for c in failed if c[0] == "KnownBugsTest"]
unexpected = [c for c in failed if c[0] != "KnownBugsTest"]

lines = [
    "## API test results",
    "",
    "| Total | Passed | Failed (known product bugs) | Failed (unexpected) | Pass rate |",
    "|---|---|---|---|---|",
    f"| {total} | {passed} | {len(expected)} | {len(unexpected)} | {passed / total:.1%} |",
    "",
]
if expected:
    lines += ["### Known product bugs (expected failures, see docs/bug-reports.md)", ""]
    lines += [f"- `{c[1]}`: {c[3]}" for c in expected] + [""]
if unexpected:
    lines += ["### Unexpected failures", ""]
    lines += [f"- `{c[0]}.{c[1]}`: {c[3]}" for c in unexpected] + [""]

text = "\n".join(lines)
print(text)
summary = os.environ.get("GITHUB_STEP_SUMMARY")
if summary:
    with open(summary, "a", encoding="utf-8") as f:
        f.write(text + "\n")

sys.exit(1 if unexpected else 0)
