"""Compile the dependency-free simulation core with a Java 21 JDK."""
import argparse
from pathlib import Path
import os
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]


def build(output: Path) -> None:
    output = output.resolve()
    output.parent.mkdir(parents=True, exist_ok=True)
    sources = sorted((ROOT / "src/main/java").rglob("*.java"))
    if not sources:
        raise RuntimeError("No Java sources found")
    with tempfile.TemporaryDirectory(dir=output.parent) as tmp:
        work = Path(tmp)
        classes = work / "classes"
        classes.mkdir()
        args = work / "sources.txt"
        args.write_text("\n".join('"' + source.as_posix() + '"' for source in sources),
                        encoding="utf-8")
        subprocess.run(["javac", "--release", "21", "-encoding", "UTF-8",
                        "-d", str(classes), "@" + str(args)], check=True)
        artifact = work / "core.jar"
        subprocess.run(["jar", "--create", "--file", str(artifact),
                        "--date=2020-01-01T00:00:00Z", "-C", str(classes), "."], check=True)
        os.replace(artifact, output)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=ROOT / "build/livingvillages.jar")
    args = parser.parse_args()
    build(args.output)
    print(args.output.resolve())


if __name__ == "__main__":
    main()
