#!/usr/bin/env python3
"""Builds the self-contained Bounty Harvest release archive.

The archive keeps the repository layout so every README link still resolves
after extraction. It contains the installable mod jar, user documentation,
original preview images, complete source and build/generator scripts, but no
Gradle caches, build output, test worlds or user-supplied reference mods.
"""

from __future__ import annotations

import hashlib
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest().upper()


def main():
    props = (ROOT / "gradle.properties").read_text(encoding="utf-8")
    version = re.search(r"^mod_version=(.+)$", props, re.M).group(1).strip()
    package_name = f"bountyharvest-{version}"
    output = ROOT / "release" / f"{package_name}-package.zip"
    if output.exists():
        output.unlink()

    top_level_files = [
        "README.md", "LICENSE", "build.gradle", "gradle.properties",
        "settings.gradle", "gradlew", "gradlew.bat", ".gitignore", ".gitattributes",
    ]
    directories = ["docs", "src", "tools", "gradle"]
    jar_rel = f"release/bountyharvest-{version}-neoforge-26.3.jar"

    files: list[tuple[str, bytes]] = []
    for name in top_level_files:
        files.append((name, (ROOT / name).read_bytes()))
    for directory in directories:
        for path in sorted((ROOT / directory).rglob("*")):
            if not path.is_file() or "__pycache__" in path.parts or path.suffix in {".pyc", ".pyo", ".log"}:
                continue
            files.append((path.relative_to(ROOT).as_posix(), path.read_bytes()))
    files.append((jar_rel, (ROOT / jar_rel).read_bytes()))
    files.sort(key=lambda item: item[0])

    checksum_targets = ["README.md", "LICENSE", "docs/verification.md", jar_rel]
    file_map = dict(files)
    checksums = "".join(f"{sha256(file_map[name])} *{name}\n" for name in checksum_targets)

    with zipfile.ZipFile(output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for relative, data in files:
            archive.writestr(f"{package_name}/{relative}", data)
        archive.writestr(f"{package_name}/SHA256SUMS.txt", checksums.encode("utf-8"))

    # Verify archive integrity, jar checksum, and every local README link.
    with zipfile.ZipFile(output) as archive:
        bad = archive.testzip()
        if bad is not None:
            raise SystemExit(f"corrupt entry in archive: {bad}")
        names = set(archive.namelist())
        jar_hash = sha256(archive.read(f"{package_name}/{jar_rel}"))
        if jar_hash != sha256((ROOT / jar_rel).read_bytes()):
            raise SystemExit("jar in archive does not match release jar")
        readme = archive.read(f"{package_name}/README.md").decode("utf-8")
        local_links = [link for link in re.findall(r"!?\[[^\]]*\]\(([^)]+)\)", readme)
                       if not link.startswith(("http://", "https://", "#"))]
        missing = [link for link in local_links
                   if f"{package_name}/{link}" not in names]
        if missing:
            raise SystemExit(f"README links missing from archive: {missing}")
        entry_count = len(names)

    print(f"created {output.relative_to(ROOT)}")
    print(f"size: {output.stat().st_size} bytes")
    print(f"sha256: {sha256(output.read_bytes())}")
    print(f"entries: {entry_count} (root folder: {package_name}/)")
    print(f"jar sha256: {jar_hash}")
    print(f"README local links verified: {len(local_links)}")


if __name__ == "__main__":
    main()
