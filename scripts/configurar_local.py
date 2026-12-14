"""Recupera configuracao local sem imprimir credenciais ou alterar containers."""
import json
import os
import re
import subprocess
from pathlib import Path

TARGETS = (
    ('compose.yaml', 'POSTGRES_PASSWORD', 'NEXUS_DB_PASSWORD', 'nexuscommerce-postgres-1'),
    ('compose.mongodb.yaml', 'MONGO_INITDB_ROOT_PASSWORD', 'NEXUS_MONGO_PASSWORD', 'nexuscommerce-mongodb-mongodb-1'),
)


def inspect_env(name):
    try:
        raw = subprocess.check_output(['docker', 'inspect', name], stderr=subprocess.DEVNULL)
        return dict(e.split('=', 1) for e in json.loads(raw)[0]['Config']['Env'] if '=' in e)
    except (OSError, ValueError, KeyError, IndexError, subprocess.CalledProcessError):
        raise RuntimeError('Nao foi possivel consultar ' + name) from None


def prepare(root, lookup):
    env = {}
    changes = {}
    for filename, key, var, container in TARGETS:
        path = root / filename
        original = path.read_bytes()
        text = original.decode('utf-8')
        pattern = re.compile(r'(?m)^([ \t]*(?:-[ \t]*)?' + re.escape(key) + r'[ \t]*[:=][ \t]*[\'\"]?)\$\{' + re.escape(var) + r'([^}\r\n]*)\}')
        matches = list(pattern.finditer(text))
        if len(matches) != 1:
            raise RuntimeError('Formato inesperado em ' + filename + '; nenhuma alteracao aplicada.')
        operator = matches[0].group(2)
        if operator.startswith((':?', '?')):
            print(filename + ': variavel obrigatoria ja configurada.')
        elif operator == '' or operator.startswith((':-', '-', ':+', '+')):
            new = pattern.sub(lambda m: m.group(1) + '${' + var + ':?Configure ' + var + '}', text)
            changes[path] = new.encode('utf-8')
            print(filename + ': configuracao obrigatoria preparada.')
        else:
            raise RuntimeError('Operador nao reconhecido em ' + filename)
        values = lookup(container)
        value = values.get(key, '')
        if not value or any(c in value for c in "\r\n\x00'\\"):
            raise RuntimeError('Credencial ausente ou formato nao suportado em ' + container)
        env[var] = value
        # Preserva os usuarios existentes se o arquivo ja os parametriza.
        userkey = 'POSTGRES_USER' if key == 'POSTGRES_PASSWORD' else 'MONGO_INITDB_ROOT_USERNAME'
        userpattern = re.compile(r'(?m)^[ \t]*(?:-[ \t]*)?' + userkey + r'[ \t]*[:=][ \t]*[\'\"]?\$\{(NEXUS_[A-Z0-9_]+)(?:[^}\r\n]*)\}')
        for match in userpattern.finditer(text):
            user = values.get(userkey, '')
            if not user or any(c in user for c in "\r\n\x00'\\"):
                raise RuntimeError('Usuario ausente ou formato nao suportado em ' + container)
            env[match.group(1)] = user
    payload = ''.join(k + "='" + v + "'\n" for k, v in env.items()).encode('utf-8')
    return changes, payload


def main():
    root = Path.cwd()
    if not (root / '.git').is_dir() or not (root / 'pom.xml').is_file():
        raise RuntimeError('Execute na raiz do Nexus Commerce.')
    if (root / '.env').exists():
        raise RuntimeError('.env existente preservado. Nenhuma alteracao aplicada.')
    if subprocess.run(['git', 'check-ignore', '-q', '.env']).returncode != 0:
        raise RuntimeError('.env nao esta protegido pelo Git.')
    changes, payload = prepare(root, inspect_env)
    originals = {p: p.read_bytes() for p in changes}
    envpath = root / '.env'
    created = False
    try:
        with envpath.open('xb') as f:
            created = True
            f.write(payload)
        if os.name != 'nt':
            envpath.chmod(0o600)
        for path, content in changes.items():
            path.write_bytes(content)
        for file, *_ in TARGETS:
            result = subprocess.run(['docker', 'compose', '-f', file, 'config', '--quiet'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            if result.returncode:
                raise RuntimeError('Validacao Compose falhou em ' + file)
    except Exception:
        for path, original in originals.items():
            path.write_bytes(original)
        if created:
            envpath.unlink(missing_ok=True)
        raise
    print('.env criado com credenciais existentes; valores nao exibidos.')
    print('Configuracoes Compose validadas. Nenhum container ou banco alterado.')


if __name__ == '__main__':
    try:
        main()
    except RuntimeError as error:
        raise SystemExit(str(error)) from None
