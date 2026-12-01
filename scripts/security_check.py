#!/usr/bin/env python3
"""Simple fail-closed source and JAR integrity audit for Character Styles.

This is NOT a virus scanner, and cannot prove that the mod is risk-free.
It detects common unrelated or unexpected executable/network behavior.
Run automatically before compiling AND on the JAR that will be published.
"""
from pathlib import Path
import re
import sys
import zipfile

BLOCKED_SOURCE_PATTERNS = {
    "arbitrary external process execution": r"\b(?:ProcessBuilder|Runtime\s*\.\s*getRuntime|\.exec\s*\()",
    "network/HTTP or socket clients": r"\b(?:java\.net|javax\.net|okhttp|HttpClient|HttpURLConnection|Socket|WebSocket|URLClassLoader)\b",
    "file read/write outside Minecraft game APIs": r"\b(?:java\.nio\.file|java\.io\.File|FileInputStream|FileOutputStream|RandomAccessFile)\b",
    "native library/dynamic code loading": r"\b(?:System\.loadLibrary|System\.load\s*\(|Class\.forName|java\.lang\.reflect|sun\.misc\.Unsafe)\b",
    "external command or script via Gradle": r"\b(?:Exec|JavaExec|commandLine|ant\.get|curl|wget|powershell|bash -c)\b",
}
BLOCKED_EXTENSIONS = {
    ".exe", ".com", ".bat", ".cmd", ".ps1", ".vbs",
    ".dll", ".dylib", ".so", ".sh", ".jar", ".zip",
}

def audit_source() -> None:
    paths = [
        *Path("src/main/java").rglob("*.java"),
        *Path("src/client/java").rglob("*.java"),
        Path("build.gradle"),
        Path("settings.gradle"),
    ]
    assert paths, "No Java source code to check"
    errors = []
    for file in paths:
        content = file.read_text(encoding="utf-8")
        for reason, pattern in BLOCKED_SOURCE_PATTERNS.items():
            if re.search(pattern, content, re.IGNORECASE):
                errors.append(f"{file}: prohibited behavior: {reason}")
    # Do not silently include mods or dependencies fetched from arbitrary sites.
    build = Path("build.gradle").read_text(encoding="utf-8")
    allowed_dependencies = [
        "com.mojang:minecraft:",
        "net.fabricmc:fabric-loader:",
        "net.fabricmc.fabric-api:fabric-api:",
    ]
    for line in build.splitlines():
        if "modImplementation " in line or "minecraft \"" in line:
            if not any(x in line for x in allowed_dependencies):
                errors.append(f"Unknown runtime dependency: {line.strip()}")
    if errors:
        raise SystemExit("SECURITY CHECK FAILED\n" + "\n".join(errors))
    print(f"Source check passed: {len(paths)} Java/Gradle files, no flagged APIs.")

def audit_jar(filename: Path) -> None:
    if not filename.is_file():
        raise SystemExit(f"JAR not found: {filename}")
    with zipfile.ZipFile(filename) as jar:
        entries = jar.infolist()
        if len(entries) < 5:
            raise SystemExit("JAR contains too few entries to be a usable mod")
        if "fabric.mod.json" not in jar.namelist():
            raise SystemExit("Missing fabric.mod.json")
        found_classes = False
        errors = []
        for e in entries:
            path = e.filename
            if e.is_dir():
                continue
            if (path.startswith("/") or "\\" in path
                    or ".." in Path(path).parts):
                errors.append(f"Unsafe ZIP path: {path}")
            ext = Path(path).suffix.lower()
            if ext in BLOCKED_EXTENSIONS:
                errors.append(f"Unexpected embedded executable/archive: {path}")
            if path.endswith(".class"):
                found_classes = True
                if not path.startswith("vn/characterstyles/"):
                    errors.append(f"Unexpected compiled class outside mod namespace: {path}")
            if e.file_size > 15 * 1024 * 1024:
                errors.append(f"Unusually large embedded object: {path}")
        if not found_classes:
            errors.append("Missing compiled mod classes")
        if errors:
            raise SystemExit("JAR SECURITY CHECK FAILED\n" + "\n".join(errors))
        bad_archive_member = jar.testzip()
        if bad_archive_member is not None:
            raise SystemExit(f"Corrupt archive member: {bad_archive_member}")
    print(f"JAR archive check passed: {len(entries)} entries; no embedded executables or foreign classes.")

if __name__ == "__main__":
    if len(sys.argv) == 2 and sys.argv[1] == "source":
        audit_source()
    elif len(sys.argv) == 3 and sys.argv[1] == "jar":
        audit_jar(Path(sys.argv[2]))
    else:
        raise SystemExit("Usage: security_check.py source | jar PATH_TO_JAR")
