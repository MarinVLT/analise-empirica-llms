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
| aluguel-completa | `./mvnw -Paluguel-completa,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 31 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `./mvnw -Paluguel-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 27 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `./mvnw -Paluguel-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 26 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `./mvnw -Paluguel-sem-analise,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 25 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | `./mvnw -Ppoquer-completa,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 22 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | `./mvnw -Ppoquer-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 21 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | `./mvnw -Ppoquer-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 20 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | `./mvnw -Ppoquer-sem-analise,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 15 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | `./mvnw -Pacademico-completa,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 16 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | `./mvnw -Pacademico-sem-codigo,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | `./mvnw -Pacademico-sem-especificacao,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | `./mvnw -Pacademico-sem-analise,medir,tsdetect -Dpython.executable=python verify` | BUILD SUCCESS: 24 testes, 0 falhas, 0 erros; JaCoCo, PIT e tsDetect gerados (após colocar os grupos `@Nested` na classe principal) | [registro](evidencias/academico-sem-analise/registro.md) |

### Erros nas suítes geradas e ajustes

Em 07/12/2026, o grupo transcreveu as 12 respostas para as classes dos perfis. Comparamos cada suíte, linha a linha e ignorando espaços, com `resposta.txt` da tentativa aceita. A transcrição é fiel: as únicas diferenças são o nome da classe nas 12 suítes e o pacote em `academico-sem-codigo`. Seguindo a orientação do docente, primeiro registramos os erros encontrados e depois os corrigimos para que os testes rodassem.

**Política aplicada às 12 suítes.**
- O código de produção não foi alterado e nenhum teste foi excluído.
- Erros de compilação e de integração receberam a menor alteração possível.
- Testes que falharam foram conferidos com a especificação. Quando o erro estava no oráculo, o valor esperado foi corrigido pela especificação, e não pelo valor que o código devolve.
- Cada alteração está marcada na suíte com um comentário `// AJUSTE` e detalhada no `registro.md` do perfil. A resposta original continua em `evidencias/<perfil>/tentativas/NNN/resposta.txt`.

**Observação sobre a compilação.** Na primeira execução, o Maven informou `BUILD SUCCESS` mesmo com erros nas suítes. As classes em `target/` tinham sido compiladas pelo editor (compilador Eclipse da extensão Java), que gera classes com "Unresolved compilation problem" em vez de falhar, e o Maven as considerou atualizadas. Apagamos `target/classes`, `target/test-classes` e `target/maven-status` e recompilamos com o `javac` do JDK 21.0.10 usado pelo Maven Wrapper. Os erros abaixo são os desse `javac`.

**Erros encontrados (situação antes dos ajustes).**

| Perfil | Tipo | Método ou local | Erro | Ajuste |
|---|---|---|---|---|
| todos | Integração | declaração da classe | A IA nomeou a classe `CalculadoraCustoLocacaoTest`, `MaoTest` ou `ConsolidacaoParcialTest` | Renomeada para a classe do perfil (`SuiteCompleta`, `SuiteSemCodigo`, `SuiteSemEspecificacao`, `SuiteSemAnalise`) |
| academico-sem-codigo | Integração | `package` | `br.com.academico.test` | `br.com.academico` |
| academico-sem-especificacao | Compilação (sintaxe) | 4 nomes de método | `>=` dentro do identificador (por exemplo `mediaEntre5E7ComTodasNotas>=3DeveRetornarAPRN`) | `>=` → `MaiorIgual` |
| academico-sem-codigo | Compilação | `bordaFrequenciaSetentaECinco` | `SituacaoAcademica.RECN` não existe; a IA comentou "intentional fail to verify test logic" | `APRN`, valor da especificação para notas 5; 5; 5 e frequência 75 (`ACA-08`) |
| aluguel-completa | Compilação | `verificaEscalaDoResultado` | `BigDecimal.roundingMode()` não existe | Asserção removida; permanece `assertEquals(2, total.scale())` |
| poquer-completa | Compilação | `doisPares`, `cartaAlta`, `passagemReiAsNaoSequencia` | `ValorCarta.SES`, `J`, `QUEEN`, `KING` não existem; a própria IA reatribuía a variável com os nomes corretos na linha seguinte | Trocados pelos nomes que a IA usou na reatribuição (`SETE`, `VALETE`, `DAMA`, `REI`) |
| poquer-sem-codigo | Compilação | `naoSequenciaQuebraReiAs`, `umPar` | `ValorCarta.J`, `Q`, `K` e `SETA` não existem | `VALETE`, `DAMA`, `REI` e `SETE` |
| poquer-completa | Erro de execução | `elementoNuloEmValores`, `elementoNuloEmNaipes` | `List.of(..., null, ...)` lança `NullPointerException` ao montar a lista, fora do `assertThrows` | `Arrays.asList` |
| 11 perfis (todos exceto aluguel-completa) | Integração com o tsDetect | classes internas `@Nested` | O tsDetect não reconhece testes em classes `@Nested`, e a medição de smells falhava | Grupos colocados na classe principal, com orientação do docente (ver [Test smells por perfil](#test-smells-por-perfil)) |
| poquer-sem-analise | Erro de execução | `elementoNulo` | Mesmo problema de `List.of` com `null` | `java.util.Arrays.asList` |
| aluguel-completa | Oráculo | `fidelidadePrataSemDireitoPorDiariasInsuficientes` | Esperado 342,00; a IA usou 360 como bruto de 6 diárias ECONOMICO | 684,00 (720 − 5%) |
| aluguel-completa | Oráculo | `seguroCompleto` | Esperado 675,00; desconto por duração omitido | 648,00 (540 − 5% + 135) |
| aluguel-sem-codigo | Oráculo | `ouroQuatroDiariasNaoRecebeFidelidade` | Esperado 720,00; a IA pôs 4 diárias na faixa de 0% | 684,00 (3–6 diárias → 5%) |
| aluguel-sem-especificacao | Oráculo | `fidelidadePrataComDireito` | Esperado 717,20; erro aritmético (5% de 756 calculado como 38,80) | 718,20 |
| aluguel-sem-analise | Oráculo | `semCustoQuandoDentroDaFranquia` | Esperado 360,00; desconto por duração omitido | 342,00 |
| aluguel-sem-analise | Oráculo | `tarifa1_50AcimaDe300KmExcedente` | Esperado 1.080,00; desconto por duração omitido | 1.056,00 (456 + 600) |
| academico-completa | Oráculo | `arredondamentoDeNotaAproximaFronteiraDeTres` | Esperado `APRN` para 2,95; 5; 5; a média 4,3 é ignorada | `REC` (`ACA-06`) |
| academico-sem-analise | Oráculo | `tabelaDecisao`, linha `"5.5,80,REC"` | O método usa a mesma nota três vezes, então não existe "nota < 3"; o resultado é `APRN` | `APRN`. A linha passa a repetir a anterior, e a regra de nota < 3 fica sem cobertura nessa tabela |

**Resumo por perfil.**

| Perfil | Ajustes (incl. nome da classe e `@Nested`) | De compilação ou integração | De oráculo | Testes no Surefire após os ajustes | Falhas / erros |
|---|---|---|---|---|---|
| aluguel-completa | 4 | 2 | 2 | 31 | 0 / 0 |
| aluguel-sem-codigo | 3 | 2 | 1 | 27 | 0 / 0 |
| aluguel-sem-especificacao | 3 | 2 | 1 | 26 | 0 / 0 |
| aluguel-sem-analise | 4 | 2 | 2 | 25 | 0 / 0 |
| poquer-completa | 7 | 7 | 0 | 22 | 0 / 0 |
| poquer-sem-codigo | 4 | 4 | 0 | 21 | 0 / 0 |
| poquer-sem-especificacao | 2 | 2 | 0 | 20 | 0 / 0 |
| poquer-sem-analise | 3 | 3 | 0 | 15 | 0 / 0 |
| academico-completa | 3 | 2 | 1 | 16 | 0 / 0 |
| academico-sem-codigo | 4 | 4 | 0 | 18 | 0 / 0 |
| academico-sem-especificacao | 3 | 3 | 0 | 18 | 0 / 0 |
| academico-sem-analise | 3 | 2 | 1 | 24 | 0 / 0 |

Em `academico-sem-analise`, o Surefire conta 24 execuções porque o teste parametrizado `tabelaDecisao` gera uma execução por linha. A tabela da seção de reprodução conta 10 métodos `@Test`. Nas quatro suítes de aluguel, cinco dos seis oráculos errados vêm da omissão do desconto por duração ou de erro na faixa de diárias. O sexto é um erro aritmético. As condições com o bloco **Especificação** também erraram (`aluguel-completa`, `aluguel-sem-codigo`), então o erro é de cálculo da IA e não de falta de informação. Esses casos são retomados na discussão.

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 31 | 0 | 0 | 0 | 0 | 54/54 | 48/48 | 36/40 | 4 | 0 | 0 | nenhum |
| aluguel-sem-codigo | 27 | 0 | 0 | 0 | 0 | 54/54 | 47/48 | 36/40 | 4 | 0 | 0 | nenhum |
| aluguel-sem-especificacao | 26 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 35/40 | 5 | 0 | 0 | nenhum |
| aluguel-sem-analise | 25 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 36/40 | 4 | 0 | 0 | nenhum |
| poquer-completa | 22 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-codigo | 21 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-especificacao | 20 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-analise | 15 | 0 | 0 | 0 | 0 | 45/45 | 45/46 | 35/36 | 1 | 0 | 0 | nenhum |
| academico-completa | 16 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 25/27 | 2 | 0 | 0 | nenhum |
| academico-sem-codigo | 18 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 22/27 | 5 | 0 | 0 | nenhum |
| academico-sem-especificacao | 18 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 23/27 | 4 | 0 | 0 | nenhum |
| academico-sem-analise | 24 | 0 | 0 | 0 | 0 | 22/23 | 21/22 | 17/27 | 10 | 0 | 0 | nenhum |

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

Na primeira medição, o tsDetect não reconheceu os testes de 11 suítes, porque a LLM os agrupou em classes internas `@Nested` e o detector analisa só os métodos da classe de topo. Por isso a medição terminou com erro (`NumberOfMethods = 0`; em `poquer-sem-codigo`, 8 dos 21 métodos). Com a orientação do docente, colocamos os grupos na classe principal, registramos o ajuste e medimos tudo de novo. Os métodos, os oráculos e a ordem não mudaram: em cada grupo, saíram só a anotação `@Nested`, a declaração da classe interna e a chave de fechamento, e um comentário `// AJUSTE` guarda o nome do grupo. Testes no Surefire, linhas, ramos e mutantes ficaram idênticos aos da primeira medição nos 12 perfis, o que confirma que o ajuste não alterou o comportamento das suítes. As contagens abaixo são das suítes já ajustadas.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | 31 | 56 | Lazy Test 31, Magic Number Test 25 | [summary.json](evidencias/aluguel-completa/tsdetect/summary.json) |
| aluguel-sem-codigo | 27 | 48 | Lazy Test 27, Magic Number Test 21 | [summary.json](evidencias/aluguel-sem-codigo/tsdetect/summary.json) |
| aluguel-sem-especificacao | 26 | 26 | Lazy Test 26 | [summary.json](evidencias/aluguel-sem-especificacao/tsdetect/summary.json) |
| aluguel-sem-analise | 25 | 25 | Lazy Test 25 | [summary.json](evidencias/aluguel-sem-analise/tsdetect/summary.json) |
| poquer-completa | 22 | 16 | Assertion Roulette 1, Eager Test 1, Lazy Test 14 | [summary.json](evidencias/poquer-completa/tsdetect/summary.json) |
| poquer-sem-codigo | 21 | 17 | Assertion Roulette 1, Eager Test 1, Lazy Test 15 | [summary.json](evidencias/poquer-sem-codigo/tsdetect/summary.json) |
| poquer-sem-especificacao | 20 | 14 | Eager Test 1, Lazy Test 13 | [summary.json](evidencias/poquer-sem-especificacao/tsdetect/summary.json) |
| poquer-sem-analise | 15 | 14 | Assertion Roulette 3, Lazy Test 11 | [summary.json](evidencias/poquer-sem-analise/tsdetect/summary.json) |
| academico-completa | 16 | 34 | Assertion Roulette 8, Eager Test 4, Lazy Test 11, Magic Number Test 11 | [summary.json](evidencias/academico-completa/tsdetect/summary.json) |
| academico-sem-codigo | 18 | 37 | Assertion Roulette 3, Eager Test 3, Lazy Test 21, Magic Number Test 10 | [summary.json](evidencias/academico-sem-codigo/tsdetect/summary.json) |
| academico-sem-especificacao | 18 | 36 | Assertion Roulette 5, Eager Test 5, Lazy Test 26 | [summary.json](evidencias/academico-sem-especificacao/tsdetect/summary.json) |
| academico-sem-analise | 13 | 20 | Assertion Roulette 2, Eager Test 2, Lazy Test 16 | [summary.json](evidencias/academico-sem-analise/tsdetect/summary.json) |

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | 0,0 | +2,1 | 0,0 | não se aplica |
| aluguel | Completa − Sem especificação | 0,0 | +6,3 | +2,5 | não se aplica |
| aluguel | Completa − Sem análise | 0,0 | +6,3 | 0,0 | não se aplica |
| poquer | Completa − Sem código | 0,0 | 0,0 | 0,0 | não se aplica |
| poquer | Completa − Sem especificação | 0,0 | 0,0 | 0,0 | não se aplica |
| poquer | Completa − Sem análise | 0,0 | +2,2 | +2,8 | não se aplica |
| academico | Completa − Sem código | 0,0 | 0,0 | +11,1 | não se aplica |
| academico | Completa − Sem especificação | 0,0 | 0,0 | +7,4 | não se aplica |
| academico | Completa − Sem análise | 0,0 | +4,5 | +29,6 | não se aplica |

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | [valor] | [valor] | [valor] | [referência] | [análise] |
| poquer | [valor] | [valor] | [valor] | [referência] | [análise] |
| academico | [valor] | [valor] | [valor] | [referência] | [análise] |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

**Visão geral.** Nas três funcionalidades, a condição Sem análise produziu a menor suíte em métodos (25, 15 e 10 `@Test`) e foi a única que perdeu mutantes ou ramos em todas elas. A diferença Completa − Sem análise, que é a comparação principal, foi positiva em ramos nas três (+6,3 pp no aluguel, +2,2 pp no pôquer e +4,5 pp no acadêmico). Em mutação, foi positiva no pôquer (+2,8 pp) e no acadêmico (+29,6 pp) e nula no aluguel. As ablações de código e de especificação mudaram pouco, o que já esperávamos: a análise do grupo reproduz as regras da especificação e as decisões do código, então tirar um desses blocos não remove a informação do prompt. Com a cobertura de linhas no teto (100% no aluguel e no pôquer; 22/23 no acadêmico), linhas não distinguem as condições, e o score de mutação e os ramos são as métricas que discriminam.

![Score de mutação por condição nas três funcionalidades](docs/graficos/mutacao-por-condicao.svg)

*Figura 1 — Score de mutação (KILLED/total) por condição. A queda da condição Sem análise é pequena no aluguel e no pôquer e grande no acadêmico (63% contra 92,6% da Completa). Fonte: `evidencias/<perfil>/pit/mutations.xml`, `jacoco/jacoco.xml` e `tsdetect/summary.json`; gerado por [`docs/graficos/gerar_graficos.py`](docs/graficos/gerar_graficos.py). Os valores exatos estão nas tabelas de métricas e de test smells.*

![Mutantes sobreviventes e ramos não cobertos por condição](docs/graficos/lacunas-por-condicao.svg)

*Figura 2 — Lacunas de cada suíte em números absolutos. A condição Sem análise tem lacunas nas três funcionalidades; no aluguel, os 4 sobreviventes comuns às quatro condições são os limites que nenhuma suíte testou (linhas 68, 103, 110 e 114).*

**O que nem a condição Completa aproveitou.** Os mutantes sobreviventes são quase todos `ConditionalsBoundary`, ou seja, troca de `<` por `<=` em um limite. Esses limites estavam escritos na análise do grupo, que foi enviada no prompt da condição Completa, e mesmo assim a LLM não gerou casos exatamente neles. Isso mostra que fornecer a análise aumenta a cobertura de regras, mas não garante que cada valor-limite vire um caso de teste.

- **aluguel:** as quatro suítes cobrem 54/54 linhas, e a Completa é a única que cobre os 48 ramos. As outras perdem ramos nas condições compostas de fidelidade (linhas 83 e 87 do código: PRATA ou OURO com atraso anterior); a Sem análise e a Sem especificação perdem 3 ramos. Em mutação, as quatro ficam entre 35 e 36 de 40, com os mesmos sobreviventes:
  - linha 68 (`numeroDiarias <= 14`): nenhuma suíte usa 14 diárias, embora a análise registre o limite "14 e 15" (`ALU-DUR-03`);
  - linhas 110 e 114 (excedente `<= 100` e `<= 300`): nenhuma suíte usa excedente de exatamente 100 ou 300 km, embora a análise registre "100 e 101" e "300 e 301" (`ALU-KM-02`, `ALU-KM-03`);
  - linha 103 (`quilometrosExcedentes <= 0`): consideramos esse mutante **equivalente**. Com excedente zero, trocar `<=` por `<` leva ao ramo da tarifa de R$ 0,80, que multiplica zero quilômetros e devolve o mesmo custo. Nenhum teste consegue matá-lo.

  O aluguel concentrou **6 dos 8 oráculos errados** (ver [Erros nas suítes geradas e ajustes](#erros-nas-suítes-geradas-e-ajustes)). Cinco deles vêm de esquecer o desconto por duração ou de pôr o número de diárias na faixa errada, e um é erro aritmético (5% de 756 calculado como 38,80). Os erros aparecem também na Completa e na Sem código, que receberam a especificação. Logo, não falta informação no prompt: a LLM erra ao **calcular** o valor esperado quando precisa combinar vários componentes. Em smells, só a Completa e a Sem código têm `Magic Number Test` (25 e 21), por motivos diferentes. A Completa chama o método de produção dentro da própria asserção, com os argumentos numéricos literais (24 asserções no formato `assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 8, 1200, 2, ...))`). A Sem código guarda o resultado numa variável, mas escreve o esperado como número (`assertEquals(bd(684.00), total)`). A Sem especificação e a Sem análise escrevem o esperado como texto (`bd("718.20")`, `new BigDecimal("342.00")`), que o tsDetect não conta como número mágico. A diferença é de estilo de escrita e não de qualidade dos casos. Para revisar, acrescentaríamos casos com 14 e 15 diárias, excedente de 100, 101, 300 e 301 km e PRATA/OURO com atraso anterior, além de conferir à mão cada valor esperado combinado.

- **poquer:** é a funcionalidade em que as condições menos se distinguem. Completa, Sem código e Sem especificação chegam a 45/45 linhas, 46/46 ramos e 36/36 mutantes. A única perda é da Sem análise: 45/46 ramos e 1 mutante sobrevivente na linha 15 (`this.valores.size() != 5 || this.naipes.size() != 5`). A suíte testa a lista de valores com tamanho errado, mas não a de naipes com tamanho errado quando a de valores está certa. Como o `||` faz curto-circuito, a segunda condição nunca é avaliada como verdadeira. Esse caso está nas obrigações de cobertura da caixa-branca do grupo (decisão composta do tamanho), e por isso a Completa o cobre e a Sem análise não. É um exemplo direto do efeito da análise. Nos smells, as quatro suítes são parecidas (14 a 17 ocorrências, quase todas `Lazy Test`); a Sem análise tem 3 `Assertion Roulette`, por exemplo `listaNula`, que agrupa duas `assertThrows` sem mensagem num `assertAll`. Nas suítes de pôquer, as falhas foram de montagem de teste e não de oráculo: constantes de enum inexistentes (`J`, `QUEEN`, `SETA`) e `List.of` com `null`. As listas com `null` faziam a exceção acontecer fora do `assertThrows`, e o teste só passaria por acaso. Para revisar, acrescentaríamos o caso de naipes com tamanho inválido e conferiríamos que cada teste de exceção chega de fato ao construtor de `Mao`.

- **academico:** é onde a análise fez mais diferença. A Completa mata 25/27 mutantes e a Sem análise só 17/27 (**+29,6 pp**), com 10 sobreviventes, todos de limite:
  - frequência 0 e 100 (linha 24);
  - média 3 (linhas 34 e 35);
  - frequência 75 (linha 37);
  - média 7 (linha 40);
  - média 5 e menor nota 3 (linha 44).

  A Sem análise tem a maior contagem no Surefire (24 execuções), mas isso vem do teste parametrizado `tabelaDecisao`, que usa **a mesma nota nas três posições**. Assim, a regra "média entre 5 e 7 com alguma nota abaixo de 3 → `REC`" nunca é exercitada: a linha `"5.5,80,REC"` tinha oráculo errado e, depois de corrigida, só repete a linha anterior. É um oráculo fraco que infla o número de testes sem aumentar a detecção de defeitos. As outras três suítes deixam sobreviver só os dois mutantes da linha 52 (`nota < 0 || nota > 10`), porque não usam nota exatamente 0 ou 10, limites que estavam na análise (tabela de valores-limite do domínio da nota). A linha não coberta (22/23) é a linha 7, a declaração da classe `ConsolidacaoParcial`, cujo construtor padrão nunca é chamado porque o método é estático; nenhuma suíte poderia cobri-la sem instanciar a classe. Nos smells, a Completa tem 8 `Assertion Roulette` e 4 `Eager Test`, porque agrupa várias verificações num só método (por exemplo, `notaNulaDeveLancarNullPointerException` com três `assertThrows`, uma por nota). Isso dificulta saber qual caso falhou. A Sem análise tem menos smells (20 contra 34), mas também a pior suíte: menos smells não significa suíte melhor. Também houve um oráculo errado na Completa (`arredondamentoDeNotaAproximaFronteiraDeTres`, que esperava `APRN` com média 4,3). Na Sem código, a LLM escreveu de propósito uma constante inexistente (`RECN`, "intentional fail to verify test logic"), o que mostra que ela inclui código que não serve como teste. Para revisar, separaríamos as verificações em métodos próprios ou com mensagem, usaríamos notas diferentes na tabela parametrizada e acrescentaríamos notas 0 e 10.

**Test smells em geral.** `Lazy Test` aparece em quase todos os métodos das 12 suítes, porque cada API tem um único método de produção (`calcularCustoLocacao`, `classificar`, `consolidarParcialmente`) e o tsDetect marca como "preguiçosos" os testes que chamam o mesmo método. Nesse contexto, o smell é efeito da API e não um problema real das suítes. Os smells que importam são `Assertion Roulette` e `Eager Test` no acadêmico e `Magic Number Test` no aluguel. Registramos também que a LLM organizou 11 das 12 suítes em classes `@Nested`, que o tsDetect não analisa. Precisamos colocar esses grupos na classe principal para medir os smells (ver [Test smells por perfil](#test-smells-por-perfil)). A forma como a LLM estrutura a suíte afeta diretamente quais ferramentas conseguem avaliá-la.

![Test smells por suíte, empilhados por tipo](docs/graficos/smells-por-suite.svg)

*Figura 3 — Ocorrências de test smells por suíte. `Magic Number Test` aparece só nas suítes Completa e Sem código do aluguel; `Assertion Roulette` e `Eager Test` concentram-se no acadêmico. Menos smells não significa suíte melhor: a Sem análise do acadêmico tem o menor total da funcionalidade e o pior score de mutação.*

**O que mudaríamos no projeto de testes.**
1. Na análise, transformar cada valor-limite numa lista explícita de casos obrigatórios, com as entradas concretas (por exemplo, "14 diárias", "excedente de 100 km"), em vez de descrevê-lo só como fronteira entre classes. Os sobreviventes mostram que a LLM ignora limites descritos de forma genérica.
2. Revisar à mão todo valor esperado que depende de mais de uma regra (o aluguel teve 6 oráculos errados em 4 suítes).
3. Exigir uma verificação por método ou mensagens nas asserções, para reduzir `Assertion Roulette`.
4. Em testes parametrizados, conferir se as linhas da tabela exercitam de fato a condição que o nome promete.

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
| 07/12/2026 | Transcrição das suítes | Transcreveu as 12 respostas para as classes dos perfis | Comparou cada suíte com a resposta bruta da tentativa aceita e confirmou que a transcrição é fiel, exceto pelo nome da classe e por um pacote | `src/test/java/`; `evidencias/<perfil>/tentativas/` |
| 07/12/2026 | Registro e correção dos erros | Informou a orientação do docente de registrar os erros e depois corrigi-los, e pediu as duas coisas | Identificou que o Maven usava classes compiladas pelo editor e recompilou com o `javac`. Listou os erros de compilação, integração e oráculo, conferiu cada falha com a especificação e registrou tudo na seção [Erros nas suítes geradas e ajustes](#erros-nas-suítes-geradas-e-ajustes) e nos 12 `registro.md`. Depois aplicou os ajustes mínimos (marcados com `// AJUSTE`), sem alterar o código de produção nem excluir testes, e confirmou que os 12 perfis executam sem falhas | `evidencias/<perfil>/registro.md`; `src/test/java/` |
| 07/12/2026 | Medição | Autorizou a execução da medição | Executou `-P<perfil>,medir,tsdetect verify` nos 12 perfis, com `-Dpython.executable=python` porque o Windows usado não tem o comando `python3` (o `pom.xml` não foi alterado). Apagou as classes compiladas antes de cada perfil e copiou log, Surefire, JaCoCo, PIT e tsDetect para `evidencias/<perfil>/`. Extraiu as métricas dos XML e preencheu as tabelas de execuções, métricas, test smells e comparação. Identificou que o tsDetect não reconhece testes em classes `@Nested` (11 das 12 suítes) e registrou `ND` com a justificativa, sem reestruturar as suítes | `evidencias/<perfil>/`; seções de métricas deste relatório |
| 07/12/2026 | Classes `@Nested` e nova medição | Informou que o docente orientou colocar os testes aninhados na classe principal, registrando o ajuste | Colocou os grupos `@Nested` das 11 suítes na classe principal com um script (só a anotação, a declaração e a chave de fechamento foram removidas; cada grupo ficou identificado por um comentário `// AJUSTE`). Repetiu a medição dos 12 perfis, conferiu que testes, cobertura e mutação ficaram idênticos e preencheu a tabela de test smells | `src/test/java/`; `evidencias/<perfil>/` |
| 08/12/2026 | Discussão | Pediu o rascunho da discussão, para revisão do grupo | Levantou dos relatórios PIT e JaCoCo os mutantes sobreviventes e os ramos não cobertos, comparou-os com os valores-limite e as obrigações de cobertura das análises do grupo e redigiu a discussão por funcionalidade, citando métodos, linhas do código e evidências | Seção [Discussão](#discussão) |
| 08/12/2026 | Gráficos da discussão | Pediu gráficos na discussão | Escreveu o script `docs/graficos/gerar_graficos.py` (Python puro, sem dependências), que lê as evidências e gera três SVG: score de mutação por condição, lacunas (sobreviventes e ramos não cobertos) e test smells por suíte. Validou a paleta de cores para daltonismo, conferiu a renderização nos temas claro e escuro e inseriu as figuras com legenda e fonte | [docs/graficos/](docs/graficos/) |

### Implicações para a interpretação dos resultados

O bloco **Análise** dos prompts é o material produzido pelo grupo, e a comparação Completa − Sem análise é usada para estimar sua contribuição. Como esse material foi revisado com apoio de IA, a comparação mede o efeito da análise elaborada pelo grupo com essa revisão, e não de uma análise produzida sem nenhum apoio. A contribuição de cada parte pode ser conferida comparando as transcrições dos rascunhos do grupo, preservadas em [analises/rascunhos/](analises/rascunhos/), com as versões finais em `analises/`: o grupo produziu os rascunhos da caixa-preta, e a IA revisou, corrigiu e completou essas análises. Assim, a comparação Completa − Sem análise mede o efeito de uma análise elaborada em conjunto pelo grupo e pela IA.
