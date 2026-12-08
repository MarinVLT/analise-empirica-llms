# Contexto para continuar o trabalho (handoff entre sessões)

> Arquivo de apoio para a próxima sessão com o assistente de IA. **Não faz parte da entrega:
> apague-o no commit final.** Escrito em 08/12/2026 pela sessão anterior (Claude Opus 5.5,
> Claude Code), a pedido da Marina.

## Instrução para o assistente da próxima sessão

Leia este arquivo inteiro antes de agir. Responda sempre em **português (pt-BR)**. Não faça
commit nem push sem pedido explícito. Ao terminar cada etapa, **registre o uso de IA** no
`relatorio-llm.md` (tabela "Registro cronológico", seção "Uso de IA no desenvolvimento da
atividade") — essa é a condição do docente para liberar IA na atividade.

## O trabalho

- Atividade de testes com LLM (estudo de ablação). Dupla: **Marina Torres** e **Arthur Madureira**
  (`artifactId` `MarinaTorres-ArthurMadureira`). Repositório: `github.com/MarinVLT/analise-empirica-llms`
  (cópia do repositório da disciplina no GitLab).
- 3 funcionalidades (aluguel, pôquer, acadêmico) × 4 condições de prompt (Completa, Sem código,
  Sem especificação, Sem análise) = **12 suítes JUnit 5**, geradas pelo GPT-OSS 120B via Groq e
  medidas com JaCoCo (linhas/ramos), PIT (mutação) e tsDetect (test smells).
- Entrega: o projeto Maven com o `relatorio-llm.md` preenchido e as evidências. **Prazo: 08/12/2026**
  (confirmar o horário com a dupla). Não há apresentação.
- Ambiente registrado no relatório: Windows 11 10.0.26200, JDK 21.0.10, Maven 3.9.16 (wrapper),
  Python 3.14.4. Se o novo ambiente for diferente, **não refaça medições** — elas já estão prontas
  e versionadas; só edite texto.

## Decisões do docente (já registradas no relatório)

1. 24/11/2026: IA liberada em todas as etapas, **desde que todo uso seja registrado no relatório**.
2. Aumento de `max_completion_tokens` de 4.096 para 8.192, autorizado com registro (desvio documentado).
3. Erros nas suítes geradas: **registrar no relatório e depois corrigir** para os testes rodarem.
4. Testes aninhados (`@Nested`): podem ser colocados "para fora" (na classe principal), **registrando**.

## O que está pronto

| Etapa | Situação | Onde |
|---|---|---|
| Análises caixa-preta e caixa-branca | Congeladas (commit `468ef0f`) | `analises/`, rascunhos do grupo em `analises/rascunhos/` |
| Geração das 12 suítes | Concluída, todas `stop` | `evidencias/<perfil>/tentativas/` |
| Transcrição das suítes | Feita pelo grupo, conferida linha a linha com a resposta bruta | `src/test/java/br/com/*/Suite*.java` |
| Erros das suítes | Registrados e corrigidos (8 oráculos, erros de compilação, `List.of` com `null`) | Relatório, seção "Erros nas suítes geradas e ajustes"; `evidencias/<perfil>/registro.md`; comentários `// AJUSTE` nas suítes |
| `@Nested` | 11 suítes achatadas, métricas idênticas antes/depois | Mesmos lugares |
| Medição (12 perfis) | BUILD SUCCESS em todos | `evidencias/<perfil>/` (`execucao.log`, `surefire/`, `jacoco/`, `pit/`, `tsdetect/`) |
| Tabelas do relatório | Execuções, métricas, test smells e comparação preenchidas | `relatorio-llm.md` |
| Discussão | **Rascunho** do assistente, ainda não revisado pela dupla | `relatorio-llm.md`, seção "Discussão" |
| Gráficos | 3 SVG inseridos na Discussão | `docs/graficos/` (regerar com `python docs/graficos/gerar_graficos.py`) |

Números principais (mutantes mortos/total): aluguel 36/40, 36/40, 35/40, 36/40; pôquer 36/36,
36/36, 36/36, 35/36; acadêmico 25/27, 22/27, 23/27, 17/27 (ordem: Completa, Sem código,
Sem especificação, Sem análise). Achado central: os mutantes sobreviventes são de limite
(14 diárias, excedente de 100/300 km, nota 0/10) e esses limites **estavam na análise do grupo**,
mas a LLM não os usou nem na Completa.

## O que falta (em ordem)

1. **Revisar a Discussão** com a dupla (é o item de maior peso na nota). Pontos para confirmar:
   - mutante da linha 103 do aluguel (`quilometrosExcedentes <= 0`) tratado como **equivalente**;
   - decisões de correção que a dupla deve validar: `RECN` → `APRN` em `academico-sem-codigo`;
     linha `"5.5,80,REC"` corrigida para `APRN` (e não excluída) em `academico-sem-analise`;
     asserção com `BigDecimal.roundingMode()` removida em `aluguel-completa`.
2. **EvoSuite** (seção "Referência externa com EvoSuite", 3 linhas ainda com `[valor]`): se o
   docente enviou os resultados, preencher linhas, ramos, KILLED/total e comparar com a LLM; se
   não enviou, escrever `ND` com o motivo ("resultados do EvoSuite não distribuídos pelo docente
   até a entrega").
3. Ler o relatório inteiro uma vez: procurar `[valor]`, `[análise]`, `[referência]`, `PENDENTE`.
4. Registrar no "Registro cronológico" o que for feito na nova sessão (data, o que o grupo fez,
   o que a IA fez, evidência) e, se a ferramenta de IA for outra, dizer qual na tabela "Ferramenta".
5. **Apagar este arquivo** e fazer o commit final.

## Armadilhas já encontradas

- O VS Code (compilador Eclipse) grava classes em `target/` mesmo com erro, e o Maven acha que
  está atualizado. Antes de qualquer execução Maven: apagar `target/classes`, `target/test-classes`
  e `target/maven-status`.
- Antes de medir um perfil de novo, apagar também `target/surefire-reports/<perfil>` (XML antigos
  quebram a conferência do tsDetect).
- No Windows não há `python3`; a medição foi feita com
  `./mvnw -P<perfil>,medir,tsdetect -Dpython.executable=python verify`.
- Ao editar tabelas do relatório por script, limitar a substituição à seção certa: vários
  perfis aparecem em mais de uma tabela (isso já causou um erro, corrigido).
- As evidências da API e das medições (`evidencias/`, exceto os `registro.md`), as análises
  congeladas, `plano-llm/` e o script de geração **não devem ser alterados**. Pode-se editar o
  relatório, os `registro.md`, as suítes (sempre com registro) e `docs/graficos/`.
