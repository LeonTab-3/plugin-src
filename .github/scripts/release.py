"""Publishes dist/*.jar as a release. Names and descriptions come from the tables in README.md."""
import os
import re
import subprocess

repo, tag, sha = os.environ['GH_REPO'], 'build-' + os.environ['GITHUB_RUN_NUMBER'], os.environ['GITHUB_SHA']
base = f'https://github.com/{repo}/releases/download/{tag}'
notes = ['Tested on Paper 1.20.4 and 1.21.1. Click a plugin to download it, or take `all-plugins.zip` for everything.']
assets = ['all-plugins.zip#All plugins in one zip']
listed = set()

for line in open('README.md', encoding='utf-8'):
    heading = re.match(r'### (.+)', line)
    row = re.match(r'\| \[([^\]]+)\]\([^)#]+\) \| (.+?) \| ([^|]*?) \|', line)
    if heading:
        category = heading.group(1).strip()
    elif row and os.path.exists(f'dist/{row.group(1)}.jar'):
        name, text, commands = row.groups()
        if not any(n == f'\n## {category}\n' for n in notes):
            notes += [f'\n## {category}\n', '| Download | What it does | Commands |', '|---|---|---|']
        notes.append(f'| [{name}]({base}/{name}.jar) | {text} | {commands} |')
        plain = re.sub(r'\[([^\]]+)\]\([^)]+\)|`', r'\1', text)
        label = ''.join(c for c in plain if ord(c) < 0x2000).strip()  # GitHub rejects emoji in labels
        assets.append(f'dist/{name}.jar#{name}.jar - {label}')
        listed.add(f'{name}.jar')

# A jar without a table row is still published.
assets += [f'dist/{jar}' for jar in sorted(os.listdir('dist')) if jar.endswith('.jar') and jar not in listed]

with open('notes.md', 'w', encoding='utf-8') as out:
    out.write('\n'.join(notes) + '\n')
subprocess.run(['gh', 'release', 'create', tag, *assets, '--target', sha,
                '--title', f'Plugins ({tag.replace("-", " ")})', '--notes-file', 'notes.md', '--latest'], check=True)
