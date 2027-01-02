"""Gives every plugin its own release. Existing ones are only touched when the plugin's code changed."""
import subprocess
import sys
import time

sys.path.insert(0, '.github/scripts')
from plugins import page, plugins, tag  # noqa: E402

PAUSE = 8          # GitHub refuses accounts that create content too quickly
RETRY_AFTER = 600


def run(*args, check=True):
    return subprocess.run(args, check=check, capture_output=True, text=True)


def releases():
    """Tag -> (id, is draft) of every release that exists."""
    lines = run('gh', 'api', '--paginate', 'repos/{owner}/{repo}/releases?per_page=100',
                '--jq', '.[] | [.tag_name, (.id|tostring), (.draft|tostring)] | @tsv').stdout.splitlines()
    return {t: (i, d == 'true') for t, i, d in (line.split('\t') for line in lines)}


def publish(name, category, text, meta, existing, sha):
    name_tag, jar = tag(name, meta), f'dist/{name}.jar'
    with open('plugin-notes.md', 'w', encoding='utf-8') as out:
        out.write(page(name, category, text, meta))
    release = existing.get(name_tag)
    if release and release[1]:  # left over from a failed attempt
        run('gh', 'api', '-X', 'DELETE', 'repos/{owner}/{repo}/releases/' + release[0])
        release = None
    if not release:
        run('gh', 'release', 'create', name_tag, jar, '--target', sha, '--latest=false',
            '--title', f'{name} {meta.get("version", "1.0")}', '--notes-file', 'plugin-notes.md')
    elif run('git', 'diff', '--quiet', name_tag, 'HEAD', '--', name, f':(exclude){name}/README.md',
             check=False).returncode == 1:
        run('gh', 'release', 'upload', name_tag, jar, '--clobber')
        run('gh', 'release', 'edit', name_tag, '--notes-file', 'plugin-notes.md')
        # Otherwise the next run would find the same difference and upload it again
        run('gh', 'api', '-X', 'PATCH', 'repos/{owner}/{repo}/git/refs/tags/' + name_tag, '-f', 'sha=' + sha,
            '-F', 'force=true')
    else:
        return False
    return True


def main(sha):
    failed = []
    existing = None  # Asking for every plugin again would use up the hourly limit
    for plugin in plugins():
        for attempt in range(1, 8):
            try:
                if existing is None:
                    existing = releases()
                if publish(*plugin, existing, sha):
                    print('published', plugin[0], flush=True)
                    time.sleep(PAUSE)
                break
            except subprocess.CalledProcessError as error:
                print(plugin[0], 'attempt', attempt, error.stderr.strip()[:300], flush=True)
                existing = None  # There may be a draft now
                time.sleep(RETRY_AFTER)
        else:
            failed.append(plugin[0])
    if failed:
        sys.exit('No release for: ' + ', '.join(failed))


if __name__ == '__main__':
    main(sys.argv[1])
