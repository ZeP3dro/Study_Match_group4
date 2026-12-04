"""Display DrogonSec SARIF findings in the Actions summary and annotations."""

from collections import Counter
import html
import json
import os
from pathlib import Path, PurePosixPath
from urllib.parse import quote, unquote


SEVERITIES = ("CRITICAL", "HIGH", "MEDIUM", "LOW", "INFO")
LABELS = {
    "CRITICAL": "🔴 Critical",
    "HIGH": "🟠 High",
    "MEDIUM": "🟡 Medium",
    "LOW": "🔵 Low",
    "INFO": "⚪ Info",
}


def command_value(value):
    """Escape data from the report before emitting a workflow command."""
    return (str(value).replace("%", "%25").replace("\r", "%0D")
            .replace("\n", "%0A").replace(",", "%2C").replace(":", "%3A"))


def table_value(value):
    return html.escape(" ".join(str(value).split())).replace("|", "&#124;")


def findings_from(report):
    findings = []
    for run in report.get("runs", []):
        rules = {rule["id"]: rule for rule in run["tool"]["driver"].get("rules", [])}
        for result in run.get("results", []):
            rule_id = result.get("ruleId", "Unknown rule")
            rule = rules.get(rule_id, {})
            severity = str(rule.get("properties", {}).get("severity", "")).upper()
            if severity not in SEVERITIES:
                severity = {"error": "HIGH", "warning": "MEDIUM"}.get(result.get("level"), "INFO")
            title = rule.get("shortDescription", {}).get("text", rule_id)
            message = result.get("message", {}).get("text", title)
            locations = result.get("locations", [])
            location = locations[0].get("physicalLocation", {}) if locations else {}
            uri = unquote(location.get("artifactLocation", {}).get("uri", ""))
            path = PurePosixPath(uri.replace("\\", "/"))
            file = path.as_posix() if uri and not path.is_absolute() and ".." not in path.parts else ""
            line = location.get("region", {}).get("startLine", 1)
            line = line if isinstance(line, int) and line > 0 else 1
            findings.append({"severity": severity, "title": title, "message": message,
                             "file": file, "line": line, "rule": rule_id})
    return sorted(findings, key=lambda finding: SEVERITIES.index(finding["severity"]))


def publish(findings):
    counts = Counter(finding["severity"] for finding in findings)
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    repository = os.environ["GITHUB_REPOSITORY"]
    revision = os.environ["GITHUB_SHA"]
    summary = ["## DrogonSec security results", "",
               f"**{len(findings)} findings** in the scanned revision `{revision[:7]}`.", "",
               "| " + " | ".join(LABELS.values()) + " |",
               "| " + " | ".join("---" for _ in SEVERITIES) + " |",
               "| " + " | ".join(str(counts[severity]) for severity in SEVERITIES) + " |", "",
               "Scanner findings require review for applicability and false positives.", "",
               f"<details><summary>All {len(findings)} findings</summary>", "",
               "| Severity | Finding and recommended action | Location | Rule |",
               "| --- | --- | --- | --- |"]
    for finding in findings:
        severity = finding["severity"]
        file, line = finding["file"], finding["line"]
        location = "No file location supplied"
        properties = [f"title={command_value(severity + ' - ' + finding['title'])}"]
        if file:
            url = f"{server}/{repository}/blob/{revision}/{quote(file, safe='/')}#L{line}"
            location = f"<a href=\"{html.escape(url, quote=True)}\">{table_value(file)} · {line}</a>"
            properties.extend([f"file={command_value(file)}", f"line={line}"])
        summary.append(f"| {LABELS[severity]} | {table_value(finding['message'])} | "
                       f"{location} | {table_value(finding['rule'])} |")
        level = "notice" if severity in ("LOW", "INFO") else "warning"
        print(f"::{level} {','.join(properties)}::{command_value(finding['message'])}")
    summary.extend(["", "</details>", "",
                    f"[Open Code Scanning alerts]({server}/{repository}/security/code-scanning)", ""])
    with Path(os.environ["GITHUB_STEP_SUMMARY"]).open("a", encoding="utf-8") as output:
        output.write("\n".join(summary))


if __name__ == "__main__":
    report = json.loads(Path(os.environ["SARIF_REPORT"]).read_text(encoding="utf-8"))
    publish(findings_from(report))
