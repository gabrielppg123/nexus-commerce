"""Auditoria local somente leitura; nao imprime valores de credenciais."""
import base64
import json
import re
import subprocess
from pathlib import Path
from urllib.parse import unquote, urlsplit

CONTAINERS = [
    'nexuscommerce-mongodb-mongodb-1',
    'nexuscommerce-observabilidade-jaeger-1',
    'nexuscommerce-observabilidade-grafana-1',
    'nexuscommerce-observabilidade-prometheus-1',
    'nexuscommerce-postgres-1',
    'nexus-architecture-structurizr-1',
    'nexus-local-postgres-1',
]
SECRET = re.compile(r'password|passwd|passphrase|secret|token|api[_-]?key|private[_-]?key|(?:^|_)pwd(?:_|$)', re.I)
CONFIG = re.compile(rb'password|passwd|passphrase|secret|token|api[_-]?key|private[_-]?key|mongodb(?:\+srv)?://', re.I)


def run(*args):
    return subprocess.check_output(args, stderr=subprocess.DEVNULL)


def credential_values(entries):
    for entry in entries:
        name, sep, value = entry.partition('=')
        if not sep or not value:
            continue
        if SECRET.search(name):
            yield name, value
        elif '://' in value:
            try:
                password = urlsplit(value).password
            except ValueError:
                continue
            if password:
                yield name + ' (URI)', unquote(password)


def variants(value):
    raw = value.encode('utf-8')
    return {raw, base64.b64encode(raw), base64.urlsafe_b64encode(raw)}


def main():
    if not Path('.git').is_dir():
        raise SystemExit('Execute na raiz do Nexus Commerce.')
    creds = []
    failures = 0
    for name in CONTAINERS:
        try:
            obj = json.loads(run('docker', 'inspect', name))[0]
            creds.extend((name, key, value) for key, value in credential_values(obj['Config'].get('Env') or []))
        except (subprocess.CalledProcessError, OSError, ValueError, KeyError, IndexError):
            print(f'NAO CONSULTADO: {name}')
            failures += 1
    refs = run('git', 'rev-list', '--all').decode().splitlines()
    seen = set()
    matches = 0
    for ref in refs:
        for item in run('git', 'ls-tree', '-r', '-z', ref).split(b'\0'):
            if not item:
                continue
            metadata, path = item.split(b'\t', 1)
            _, kind, sha = metadata.decode().split()
            if kind != 'blob' or (sha, path) in seen:
                continue
            seen.add((sha, path))
            filename = path.decode('utf-8', errors='replace')
            contents = run('git', 'cat-file', 'blob', sha)
            for container, key, value in creds:
                if any(v in contents for v in variants(value)):
                    print(f'REVISAR: {filename} | {container} | {key}')
                    matches += 1
            if filename.endswith(('.yaml', '.yml', '.properties', '.xml', '.json', '.dsl', '.md', '.java', '.sh')) and b'\0' not in contents:
                lines = [str(i) for i, line in enumerate(contents.splitlines(), 1) if CONFIG.search(line)]
                if lines:
                    print(f'CONFIG: {filename} | linhas {", ".join(lines)}')
    print(f'Commits verificados: {len(refs)}')
    print(f'Arquivos/versoes verificados: {len(seen)}')
    print(f'Campos de credenciais Docker verificados: {len(creds)}')
    print(f'Correspondencias para revisar: {matches}')
    print(f'Containers nao consultados: {failures}')
    print('Nenhum arquivo, container ou credencial alterado.')
    return 1 if matches or failures or not creds or not refs else 0


if __name__ == '__main__':
    raise SystemExit(main())
