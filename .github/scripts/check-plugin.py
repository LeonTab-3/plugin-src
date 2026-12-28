"""Checks a plugin jar for mistakes that only show up when the server starts."""
import pathlib
import re
import sys
import zipfile

import yaml

jar_path, source_dir = sys.argv[1:]
problems = []

with zipfile.ZipFile(jar_path) as jar:
    names = set(jar.namelist())
    config = yaml.safe_load(jar.read("plugin.yml")) if "plugin.yml" in names else None

if config is None:
    problems.append("plugin.yml is missing")
else:
    main_class = str(config.get("main")).replace(".", "/") + ".class"
    if main_class not in names:
        problems.append(f"main class {config.get('main')} is not in the jar")

    # Without quotes, YAML turns 1.20 into the number 1.2
    if not isinstance(config.get("api-version"), str):
        problems.append("api-version is missing or not in quotes")

    source = "\n".join(
        path.read_text(encoding="utf-8")
        for path in pathlib.Path(source_dir, "src/main/java").rglob("*.java")
    )
    for command in re.findall(r'getCommand\("([^"]+)"\)', source):
        if command not in (config.get("commands") or {}):
            problems.append(f"command {command} is not in the plugin.yml")

    if "saveDefaultConfig()" in source and "config.yml" not in names:
        problems.append("saveDefaultConfig() is used, but config.yml is missing")

for problem in problems:
    print(f"::error title={source_dir}::{problem}")
sys.exit(1 if problems else 0)
