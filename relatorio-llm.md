# Relatório da atividade com LLMs

Substituam os campos entre colchetes. Preservem os títulos, os nomes dos perfis e as colunas. Usem `ND` para dado indisponível, com justificativa, e `0` para contagem efetivamente igual a zero.

## Identificação e ambiente

- Integrantes: Marina Torres; Arthur Madureira
- artifactId: MarinaTorres-ArthurMadureira
- Java: OpenJDK/Oracle JDK 21.0.10 (via `JAVA_HOME`, confirmado em `mvnw -v`)
- Maven: 3.9.16 (Maven Wrapper do projeto)
- Sistema operacional: Windows 11 Home Single Language, versão 10.0.26200

## Reprodução das consultas por API

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`, com o teto de tokens de conclusão alterado pelo grupo de 4.096 para 8.192 (ver desvio abaixo)
- Python: 3.14.4
- Plano congelado: [manifesto](plano-llm/manifesto.json)
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl)
- Comando utilizado: `python3 scripts/gerar_testes_llm.py gerar`
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados: recusas da API por limite de tokens por minuto durante as consultas oficiais e alteração do teto de tokens de conclusão, ambos descritos abaixo. O piloto de acesso foi executado em 24/11/2026 com `python scripts/gerar_testes_llm.py piloto --saida evidencias-piloto` e retornou `piloto: ok` (HTTP 200, modelo retornado `openai/gpt-oss-120b`); a evidência está em [evidencias-piloto](evidencias-piloto/eventos.jsonl). Os cabeçalhos do piloto indicaram limite de 8.000 tokens por minuto na conta; o teto de 4.096 tokens de conclusão definido no script não foi alterado nessa ocasião.
- **Desvio do protocolo: teto de tokens de conclusão.** Em 01/12/2026, antes do congelamento do plano, o grupo alterou `max_completion_tokens` de 4.096 para 8.192 em `scripts/gerar_testes_llm.py` (linha 27). Os demais parâmetros (modelo, temperatura 0, esforço de raciocínio baixo, sem streaming) não foram alterados, e o mesmo teto vale para as 12 condições. Motivo: uma consulta de teste não oficial com o prompt `aluguel-completa` (5.863 tokens de entrada) terminou com `finish_reason = length` ao atingir 4.096 tokens de saída, devolvendo uma suíte cortada no meio de um método e que não compilaria. Como a truncagem tende a afetar mais as condições com mais material, ela poderia distorcer a comparação entre condições, em especial Completa − Sem análise. Repetida com o teto de 8.192, a mesma consulta terminou com `finish_reason = stop` e 3.600 tokens de saída. As duas consultas de teste ficaram fora das evidências oficiais (`target/teste-cota/` e `target/teste-cota-8192/`, não versionados). O hash do script com o novo teto consta do manifesto do plano congelado. Como o enunciado indica que ajustes de parâmetros cabem ao docente, a alteração foi comunicada a ele antes das consultas oficiais, e ele a autorizou com a condição de que fosse registrada neste relatório. O guia `docs/consulta-llm.md` foi mantido como recebido e ainda menciona 4.096.
- **Incidentes nas consultas oficiais.** A geração oficial (`python3 scripts/gerar_testes_llm.py gerar`) foi iniciada em 01/12/2026 às 22:28 UTC e retomada com o mesmo comando após cada interrupção, conforme o guia; as tentativas com falha foram preservadas em `evidencias/<perfil>/tentativas/` e no [log da API](evidencias/eventos.jsonl). A API recusou algumas requisições pelo limite de 8.000 tokens por minuto da conta Free. O erro HTTP 413 (*Request too large*) indica que a estimativa da própria API para a requisição, que considera o teto de conclusão, superou o limite, independentemente da cota já usada; o HTTP 429 indica cota do minuto esgotada. A estimativa informada pela API variou entre tentativas do mesmo prompt, e perfis recusados foram aceitos em nova tentativa.

| Perfil | Tentativa | Horário (UTC) | HTTP | Mensagem resumida da API | Situação |
|---|---|---|---|---|---|
| aluguel-sem-especificacao | 001 | 22:29 | 413 | Request too large: limite 8.000, solicitado 9.022 | Aceito na tentativa 002 |
| poquer-completa | 001 | 22:34 | 429 | Rate limit reached: limite 8.000, usado 1.589, solicitado 7.852 | Aceito na tentativa 004 |
| poquer-completa | 002 | 22:35 | 413 | Request too large: limite 8.000, solicitado 9.021 | Aceito na tentativa 004 |
| poquer-completa | 003 | 22:35 | 413 | Request too large: limite 8.000, solicitado 9.021 | Aceito na tentativa 004 |
| poquer-sem-especificacao | 001 | 22:37 | 413 | Request too large: limite 8.000, solicitado 8.673 | Aceito na tentativa 005 |
| poquer-sem-especificacao | 002 | 22:39 | 413 | Request too large: limite 8.000, solicitado 8.673 | Aceito na tentativa 005 |
| poquer-sem-especificacao | 003 | 22:41 | 413 | Request too large: limite 8.000, solicitado 8.046 | Aceito na tentativa 005 |
| poquer-sem-especificacao | 004 | 22:42 | 413 | Request too large: limite 8.000, solicitado 8.046 | Aceito na tentativa 005 |

Às 22:47 UTC, poquer-sem-especificacao foi aceito na tentativa 005, e os perfis restantes foram consultados sem novas recusas; a última retomada, às 22:52 UTC, não encontrou perfis pendentes. Não foi necessário trocar a chave de API nem a conta da Groq. Os 12 perfis terminaram com HTTP 200 e `finish_reason = stop`, sem truncagem:

| Perfil | Tentativa aceita | Tokens de entrada | Tokens de saída | Métodos `@Test` na resposta |
|---|---|---|---|---|
| aluguel-completa | 001 | 5.979 | 3.486 | 31 |
| aluguel-sem-codigo | 001 | 4.659 | 3.624 | 27 |
| aluguel-sem-especificacao | 002 | 5.536 | 3.986 | 26 |
| aluguel-sem-analise | 001 | 2.086 | 2.817 | 25 |
| poquer-completa | 004 | 5.035 | 3.359 | 22 |
| poquer-sem-codigo | 001 | 4.035 | 3.212 | 21 |
| poquer-sem-especificacao | 005 | 4.687 | 2.515 | 20 |
| poquer-sem-analise | 001 | 1.652 | 2.205 | 15 |
| academico-completa | 001 | 4.010 | 2.085 | 16 |
| academico-sem-codigo | 001 | 3.482 | 2.393 | 18 |
| academico-sem-especificacao | 001 | 3.676 | 2.639 | 18 |
| academico-sem-analise | 001 | 1.110 | 1.686 | 10 |

A contagem de `@Test` refere-se à resposta bruta, antes de qualquer ajuste. As tentativas recusadas não geraram suítes e permanecem apenas como registro.

## Análises anteriores às consultas

Preencham os arquivos abaixo antes da geração. Registrem as classes de equivalência, os valores-limite, as tabelas de decisão e as obrigações de cobertura aplicáveis. Justifiquem critérios dispensados quando necessário. Os casos concretos e seus oráculos serão projetados pela LLM e discutidos após a geração.

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

O processo de elaboração das análises, incluindo a revisão feita com apoio de IA, está descrito na seção [Uso de IA no desenvolvimento da atividade](#uso-de-ia-no-desenvolvimento-da-atividade).

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | [comando] | [resultado] | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | [comando] | [resultado] | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | [comando] | [resultado] | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | [comando] | [resultado] | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | [comando] | [resultado] | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | [comando] | [resultado] | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | [comando] | [resultado] | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | [comando] | [resultado] | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | [comando] | [resultado] | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | [comando] | [resultado] | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | [comando] | [resultado] | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | [comando] | [resultado] | [registro](evidencias/academico-sem-analise/registro.md) |

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| aluguel-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| aluguel-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| aluguel-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| aluguel-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| aluguel-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| aluguel-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| aluguel | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| aluguel | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | [valor] | [valor] | [valor] | [referência] | [análise] |
| poquer | [valor] | [valor] | [valor] | [referência] | [análise] |
| academico | [valor] | [valor] | [valor] | [referência] | [análise] |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

- aluguel: [análise]
- poquer: [análise]
- academico: [análise]

## Uso de IA no desenvolvimento da atividade

Em 24/11/2026, o docente autorizou o uso de IA em todas as etapas da atividade, com a condição de que todo uso seja registrado neste relatório. Esta seção registra o uso de IA **pelo grupo durante o trabalho**, que é distinto da LLM objeto do experimento (GPT-OSS 120B via Groq, usada apenas pelo script para gerar as suítes).

### Ferramenta

| Item | Valor |
|---|---|
| Modelo | Claude Opus 5.5 |
| Identificador do modelo | `claude-opus-5-5` |
| Fornecedor | Anthropic |
| Agente / interface | Claude Code (CLI oficial da Anthropic), executado localmente no Windows 11 a partir da pasta `C:\ProjetosDEV\projeto-ts` |
| Ferramentas do agente usadas | leitura de arquivos e PDFs, busca em arquivos, edição e escrita de arquivos, execução de comandos no terminal (Git Bash e PowerShell) |
| Subagentes | nenhum |
| Memória do agente | memória local do Claude Code e um plano de execução fora do repositório, usados apenas para retomar o trabalho entre sessões |
| Período de uso | desde 24/11/2026 |

- O assistente leu arquivos do projeto e os rascunhos do grupo, executou comandos locais (Git, Maven Wrapper e o script Python) e editou arquivos. Nenhuma credencial foi enviada ao assistente: a chave da Groq foi colada diretamente no `.env` por uma integrante.
- O assistente não participa da geração das suítes. As 12 suítes são geradas exclusivamente pelo GPT-OSS 120B via script oficial, conforme o protocolo.

### Fluxo de trabalho adotado nas análises

1. O grupo lê a especificação e escreve um rascunho próprio da análise caixa-preta (documento externo, exportado em PDF).
2. O assistente revisa o rascunho comparando-o com a especificação e aponta erros, classes, limites e regras ausentes, sem reescrever a análise.
3. A pedido do grupo, o assistente transcreve o rascunho para o arquivo `analises/<funcionalidade>.md` no formato do modelo, preservando o conteúdo (inclusive erros ainda não corrigidos) e acrescentando apenas os identificadores de regra.
4. O grupo corrige a análise a partir da revisão.

### Registro cronológico

| Data | Etapa | O que o grupo fez | O que a IA fez | Evidência |
|---|---|---|---|---|
| 24/11/2026 | Sincronização do repositório | Clonou o repositório original do GitLab e publicou no GitHub | Explicou como incorporar atualizações do repositório original com um remote `upstream` e `git merge`, em vez de clonar de novo | Histórico Git |
| 24/11/2026 | Planejamento | Pediu leitura do enunciado e planejamento conjunto | Leu README, modelo de relatório e templates; verificou o estado do projeto; propôs um plano em fases alinhado às entregas semanais | — |
| 24/11/2026 | Configuração do ambiente | Gerou a chave da Groq, colou-a no `.env` e informou o `artifactId` | Verificou JDK, Maven e Python; executou `preparar` e `verificar` no plano de demonstração; criou o `.env` a partir do modelo; executou o piloto; verificou que a chave não aparece nas evidências; atualizou o `artifactId` no `pom.xml` | `evidencias-piloto/`; commit `23e6406` |
| 24/11/2026 | Caixa-preta — acadêmico | Escreveu o rascunho da análise | Revisou o rascunho e apontou lacunas: notas não finitas, classes válidas, exceções por classe inválida, inclusão dos limites, limites do domínio, nota 3, pares de arredondamento `HALF_UP`, ambiguidade entre validação e arredondamento, regra de média ≥ 7 com nota < 3 e regras de exceção. Transcreveu o rascunho para o modelo com IDs `ACA-01` a `ACA-09` | `analises/academico.md`; commit `8445d53` |
| 24/11/2026 | Caixa-preta — pôquer | Escreveu o rascunho da análise | Revisou o rascunho e apontou: classe SEQUENCIA descrita com "5 naipes iguais" em contradição com a especificação; classes não exatas em TRINCA, DOIS_PARES e UM_PAR; naipe indiferente nas mãos por repetição; ausência de CARTA_ALTA, classes inválidas por lista, invariância à ordem e valores-limite do ás e do tamanho das listas. Transcreveu o rascunho para o modelo com IDs `POQ-01` a `POQ-09`, omitindo a página que apenas copiava a especificação | `analises/poquer.md` |
| 30/11/2026 | Relatório | Pediu a redação do relatório e o registro do uso de IA, conforme a autorização do docente de 24/11/2026 | Preencheu identificação, ambiente e reprodução com os dados verificados e criou esta seção de registro | `relatorio-llm.md` |
| 01/12/2026 | Caixa-preta — aluguel | Escreveu um rascunho inicial (incompleto) da análise | Revisou o rascunho e apontou: "HALF_UP" descrito como arredondamento para cima; classe "não inteiros" impossível pelos tipos `int`; zero diárias também inválido; ausência do efeito de `possuiAtrasoAnterior` na fidelidade, da franquia por diária e da tarifa única (não progressiva) sobre todo o excedente, dos valores do seguro por diária e da regra de atraso; precedência de `NullPointerException`; valores-limite de diárias, fidelidade, excedente de km e atraso; sugeriu tabelas de decisão por componente. A pedido do grupo, transcreveu o rascunho para o modelo, omitindo o trecho que apenas copiava a especificação e marcando como PENDENTE os valores-limite, a tabela de decisão e a caixa-branca, ausentes no rascunho | `analises/aluguel.md` |
| 01/12/2026 | Caixa-preta — levantamento de pendências | Pediu a lista consolidada de pendências | Listou, por arquivo e por tabela, os erros e as lacunas das três análises caixa-preta | — |
| 01/12/2026 | Caixa-preta — conclusão das três funcionalidades | Pediu que a IA completasse as pendências | Antes de alterar, preservou as transcrições dos rascunhos do grupo em `analises/rascunhos/`. Corrigiu os erros apontados e completou as três análises caixa-preta a partir da especificação: classes válidas e inválidas com as exceções, valores-limite com a classe de cada limite, tabelas de decisão com regras de exceção (acadêmico `ACA-01` a `ACA-09` e `ACA-E1` a `ACA-E5`; pôquer `POQ-01` a `POQ-11` e `POQ-E1` a `POQ-E4`; aluguel por componente, `ALU-DUR`, `ALU-FID`, `ALU-KM`, `ALU-SEG`, `ALU-ATR` e `ALU-EXC`). No acadêmico, identificou que a média das notas arredondadas é a soma dividida por 3 e registrou as somas que cruzam 3, 5 e 7. Conferiu a montagem com `preparar` e `verificar` em um plano de teste em `target/` | `analises/academico.md`, `analises/poquer.md`, `analises/aluguel.md`; rascunhos em `analises/rascunhos/` |
| 01/12/2026 | Caixa-branca — aluguel | Escreveu o rascunho como comentários sobre uma cópia do código de produção, em duas versões, sem alterar o código | Revisou as duas versões e apontou: redução dos casos de nulos pelo curto-circuito; validações numéricas como decisões separadas e sequenciais; `else` da categoria e do seguro limitado a um único valor; erro na fidelidade (PRATA com 5 ou 6 diárias também recebe 0%) e ausência do curto-circuito e da cobertura por condição; tarifa única do excedente; uso da diária sem desconto no atraso. A pedido do grupo, transcreveu os comentários para a tabela, corrigiu esses pontos e completou a coluna de obrigação de cobertura e as observações sobre `long` e arredondamento só no total | `analises/aluguel.md`; rascunho em `analises/rascunhos/aluguel-caixa-branca-rascunho-grupo.md` |
| 01/12/2026 | Caixa-branca — acadêmico | Escreveu o rascunho como comentários sobre uma cópia do código de produção, sem alterá-lo | Revisou o rascunho e apontou: comentário invertido na decisão da média abaixo de 3; ausência dos `requireNonNull` e da ordem das validações; omissão da condição de nota não finita; ausência do curto-circuito nas decisões compostas. A pedido do grupo, transcreveu os comentários para a tabela, corrigiu esses pontos e completou as obrigações de cobertura, registrando também o que o código esclarece em relação à especificação (validação da frequência antes das notas e do domínio antes do arredondamento) | `analises/academico.md`; rascunho em `analises/rascunhos/academico-caixa-branca-rascunho-grupo.md` |
| 01/12/2026 | Caixa-branca — pôquer | Escreveu o rascunho como comentários sobre uma cópia do código de produção, sem alterá-lo | Transcreveu os comentários para a tabela e completou a análise com as decisões não comentadas e o curto-circuito: nulos tratados por `List.copyOf` antes da validação de tamanho (nulo prevalece sobre tamanho inválido), decisão composta do tamanho, laço de cartas distintas, condição composta da sequência (ás valendo 1, diferença 4), contagem de frequências e as dez decisões de classificação com as respectivas obrigações de cobertura | `analises/poquer.md`; rascunho em `analises/rascunhos/poquer-caixa-branca-rascunho-grupo.md` |
| 01/12/2026 | Teste de cota antes do congelamento | Pediu o teste antes de congelar o plano | Montou um plano de teste em `target/plano-teste` e executou uma única consulta não oficial (`gerar --plano target/plano-teste --perfil aluguel-completa --saida target/teste-cota`). Resultado: HTTP 200, 5.863 tokens de entrada, 4.096 de saída e `finish_reason = length`, com a suíte truncada no meio de um método após 32 testes. Essa consulta não integra as evidências oficiais | `target/teste-cota/` (não versionado) |
| 01/12/2026 | Alteração do teto de tokens | Decidiu aumentar o teto de tokens de conclusão e pediu o registro no relatório | Alterou `max_completion_tokens` de 4.096 para 8.192 em `scripts/gerar_testes_llm.py`, remontou o plano de teste e repetiu a consulta não oficial de `aluguel-completa` (HTTP 200, `finish_reason = stop`, 3.600 tokens de saída, 30 testes). Registrou o desvio na seção de reprodução | `scripts/gerar_testes_llm.py`; `target/teste-cota-8192/` (não versionado) |
| 01/12/2026 | Revisão final antes do congelamento | Revisou as análises e questionou uma frase ambígua ("incluindo 74 e 75") | Revisou criticamente as três análises e, a pedido do grupo, reescreveu nove frases que citavam valores de fronteira sem indicar a grandeza ou o lado do limite: no acadêmico, as fronteiras de frequência, média, menor nota e arredondamento; no aluguel, as fronteiras de diárias, de excedente de km e de horas de atraso. Não houve mudança de critério | `analises/academico.md`, `analises/aluguel.md` |
| 01/12/2026 | Congelamento do plano | Aprovou as análises e pediu o congelamento | Executou `python scripts/gerar_testes_llm.py preparar` e `verificar`, criando `plano-llm/` com os 12 prompts, a cópia das análises e o manifesto (parâmetros: `openai/gpt-oss-120b`, temperatura 0, `max_completion_tokens` 8.192, esforço de raciocínio baixo). O congelamento é o commit de `plano-llm/` feito pelo grupo | [manifesto](plano-llm/manifesto.json) |
| 01/12/2026 | Registro dos incidentes da geração | Executou a geração oficial e as retomadas, e pediu o registro das falhas | Analisou `evidencias/eventos.jsonl` e as respostas brutas e registrou na seção de reprodução cada tentativa recusada (HTTP 413 e 429), com horário, mensagem resumida e situação | [log da API](evidencias/eventos.jsonl) |
| 01/12/2026 | Conclusão da geração | Retomou a geração até concluir os 12 perfis | Conferiu `evidencias/resumo.json` e `eventos.jsonl`, atualizou a tabela de incidentes e registrou tokens, motivo de término e número de testes de cada resposta | [log da API](evidencias/eventos.jsonl) |

### Implicações para a interpretação dos resultados

O bloco **Análise** dos prompts é o material produzido pelo grupo, e a comparação Completa − Sem análise é usada para estimar sua contribuição. Como esse material foi revisado com apoio de IA, a comparação mede o efeito da análise elaborada pelo grupo com essa revisão, e não de uma análise produzida sem nenhum apoio. A contribuição de cada parte pode ser conferida comparando as transcrições dos rascunhos do grupo, preservadas em [analises/rascunhos/](analises/rascunhos/), com as versões finais em `analises/`: o grupo produziu os rascunhos da caixa-preta, e a IA revisou, corrigiu e completou essas análises. Assim, a comparação Completa − Sem análise mede o efeito de uma análise elaborada em conjunto pelo grupo e pela IA.
