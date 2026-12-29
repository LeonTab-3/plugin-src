"""One page of text per plugin, taken from README.md, plugin.yml and config.yml."""
import os
import re

import yaml

REPO = 'LeonTab-3/plugin-src'
ROW = re.compile(r'\| \[([^\]]+)\]\([^)#]+\) \| (.+?) \| ([^|]*?) \|')
NEEDS_1_21 = {'blacklist', 'Killtoken'}


def _read(path):
    if not os.path.exists(path):
        return ''
    with open(path, encoding='utf-8', errors='replace') as file:
        return file.read()


def _cell(value):
    return ' '.join(str(value or '').split()).replace('|', '\\|')


def plugins():
    """Yields (folder, category, description, plugin.yml as dict) for every plugin in the README tables."""
    category = ''
    for line in _read('README.md').splitlines():
        if line.startswith('### '):
            category = line[4:].strip()
        row = ROW.match(line)
        if row and os.path.isdir(row.group(1)):
            name = row.group(1)
            meta = yaml.safe_load(_read(f'{name}/src/main/resources/plugin.yml')) or {}
            yield name, category, row.group(2), meta


def tag(name, meta):
    return f'{name}-v{meta.get("version", "1.0")}'


def page(name, category, text, meta):
    jar = f'https://github.com/{REPO}/releases/download/{tag(name, meta)}/{name}.jar'
    server = '1.21' if name in NEEDS_1_21 else '1.20.4'
    needs = [f'Paper {server} or newer', 'Java 17, and 21 for Minecraft 1.20.5 and newer']
    needs += [str(plugin) for plugin in meta.get('depend') or []]
    out = [text, '', f'**[Download {name}.jar]({jar})** · Category: {category}', '',
           '## Installation', '', f'1. Put `{name}.jar` into the `plugins` folder of your server.',
           '2. Restart the server.', '', '## Requirements', ''] + [f'- {need}' for need in needs]

    commands = meta.get('commands') or {}
    if commands:
        out += ['', '## Commands', '', '| Command | What it does | Usage |', '|---|---|---|']
        for command, info in commands.items():
            info = info or {}
            usage = _cell(info.get('usage')).replace('<command>', command)
            out.append(f'| `/{command}` | {_cell(info.get("description"))} | {f"`{usage}`" if usage else ""} |')

    permissions = meta.get('permissions') or {}
    if permissions:
        out += ['', '## Permissions', '', '| Permission | What it allows | Default |', '|---|---|---|']
        for permission, info in permissions.items():
            info = info or {}
            default = str(info.get('default', 'op')).lower()
            out.append(f'| `{permission}` | {_cell(info.get("description"))} | {default} |')

    config = _read(f'{name}/src/main/resources/config.yml').strip()
    if config:
        out += ['', '## Configuration', '', f'After the first start the settings are in `plugins/{meta.get("name", name)}/config.yml`.',
                '', '<details><summary>Default config.yml</summary>', '', '```yaml', config, '```', '', '</details>']
    return '\n'.join(out) + '\n'
