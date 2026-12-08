"""Gera os gráficos SVG da discussão a partir de evidencias/<perfil>/.

Uso (na raiz do projeto): python docs/graficos/gerar_graficos.py
Sem dependências externas. Lê pit/mutations.xml, jacoco/jacoco.xml e
tsdetect/summary.json de cada perfil e grava os SVG nesta pasta.
"""
import json
from xml.sax.saxutils import escape
import re
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
SAIDA = Path(__file__).resolve().parent
FUNC = [('aluguel', 'Aluguel'), ('poquer', 'Pôquer'), ('academico', 'Acadêmico')]
COND = [('completa', 'Completa'), ('sem-codigo', 'Sem código'),
        ('sem-especificacao', 'Sem especificação'), ('sem-analise', 'Sem análise')]
# Paleta categórica validada (slots 1-4 para condições; 5-8 para tipos de smell).
COR_COND = [('#2a78d6', '#3987e5'), ('#eb6834', '#d95926'), ('#1baf7a', '#199e70'), ('#eda100', '#c98500')]
SMELLS = ['Lazy Test', 'Magic Number Test', 'Assertion Roulette', 'Eager Test']
COR_SMELL = [('#e87ba4', '#d55181'), ('#008300', '#0ca30c'), ('#6250d6', '#9085e9'), ('#e34948', '#e66767')]
FONTE = "font-family:system-ui,-apple-system,'Segoe UI',Roboto,sans-serif"


def metricas(perfil):
    base = RAIZ / 'evidencias' / perfil
    pit = (base / 'pit' / 'mutations.xml').read_text(encoding='utf-8')
    estados = re.findall(r"status='([A-Z_]+)'", pit)
    jac = (base / 'jacoco' / 'jacoco.xml').read_text(encoding='utf-8')
    classe = re.findall(r'<class name="[^"]*" sourcefilename[^>]*>(.*?)</class>', jac, re.S)[0]
    fim = classe[classe.rfind('</method>'):]
    ramo = re.search(r'<counter type="BRANCH" missed="(\d+)" covered="(\d+)"', fim)
    smells = json.loads((base / 'tsdetect' / 'summary.json').read_text(encoding='utf-8'))['ocorrencias']
    linhas_sobrev = [int(re.search(r'<lineNumber>(\d+)', bloco).group(1))
                     for bloco in re.findall(r"<mutation [^>]*status='SURVIVED'.*?</mutation>", pit, re.S)]
    surefire = next((base / 'surefire').glob('TEST-*.xml')).read_text(encoding='utf-8')
    return {
        'mortos': estados.count('KILLED'), 'mutantes': len(estados),
        'sobreviventes': estados.count('SURVIVED'), 'ramos_perdidos': int(ramo.group(1)),
        'ramos_total': int(ramo.group(1)) + int(ramo.group(2)),
        'smells': {s: smells.get(s, 0) for s in SMELLS},
        'linhas_sobrev': linhas_sobrev,
        'testes': int(re.search(r'<testsuite [^>]*?tests="(\d+)"', surefire).group(1)),
    }


def estilo(cores, nome):
    regras_claro = ''.join(f'.{nome}{i}{{fill:{c[0]}}}' for i, c in enumerate(cores))
    regras_escuro = ''.join(f'.{nome}{i}{{fill:{c[1]}}}' for i, c in enumerate(cores))
    return (f'<style>svg{{{FONTE}}}.fundo{{fill:#fcfcfb}}.t1{{fill:#0b0b0b}}.t2{{fill:#52514e}}'
            f'.grade{{stroke:#e4e3df;stroke-width:1}}.eixo{{stroke:#9a9993;stroke-width:1}}{regras_claro}'
            f'@media (prefers-color-scheme:dark){{.fundo{{fill:#1a1a19}}.t1{{fill:#f0efec}}.t2{{fill:#c3c2b7}}'
            f'.grade{{stroke:#383835}}.eixo{{stroke:#6b6a64}}{regras_escuro}}}</style>')


def barra_vertical(x, y_base, largura, altura, classe):
    """Barra com cantos de 4px só na ponta de dados, ancorada na linha de base."""
    if altura <= 0:
        return ''
    r = min(4, altura, largura / 2)
    topo = y_base - altura
    return (f'<path class="{classe}" d="M{x:.1f},{y_base:.1f}V{topo + r:.1f}Q{x:.1f},{topo:.1f} {x + r:.1f},{topo:.1f}'
            f'H{x + largura - r:.1f}Q{x + largura:.1f},{topo:.1f} {x + largura:.1f},{topo + r:.1f}V{y_base:.1f}Z"/>')


def legenda(itens, classe, x, y):
    partes, cx = [], x
    for i, rotulo in enumerate(itens):
        partes.append(f'<rect class="{classe}{i}" x="{cx}" y="{y - 10}" width="12" height="12" rx="2"/>'
                      f'<text class="t2" x="{cx + 18}" y="{y}" font-size="13">{rotulo}</text>')
        cx += 30 + len(rotulo) * 7.2
    return ''.join(partes)


def barras_agrupadas(arquivo, titulo, subtitulo, valores, maximo, passo, rotulo_eixo, formata):
    """valores[f][c] -> número. Grupos por funcionalidade, uma barra por condição."""
    L, A = 760, 400
    esq, dir_, topo, base = 64, 24, 116, A - 48
    larg_grupo = (L - esq - dir_) / len(FUNC)
    larg_barra, folga = 34, 2
    svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {A}" role="img" aria-labelledby="t d">',
           estilo(COR_COND, 'c'), f'<rect class="fundo" width="{L}" height="{A}"/>',
           f'<title id="t">{titulo}</title><desc id="d">{subtitulo}</desc>',
           f'<text class="t1" x="{esq}" y="30" font-size="17" font-weight="600">{titulo}</text>',
           f'<text class="t2" x="{esq}" y="52" font-size="13">{subtitulo}</text>',
           legenda([n for _, n in COND], 'c', esq, 80)]
    altura_util = base - topo
    v = 0
    while v <= maximo + 1e-9:
        y = base - v / maximo * altura_util
        svg.append(f'<line class="grade" x1="{esq}" x2="{L - dir_}" y1="{y:.1f}" y2="{y:.1f}"/>'
                   f'<text class="t2" x="{esq - 8}" y="{y + 4:.1f}" font-size="12" text-anchor="end">{formata(v, eixo=True)}</text>')
        v += passo
    svg.append(f'<text class="t2" x="16" y="{(topo + base) / 2:.0f}" font-size="12" text-anchor="middle" '
               f'transform="rotate(-90 16 {(topo + base) / 2:.0f})">{rotulo_eixo}</text>')
    for gi, (f, nome_f) in enumerate(FUNC):
        total = len(COND) * larg_barra + (len(COND) - 1) * folga
        x0 = esq + gi * larg_grupo + (larg_grupo - total) / 2
        for ci, (c, _) in enumerate(COND):
            val = valores[f][c]
            h = val / maximo * altura_util
            x = x0 + ci * (larg_barra + folga)
            svg.append(barra_vertical(x, base, larg_barra, h, f'c{ci}'))
            svg.append(f'<text class="t1" x="{x + larg_barra / 2:.1f}" y="{base - h - 6:.1f}" font-size="11" '
                       f'text-anchor="middle">{formata(val)}</text>')
        svg.append(f'<text class="t1" x="{x0 + total / 2:.1f}" y="{base + 22}" font-size="13" text-anchor="middle">{nome_f}</text>')
    svg.append(f'<line class="eixo" x1="{esq}" x2="{L - dir_}" y1="{base}" y2="{base}"/></svg>')
    (SAIDA / arquivo).write_text('\n'.join(svg) + '\n', encoding='utf-8')


def lacunas(arquivo, m):
    """Dois painéis lado a lado (mesma escala): mutantes sobreviventes e ramos não cobertos."""
    L, A = 760, 400
    topo, base = 110, A - 48
    paineis = [('sobreviventes', 'Mutantes sobreviventes'), ('ramos_perdidos', 'Ramos não cobertos')]
    maximo = 10
    titulo = 'Onde cada suíte deixou lacunas'
    sub = 'Contagens absolutas por condição; menos é melhor. Mesma escala nos dois painéis.'
    svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {A}" role="img" aria-labelledby="t d">',
           estilo(COR_COND, 'c'), f'<rect class="fundo" width="{L}" height="{A}"/>',
           f'<title id="t">{titulo}</title><desc id="d">{sub}</desc>',
           f'<text class="t1" x="48" y="30" font-size="17" font-weight="600">{titulo}</text>',
           f'<text class="t2" x="48" y="52" font-size="13">{sub}</text>',
           legenda([n for _, n in COND], 'c', 48, 80)]
    larg_painel = (L - 48 - 24) / 2
    larg_barra, folga = 20, 2
    for pi, (chave, nome) in enumerate(paineis):
        esq = 48 + pi * larg_painel + (24 if pi else 0)
        larg = larg_painel - 24
        svg.append(f'<text class="t1" x="{esq}" y="{topo - 8}" font-size="13" font-weight="600">{nome}</text>')
        for v in range(0, maximo + 1, 2):
            y = base - v / maximo * (base - topo)
            svg.append(f'<line class="grade" x1="{esq}" x2="{esq + larg}" y1="{y:.1f}" y2="{y:.1f}"/>'
                       f'<text class="t2" x="{esq - 6}" y="{y + 4:.1f}" font-size="11" text-anchor="end">{v}</text>')
        lg = larg / len(FUNC)
        for gi, (f, nome_f) in enumerate(FUNC):
            total = len(COND) * larg_barra + (len(COND) - 1) * folga
            x0 = esq + gi * lg + (lg - total) / 2
            for ci, (c, _) in enumerate(COND):
                val = m[f'{f}-{c}'][chave]
                h = val / maximo * (base - topo)
                x = x0 + ci * (larg_barra + folga)
                svg.append(barra_vertical(x, base, larg_barra, h, f'c{ci}'))
                svg.append(f'<text class="t1" x="{x + larg_barra / 2:.1f}" y="{base - h - 5:.1f}" font-size="10" '
                           f'text-anchor="middle">{val}</text>')
            svg.append(f'<text class="t1" x="{x0 + total / 2:.1f}" y="{base + 20}" font-size="12" text-anchor="middle">{nome_f}</text>')
        svg.append(f'<line class="eixo" x1="{esq}" x2="{esq + larg}" y1="{base}" y2="{base}"/>')
    svg.append('</svg>')
    (SAIDA / arquivo).write_text('\n'.join(svg) + '\n', encoding='utf-8')


def smells_empilhados(arquivo, m):
    """Barras horizontais empilhadas: uma por suíte, segmentos por tipo de smell."""
    L = 760
    esq, dir_, topo = 206, 48, 104
    altura_barra, passo_linha, sep_grupo = 16, 22, 14
    linhas = [(f, nf, c, nc) for f, nf in FUNC for c, nc in COND]
    A = topo + len(linhas) * passo_linha + (len(FUNC) - 1) * sep_grupo + 56
    maximo = 60
    escala = (L - esq - dir_) / maximo
    titulo = 'Test smells por suíte (tsDetect)'
    sub = 'Ocorrências por tipo; total à direita. Lazy Test reflete a API de método único.'
    svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {A}" role="img" aria-labelledby="t d">',
           estilo(COR_SMELL, 's'), f'<rect class="fundo" width="{L}" height="{A}"/>',
           f'<title id="t">{titulo}</title><desc id="d">{sub}</desc>',
           f'<text class="t1" x="24" y="30" font-size="17" font-weight="600">{titulo}</text>',
           f'<text class="t2" x="24" y="52" font-size="13">{sub}</text>',
           legenda(SMELLS, 's', 24, 80)]
    fundo_y = A - 40
    for v in range(0, maximo + 1, 10):
        x = esq + v * escala
        svg.append(f'<line class="grade" x1="{x:.1f}" x2="{x:.1f}" y1="{topo - 6}" y2="{fundo_y}"/>'
                   f'<text class="t2" x="{x:.1f}" y="{fundo_y + 16}" font-size="11" text-anchor="middle">{v}</text>')
    y = topo
    for i, (f, nf, c, nc) in enumerate(linhas):
        if i and i % len(COND) == 0:
            y += sep_grupo
        rot = f'{nf} · {nc}'
        svg.append(f'<text class="t1" x="{esq - 8}" y="{y + altura_barra - 4}" font-size="12" text-anchor="end">{rot}</text>')
        x = esq
        sm = m[f'{f}-{c}']['smells']
        segs = [(si, sm[s]) for si, s in enumerate(SMELLS) if sm[s]]
        for k, (si, val) in enumerate(segs):
            w = val * escala
            ultimo = k == len(segs) - 1
            largura = w - (0 if ultimo else 2)  # 2px de folga entre segmentos
            if ultimo:
                r = min(4, largura / 2)
                svg.append(f'<path class="s{si}" d="M{x:.1f},{y}H{x + largura - r:.1f}Q{x + largura:.1f},{y} {x + largura:.1f},{y + r}'
                           f'V{y + altura_barra - r}Q{x + largura:.1f},{y + altura_barra} {x + largura - r:.1f},{y + altura_barra}H{x:.1f}Z"/>')
            else:
                svg.append(f'<rect class="s{si}" x="{x:.1f}" y="{y}" width="{max(largura, 0):.1f}" height="{altura_barra}"/>')
            x += w
        total = sum(sm.values())
        svg.append(f'<text class="t1" x="{x + 6:.1f}" y="{y + altura_barra - 4}" font-size="11">{total}</text>')
        y += passo_linha
    svg.append(f'<line class="eixo" x1="{esq}" x2="{esq}" y1="{topo - 6}" y2="{fundo_y}"/></svg>')
    (SAIDA / arquivo).write_text('\n'.join(svg) + '\n', encoding='utf-8')


def num(v, casas=1):
    return f'{v:.{casas}f}'.replace('.', ',')


# Linhas com mutantes sobreviventes e o limite que cada uma testa (conferidos no código e nas análises).
LIMITES = [
    ('aluguel', 64, '6 e 7 diárias (desconto 5% → 10%)'),
    ('aluguel', 68, '14 e 15 diárias (desconto 10% → 15%)'),
    ('aluguel', 103, 'excedente 0 km (mutante equivalente)'),
    ('aluguel', 110, 'excedente 100 e 101 km'),
    ('aluguel', 114, 'excedente 300 e 301 km'),
    ('poquer', 15, 'naipes ≠ 5 com valores = 5 (curto-circuito)'),
    ('academico', 24, 'frequência 0 e 100'),
    ('academico', 34, 'média 3'),
    ('academico', 35, 'frequência 75 com média < 3'),
    ('academico', 37, 'frequência 75'),
    ('academico', 40, 'média 7'),
    ('academico', 44, 'média 5 e menor nota 3'),
    ('academico', 52, 'nota 0 e 10'),
]


def mapa_sobreviventes(arquivo, m):
    """Matriz limite × condição: quantos mutantes sobreviveram em cada linha."""
    L = 760
    esq_txt, col0, larg_col, topo = 24, 356, 100, 128
    passo, sep = 26, 16
    nomes_f = dict(FUNC)
    A = topo + len(LIMITES) * passo + 2 * sep + 60
    titulo = 'Que limites nenhuma suíte testou'
    sub = 'Mutantes sobreviventes por linha do código. Todos esses limites estavam na análise do grupo.'
    svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {A}" role="img" aria-labelledby="t d">',
           estilo(COR_COND, 'c'), f'<rect class="fundo" width="{L}" height="{A}"/>',
           f'<title id="t">{titulo}</title><desc id="d">{sub}</desc>',
           f'<text class="t1" x="{esq_txt}" y="30" font-size="17" font-weight="600">{titulo}</text>',
           f'<text class="t2" x="{esq_txt}" y="52" font-size="13">{sub}</text>',
           f'<rect class="t1" x="{esq_txt}" y="68" width="22" height="16" rx="4"/>'
           f'<text class="fundo" x="{esq_txt + 11}" y="80" font-size="11" text-anchor="middle" font-weight="600">n</text>'
           f'<text class="t2" x="{esq_txt + 30}" y="80" font-size="13">n mutantes sobreviveram</text>'
           f'<text class="t2" x="{esq_txt + 220}" y="80" font-size="13">·  todos mortos</text>']
    for ci, (_, nome) in enumerate(COND):
        x = col0 + ci * larg_col + larg_col / 2
        svg.append(f'<rect class="c{ci}" x="{x - 20}" y="{topo - 30}" width="40" height="4" rx="2"/>'
                   f'<text class="t1" x="{x}" y="{topo - 12}" font-size="12" text-anchor="middle">{nome}</text>')
    y = topo
    func_ant = None
    for f, linha, desc in LIMITES:
        if f != func_ant:
            if func_ant:
                y += sep
            svg.append(f'<text class="t1" x="{esq_txt}" y="{y + 12}" font-size="12" font-weight="600">{nomes_f[f]}</text>')
            func_ant = f
        svg.append(f'<text class="t2" x="{esq_txt + 86}" y="{y + 12}" font-size="12">L{linha}</text>'
                   f'<text class="t1" x="{esq_txt + 122}" y="{y + 12}" font-size="12">{escape(desc)}</text>')
        for ci, (c, _) in enumerate(COND):
            n = m[f'{f}-{c}']['linhas_sobrev'].count(linha)
            x = col0 + ci * larg_col + larg_col / 2
            if n:
                svg.append(f'<rect class="t1" x="{x - 14}" y="{y - 2}" width="28" height="18" rx="4"/>'
                           f'<text class="fundo" x="{x}" y="{y + 11}" font-size="11" text-anchor="middle" font-weight="600">{n}</text>')
            else:
                svg.append(f'<text class="t2" x="{x}" y="{y + 12}" font-size="14" text-anchor="middle">·</text>')
        y += passo
    svg.append(f'<line class="grade" x1="{esq_txt}" x2="{L - 24}" y1="{y + 6}" y2="{y + 6}"/>')
    tot_y = y + 28
    svg.append(f'<text class="t1" x="{esq_txt}" y="{tot_y}" font-size="12" font-weight="600">Total de sobreviventes</text>')
    for ci, (c, _) in enumerate(COND):
        x = col0 + ci * larg_col + larg_col / 2
        total = sum(m[f'{f}-{c}']['sobreviventes'] for f, _ in FUNC)
        svg.append(f'<text class="t1" x="{x}" y="{tot_y}" font-size="13" text-anchor="middle" font-weight="600">{total}</text>')
    svg.append('</svg>')
    (SAIDA / arquivo).write_text('\n'.join(svg) + '\n', encoding='utf-8')


def testes_vs_mutacao(arquivo, m):
    """Dispersão: número de testes executados × score de mutação, uma marca por suíte."""
    L, A = 760, 420
    esq, dir_, topo, base = 64, 32, 124, A - 52
    xmin, xmax, ymin, ymax = 10, 35, 60, 100
    titulo = 'Mais testes não significa suíte melhor'
    sub = 'Cada ponto é uma suíte: testes executados no Surefire × score de mutação.'
    abrev = {'aluguel': 'Alu', 'poquer': 'Pôq', 'academico': 'Aca'}
    px = lambda v: esq + (v - xmin) / (xmax - xmin) * (L - esq - dir_)
    py = lambda v: base - (v - ymin) / (ymax - ymin) * (base - topo)
    svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {A}" role="img" aria-labelledby="t d">',
           estilo(COR_COND, 'c'), '<style>.anel{stroke:#fcfcfb;stroke-width:2}'
           '@media (prefers-color-scheme:dark){.anel{stroke:#1a1a19}}</style>',
           f'<rect class="fundo" width="{L}" height="{A}"/>',
           f'<title id="t">{titulo}</title><desc id="d">{sub}</desc>',
           f'<text class="t1" x="{esq}" y="30" font-size="17" font-weight="600">{titulo}</text>',
           f'<text class="t2" x="{esq}" y="52" font-size="13">{sub}</text>',
           legenda([n for _, n in COND], 'c', esq, 80)]
    for v in range(ymin, ymax + 1, 10):
        svg.append(f'<line class="grade" x1="{esq}" x2="{L - dir_}" y1="{py(v):.1f}" y2="{py(v):.1f}"/>'
                   f'<text class="t2" x="{esq - 8}" y="{py(v) + 4:.1f}" font-size="11" text-anchor="end">{v}%</text>')
    for v in range(xmin, xmax + 1, 5):
        svg.append(f'<text class="t2" x="{px(v):.1f}" y="{base + 18}" font-size="11" text-anchor="middle">{v}</text>')
    svg.append(f'<line class="eixo" x1="{esq}" x2="{L - dir_}" y1="{base}" y2="{base}"/>'
               f'<text class="t2" x="{(esq + L - dir_) / 2}" y="{base + 40}" font-size="12" text-anchor="middle">testes executados no Surefire</text>'
               f'<text class="t2" x="16" y="{(topo + base) / 2:.0f}" font-size="12" text-anchor="middle" '
               f'transform="rotate(-90 16 {(topo + base) / 2:.0f})">score de mutação</text>')
    # Deslocamentos dos rótulos para evitar sobreposição (pôquer fica empilhado em 100%).
    desloc = {'poquer-completa': (0, -12), 'poquer-sem-codigo': (0, -12), 'poquer-sem-especificacao': (0, -12),
              'poquer-sem-analise': (-10, 4), 'aluguel-completa': (0, -12), 'aluguel-sem-codigo': (0, -12),
              'aluguel-sem-especificacao': (0, 20), 'aluguel-sem-analise': (0, -12),
              'academico-completa': (10, 4), 'academico-sem-codigo': (-10, 4),
              'academico-sem-especificacao': (-10, 4), 'academico-sem-analise': None}
    for f, _ in FUNC:
        for ci, (c, nome_c) in enumerate(COND):
            d = m[f'{f}-{c}']
            score = 100 * d['mortos'] / d['mutantes']
            x, y = px(d['testes']), py(score)
            svg.append(f'<circle class="c{ci} anel" cx="{x:.1f}" cy="{y:.1f}" r="6">'
                       f'<title>{dict(FUNC)[f]} · {nome_c}: {d["testes"]} testes, {num(score)}%</title></circle>')
            if desloc[f'{f}-{c}'] is None:  # rotulado pela anotação abaixo
                continue
            dx, dy = desloc[f'{f}-{c}']
            ancora = 'middle' if dx == 0 else ('start' if dx > 0 else 'end')
            svg.append(f'<text class="t2" x="{x + dx:.1f}" y="{y + dy:.1f}" font-size="11" text-anchor="{ancora}">{abrev[f]}</text>')
    d = m['academico-sem-analise']
    x, y = px(d['testes']), py(100 * d['mortos'] / d['mutantes'])
    svg.append(f'<text class="t1" x="{x + 12:.1f}" y="{y - 4:.1f}" font-size="12">Acadêmico · Sem análise: 24 testes,</text>'
               f'<text class="t1" x="{x + 12:.1f}" y="{y + 12:.1f}" font-size="12">o pior score de mutação (63%)</text>')
    svg.append('</svg>')
    (SAIDA / arquivo).write_text('\n'.join(svg) + '\n', encoding='utf-8')


def main():
    m = {f'{f}-{c}': metricas(f'{f}-{c}') for f, _ in FUNC for c, _ in COND}
    mapa_sobreviventes('sobreviventes-por-limite.svg', m)
    testes_vs_mutacao('testes-vs-mutacao.svg', m)
    pct = {f: {c: 100 * m[f'{f}-{c}']['mortos'] / m[f'{f}-{c}']['mutantes'] for c, _ in COND} for f, _ in FUNC}
    barras_agrupadas(
        'mutacao-por-condicao.svg', 'Score de mutação por condição',
        'Mutantes mortos (KILLED) sobre o total gerado pelo PIT, em %.',
        pct, 100, 20, 'mutantes mortos (%)',
        lambda v, eixo=False: f'{v:.0f}%' if eixo else f'{v:.1f}'.replace('.', ',').replace(',0', '') + '%')
    lacunas('lacunas-por-condicao.svg', m)
    smells_empilhados('smells-por-suite.svg', m)
    print('gerados:', ', '.join(sorted(p.name for p in SAIDA.glob('*.svg'))))


if __name__ == '__main__':
    main()
