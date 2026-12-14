"""Classifica configuracoes sensiveis sem exibir seus valores."""
import re
import subprocess
from pathlib import Path

FILES = {
    'compose.mongodb.yaml': [8],
    'compose.yaml': [7],
    'src/main/resources/application.yaml': [11, 21],
    'src/test/java/br/com/nexuscommerce/NexuscommerceApplicationTests.java': [18, 19],
}
KEY = re.compile(r'^[\s-]*([A-Za-z_][\w.-]*)\s*[:=]\s*(.*)$')
VAR = re.compile(r'\$\{([A-Za-z_][A-Za-z0-9_]*)([^}]*)\}')
SECRET = re.compile(r'password|passwd|passphrase|secret|token|api[_-]?key|private[_-]?key|mongodb(?:\+srv)?://', re.I)

def classify(line):
    match = KEY.match(line)
    name = match.group(1) if match else '(expressao)'
    value = match.group(2) if match else line
    variables = VAR.findall(value)
    if variables:
        return name, 'variavel de ambiente; ' + ', '.join(k + (' (com alternativa/operador)' if op else ' (sem alternativa)') for k, op in variables)
    if re.search(r'\b(?:System\.getenv|System\.getProperty|getPassword)\s*\(', value):
        return name, 'consulta dinamica; revisar origem'
    if not value.strip() or value.strip().startswith('#'):
        return name, 'sem valor na linha'
    return name, 'literal ou expressao a revisar (valor oculto)'

def main():
    if not Path('.git').is_dir():
        raise SystemExit('Execute na raiz do Nexus Commerce.')
    for filename, expected in FILES.items():
        raw = subprocess.check_output(['git', 'show', 'HEAD:' + filename])
        lines = raw.decode('utf-8-sig', errors='replace').splitlines()
        print(filename)
        for i, line in enumerate(lines, 1):
            if i in expected or SECRET.search(line):
                key, kind = classify(line)
                print(f'  Linha {i}: {key} | {kind}')
    print('Nenhum valor de credencial exibido. Nenhum arquivo alterado.')

if __name__ == '__main__':
    main()
