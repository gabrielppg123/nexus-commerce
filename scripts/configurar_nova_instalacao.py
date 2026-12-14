"""Inicializa credenciais de uma instalacao nova sem alterar bancos existentes."""
import argparse
import os
import re
import secrets
import subprocess
from pathlib import Path

FILES = ('compose.yaml', 'compose.mongodb.yaml')
PASSWORDS = {'NEXUS_DB_PASSWORD', 'NEXUS_MONGO_PASSWORD'}
USER_KEYS = {'NEXUS_DB_USER', 'NEXUS_DB_USERNAME', 'NEXUS_MONGO_USER', 'NEXUS_MONGO_USERNAME'}


def variables(root):
    keys = set(PASSWORDS)
    for filename in FILES:
        raw = (root / filename).read_text(encoding='utf-8-sig')
        keys.update(re.findall(r'\$\{(NEXUS_[A-Z0-9_]+)(?::?\?[^}]*)?\}', raw))
    unsupported = keys - PASSWORDS - USER_KEYS
    if unsupported:
        raise RuntimeError('Variaveis adicionais precisam de revisao: ' + ', '.join(sorted(unsupported)))
    return sorted(keys)


def run(args, env=None):
    result = subprocess.run(args, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, env=env, check=False)
    if result.returncode != 0:
        raise RuntimeError('Falha ao executar ' + ' '.join(args[:3]) + '. Valores nao exibidos.')
    return result.stdout.decode('utf-8', errors='replace')


def validate(root, keys):
    env = {k: v for k, v in os.environ.items() if k not in keys}
    for filename in FILES:
        run(['docker', 'compose', '--env-file', str(root / '.env'), '-f', filename, 'config', '--quiet'], env)


def existing_resources():
    # Conservative: includes stopped containers and named volumes of known Nexus projects.
    for args in (['docker', 'ps', '-a', '--format', '{{.Names}}'], ['docker', 'volume', 'ls', '-q']):
        if any('nexus' in name.lower() for name in run(args).splitlines()):
            return True
    return False


def write_new(path, payload):
    with path.open('xb') as out:
        out.write(payload.encode('utf-8'))
    if os.name != 'nt' and path.name == '.env':
        path.chmod(0o600)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--modelo', action='store_true', help='Cria somente .env.example, sem credenciais reais')
    args = parser.parse_args()
    root = Path.cwd()
    if not (root / 'pom.xml').is_file() or not all((root / f).is_file() for f in FILES):
        raise RuntimeError('Execute na raiz do Nexus Commerce.')
    keys = variables(root)
    if args.modelo:
        path = root / '.env.example'
        if path.exists():
            print('.env.example existente preservado.')
        else:
            write_new(path, '# Gerar credenciais locais: py -3.15 scripts/configurar_nova_instalacao.py\n' + ''.join(k + '=\n' for k in keys))
            print('.env.example criado sem valores de credenciais.')
        return
    envpath = root / '.env'
    if envpath.exists():
        validate(root, keys)
        print('.env existente preservado. Configuracoes Compose validadas.')
        return
    if (root / '.git').exists() and subprocess.run(['git', 'check-ignore', '-q', '.env']).returncode != 0:
        raise RuntimeError('.env nao esta protegido pelo Git.')
    if existing_resources():
        raise RuntimeError('Recursos Nexus existentes. Use scripts/configurar_local.py para recuperar as credenciais.')
    values = {k: secrets.token_hex(24) if k in PASSWORDS else 'nexus' for k in keys}
    write_new(envpath, ''.join(k + '=' + v + '\n' for k, v in values.items()))
    try:
        validate(root, keys)
    except Exception:
        envpath.unlink(missing_ok=True)
        raise
    print('.env criado com credenciais aleatorias. Configuracoes Compose validadas.')


if __name__ == '__main__':
    try:
        main()
    except (RuntimeError, OSError, UnicodeError) as error:
        raise SystemExit(str(error)) from None
