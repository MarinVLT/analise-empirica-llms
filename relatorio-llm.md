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
- **Desvio do protocolo: teto de tokens de conclusão.** Em 01/12/2026, antes de congelar o plano, mudamos o `max_completion_tokens` de 4.096 para 8.192 em `scripts/gerar_testes_llm.py` (linha 27). Não mexemos nos outros parâmetros (modelo, temperatura 0, esforço de raciocínio baixo, sem streaming), e o mesmo teto vale para as 12 condições. Fizemos isso porque uma consulta de teste não oficial com o prompt `aluguel-completa` (5.863 tokens de entrada) terminou com `finish_reason = length` ao chegar em 4.096 tokens de saída, e a suíte veio cortada no meio de um método, sem condições de compilar. Ficamos preocupados porque esse corte tende a atingir mais as condições com mais material no prompt, o que poderia distorcer a comparação entre as condições, principalmente Completa − Sem análise. Quando repetimos a mesma consulta com o teto de 8.192, ela terminou com `finish_reason = stop` e 3.600 tokens de saída. As duas consultas de teste não fazem parte das evidências oficiais (`target/teste-cota/` e `target/teste-cota-8192/`, não versionados). O hash do script com o novo teto está no manifesto do plano congelado. Como o enunciado diz que ajustes de parâmetros cabem ao docente, avisamos o docente antes das consultas oficiais, e ele autorizou a mudança com a condição de que ela fosse registrada neste relatório. Mantivemos o guia `docs/consulta-llm.md` como recebemos, e por isso ele ainda fala em 4.096.
- **Incidentes nas consultas oficiais.** Começamos a geração oficial (`python3 scripts/gerar_testes_llm.py gerar`) em 01/12/2026 às 22:28 UTC e, a cada interrupção, retomamos com o mesmo comando, como o guia orienta. As tentativas que falharam ficaram guardadas em `evidencias/<perfil>/tentativas/` e no [log da API](evidencias/eventos.jsonl). A API recusou algumas requisições por causa do limite de 8.000 tokens por minuto da conta Free. Pelo que entendemos, o erro HTTP 413 (*Request too large*) aparece quando a estimativa da própria API para a requisição, que já conta o teto de conclusão, passa do limite, não importa quanto da cota já foi usado; já o HTTP 429 indica que a cota do minuto acabou. Percebemos também que a estimativa da API mudava entre tentativas do mesmo prompt, e perfis recusados acabaram aceitos numa nova tentativa.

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

Às 22:47 UTC, o perfil poquer-sem-especificacao foi aceito na tentativa 005, e os perfis que faltavam foram consultados sem novas recusas; na última retomada, às 22:52 UTC, não havia mais perfis pendentes. Não precisamos trocar a chave de API nem a conta da Groq. Os 12 perfis terminaram com HTTP 200 e `finish_reason = stop`, ou seja, nenhuma resposta veio cortada:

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

A contagem de `@Test` é da resposta original, antes de qualquer ajuste nosso. As tentativas recusadas não geraram suítes e ficaram só como registro.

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

Em 07/12/2026, transcrevemos as 12 respostas da LLM para as classes dos perfis. Depois comparamos cada suíte, linha a linha e ignorando espaços, com o `resposta.txt` da tentativa aceita, para ter certeza de que não tínhamos mudado nada sem querer. As únicas diferenças foram o nome da classe nas 12 suítes e o pacote em `academico-sem-codigo`. Seguindo a orientação do docente, primeiro registramos os erros que encontramos e só depois os corrigimos, para que os testes pudessem rodar.

**Regras que seguimos nas 12 suítes.**
- Não alteramos o código de produção e não excluímos nenhum teste.
- Nos erros de compilação e de integração, fizemos a menor alteração possível.
- Conferimos com a especificação cada teste que falhou. Quando o erro estava no oráculo, corrigimos o valor esperado de acordo com a especificação, e não com o valor que o código devolve.
- Marcamos cada alteração na suíte com um comentário `// AJUSTE` e explicamos no `registro.md` do perfil. A resposta original continua guardada em `evidencias/<perfil>/tentativas/NNN/resposta.txt`.

**Um problema na compilação.** Na primeira execução, o Maven mostrou `BUILD SUCCESS` mesmo com erros nas suítes, o que nos confundiu. Descobrimos que as classes em `target/` tinham sido compiladas pelo editor (o compilador Eclipse da extensão Java), que gera as classes com "Unresolved compilation problem" em vez de dar erro, e o Maven achou que elas já estavam atualizadas. Para resolver, apagamos `target/classes`, `target/test-classes` e `target/maven-status` e compilamos de novo com o `javac` do JDK 21.0.10 usado pelo Maven Wrapper. Os erros da tabela abaixo são os que esse `javac` mostrou.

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

Em `academico-sem-analise`, o Surefire conta 24 execuções porque o teste parametrizado `tabelaDecisao` roda uma vez para cada linha da tabela, enquanto a tabela da seção de reprodução conta só os 10 métodos `@Test`. Nas quatro suítes de aluguel, cinco dos seis oráculos errados aconteceram porque a LLM esqueceu o desconto por duração ou errou a faixa de diárias; o sexto foi um erro de conta. Como as condições que receberam o bloco **Especificação** também erraram (`aluguel-completa`, `aluguel-sem-codigo`), achamos que o problema foi de cálculo da LLM, e não de falta de informação. Voltamos a esses casos na discussão.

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

Na primeira medição, o tsDetect não reconheceu os testes de 11 suítes. Isso aconteceu porque a LLM agrupou os testes em classes internas `@Nested`, e o detector só analisa os métodos da classe principal. Por isso a medição deu erro (`NumberOfMethods = 0`; em `poquer-sem-codigo`, só 8 dos 21 métodos foram reconhecidos). Seguindo a orientação do docente, colocamos os grupos na classe principal, registramos o ajuste e medimos tudo de novo. Tomamos cuidado para não mudar os métodos, os oráculos nem a ordem: em cada grupo, tiramos só a anotação `@Nested`, a declaração da classe interna e a chave de fechamento, e deixamos um comentário `// AJUSTE` com o nome do grupo. Para conferir, comparamos as duas medições: testes no Surefire, linhas, ramos e mutantes ficaram iguais nos 12 perfis, o que mostra que o ajuste não mudou o comportamento das suítes. As contagens abaixo são das suítes já ajustadas.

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

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

**Visão geral.** A primeira coisa que notamos foi que a condição Sem análise gerou a menor suíte nas três funcionalidades (25, 15 e 13 métodos de teste) e foi a única que perdeu mutantes ou ramos em todas elas. Como a comparação principal do trabalho é Completa − Sem análise, olhamos primeiro para ela: a diferença foi positiva em ramos nas três funcionalidades (+6,3 pp no aluguel, +2,2 pp no pôquer e +4,5 pp no acadêmico). Em mutação, foi positiva no pôquer (+2,8 pp) e no acadêmico (+29,6 pp), mas ficou zerada no aluguel. Já as ablações de código e de especificação mudaram pouco os resultados. Isso não nos surpreendeu muito, porque a nossa análise repete as regras da especificação e as decisões do código; então, quando tiramos só um desses blocos, a informação continua no prompt por meio da análise. Também percebemos que a cobertura de linhas não ajudou a comparar as condições, porque ficou praticamente no máximo em todas (100% no aluguel e no pôquer e 22/23 no acadêmico). Por isso, nesta discussão nos baseamos principalmente no score de mutação e na cobertura de ramos.

![Score de mutação por condição nas três funcionalidades](docs/graficos/mutacao-por-condicao.svg)

*Figura 1 — Score de mutação (KILLED/total) por condição. A queda da condição Sem análise é pequena no aluguel e no pôquer e grande no acadêmico (63% contra 92,6% da Completa). Fonte: `evidencias/<perfil>/pit/mutations.xml`, `jacoco/jacoco.xml` e `tsdetect/summary.json`; gerado por [`docs/graficos/gerar_graficos.py`](docs/graficos/gerar_graficos.py). Os valores exatos estão nas tabelas de métricas e de test smells.*

![Mutantes sobreviventes e ramos não cobertos por condição](docs/graficos/lacunas-por-condicao.svg)

*Figura 2 — Lacunas de cada suíte em números absolutos. A condição Sem análise tem lacunas nas três funcionalidades; no aluguel, os 4 sobreviventes comuns às quatro condições são os limites que nenhuma suíte testou (linhas 68, 103, 110 e 114).*

**O que nem a condição Completa aproveitou.** Quando fomos ver quais mutantes sobreviveram, vimos que quase todos eram do mesmo tipo: todos menos um (o da linha 15 do pôquer, que é `RemoveConditional`) são `ConditionalsBoundary`, isto é, mutantes que mudam um limite, por exemplo trocando `<=` por `<`. O que mais nos chamou atenção é que esses limites estavam escritos na nossa análise, que foi enviada no prompt da condição Completa, e mesmo assim a LLM não criou casos exatamente neles. Pelo que observamos, mandar a análise ajuda a LLM a cobrir mais regras, mas não garante que cada valor-limite vire um caso de teste.

- **aluguel:** todas as quatro suítes cobriram as 54 linhas, mas só a Completa cobriu os 48 ramos. As outras deixaram de cobrir ramos nas condições compostas de fidelidade (linhas 83 e 87 do código, que tratam de cliente PRATA ou OURO com atraso anterior); a Sem análise e a Sem especificação perderam 3 ramos cada. Na mutação, as quatro suítes ficaram muito próximas, entre 35 e 36 mutantes mortos de 40. Quatro sobreviventes aparecem nas quatro suítes, e a Sem especificação tem mais um:
  - linha 68 (`numeroDiarias <= 14`): nenhuma suíte testou 14 diárias, mesmo com a nossa análise registrando o limite "14 e 15" (`ALU-DUR-03`);
  - linhas 110 e 114 (excedente `<= 100` e `<= 300`): nenhuma suíte testou um excedente de exatamente 100 ou 300 km, mesmo com a análise registrando "100 e 101" e "300 e 301" (`ALU-KM-02`, `ALU-KM-03`);
  - linha 103 (`quilometrosExcedentes <= 0`): consideramos esse mutante **equivalente**. Quando o excedente é zero, trocar `<=` por `<` faz o código entrar no ramo da tarifa de R$ 0,80, mas como ela é multiplicada por zero quilômetros o custo final é o mesmo. Por isso, nenhum teste conseguiria matar esse mutante;
  - linha 64 (`numeroDiarias <= 6`), só na Sem especificação: essa suíte não tem nenhum teste com exatamente 6 diárias, embora a análise registre o limite "6 e 7" entre os descontos de 5% e 10% (tabela de valores-limite, desconto por duração).

  Foi no aluguel que apareceram **6 dos 8 oráculos errados** (ver [Erros nas suítes geradas e ajustes](#erros-nas-suítes-geradas-e-ajustes)). Em cinco deles, a LLM esqueceu o desconto por duração ou colocou o número de diárias na faixa errada; o outro foi um erro de conta (5% de 756 calculado como 38,80). Como esses erros também aconteceram na Completa e na Sem código, que receberam a especificação, achamos que o problema não foi falta de informação no prompt. A LLM parece errar na hora de **calcular** o valor esperado quando precisa juntar vários componentes do preço. Sobre os smells, só a Completa e a Sem código tiveram `Magic Number Test` (25 e 21), e por motivos diferentes. A Completa chama o método de produção dentro da própria asserção, passando os números direto como argumentos (24 asserções no formato `assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 8, 1200, 2, ...))`). A Sem código guarda o resultado numa variável, mas escreve o valor esperado como número (`assertEquals(bd(684.00), total)`). Já a Sem especificação e a Sem análise escrevem o esperado como texto (`bd("718.20")`, `new BigDecimal("342.00")`), e o tsDetect não conta isso como número mágico. Vale dizer que as três linhas que usamos de exemplo são oráculos que nós corrigimos (marcados com `// AJUSTE`), mas a correção só trocou o valor e manteve o jeito como a LLM escreveu. Na nossa visão, essa diferença é mais de estilo de escrita do que de qualidade dos casos. Se fôssemos revisar essas suítes, acrescentaríamos casos com 14 e 15 diárias, com excedente de 100, 101, 300 e 301 km e com cliente PRATA/OURO com atraso anterior, e conferiríamos à mão cada valor esperado que combina mais de uma regra.

- **poquer:** foi a funcionalidade em que as condições ficaram mais parecidas. Completa, Sem código e Sem especificação chegaram a 45/45 linhas, 46/46 ramos e 36/36 mutantes. Só a Sem análise perdeu alguma coisa: ficou com 45/46 ramos e 1 mutante sobrevivente na linha 15 (`this.valores.size() != 5 || this.naipes.size() != 5`). Olhando a suíte, vimos que ela testa a lista de valores com tamanho errado, mas não testa a lista de naipes com tamanho errado quando a de valores está certa. Como o `||` faz curto-circuito, a segunda parte da condição nunca chega a ser verdadeira. Esse caso estava nas obrigações de cobertura da nossa análise caixa-branca (decisão composta do tamanho), e a Completa o cobre, enquanto a Sem análise não. Para nós, esse é o exemplo mais claro de efeito da análise no pôquer. Nos smells, as quatro suítes ficaram parecidas (de 14 a 17 ocorrências, quase todas `Lazy Test`); a Sem análise tem 3 `Assertion Roulette`, como em `listaNula`, que junta duas `assertThrows` sem mensagem dentro de um `assertAll`. No pôquer, os problemas que encontramos foram na montagem dos testes, e não nos oráculos: constantes de enum que não existem (`J`, `QUEEN`, `SETA`) e `List.of` com `null`. No caso das listas com `null`, a exceção acontecia antes do `assertThrows`, então o teste só passaria por acaso. Se fôssemos revisar essas suítes, acrescentaríamos o caso de naipes com tamanho inválido e conferiríamos se cada teste de exceção chega mesmo ao construtor de `Mao`.

- **academico:** foi aqui que a análise fez mais diferença. A Completa matou 25 dos 27 mutantes, e a Sem análise só 17 (**+29,6 pp**). Os 10 sobreviventes da Sem análise são todos de limite:
  - frequência 0 e 100 (linha 24);
  - média 3 (linhas 34 e 35);
  - frequência 75 (linha 37);
  - média 7 (linha 40);
  - média 5 e menor nota 3 (linha 44);
  - nota 0 e 10 (linha 52), os mesmos dois que sobrevivem na Completa.

  À primeira vista, a Sem análise parece a suíte mais completa, porque tem o maior número de execuções no Surefire (24). Mas, olhando o código, vimos que isso vem do teste parametrizado `tabelaDecisao`, que usa **a mesma nota nas três posições**. Com isso, a regra "média entre 5 e 7 com alguma nota abaixo de 3 → `REC`" nunca é testada de verdade: a linha `"5.5,80,REC"` tinha o oráculo errado e, depois que corrigimos, ela só repete a linha anterior. Ou seja, é um oráculo fraco que aumenta o número de testes sem ajudar a encontrar defeitos. O JaCoCo confirma isso: o único ramo que a Sem análise não cobre (21/22) é o da linha 44 em que a média é pelo menos 5 e a menor nota fica abaixo de 3. O único teste dela com nota abaixo de 3 e resultado `REC` (`2.9f, 5.5f, 6.0f`) tem média 4,8, então o `&&` nem chega a olhar a menor nota. Nas outras três suítes, os sobreviventes também são de limite. Só a Completa matou todos os mutantes de frequência e de média e deixou sobreviver apenas os dois da linha 52 (`nota < 0 || nota > 10`), porque não testou nota exatamente 0 ou 10, limites que estavam na nossa análise (tabela de valores-limite do domínio da nota). A Sem código também deixou passar os limites de frequência 0 e 100 (linha 24) e de média 7 (linha 40), com 5 sobreviventes no total; a Sem especificação deixou passar um dos limites de frequência (linha 24) e um da linha 44, com 4 no total. A única linha não coberta (22/23) é a linha 7, a declaração da classe `ConsolidacaoParcial`. O construtor padrão dela nunca é chamado porque o método é estático, então nenhuma suíte conseguiria cobrir essa linha sem instanciar a classe. Quanto aos smells, a Completa tem 8 `Assertion Roulette` e 4 `Eager Test`, porque junta várias verificações num mesmo método (por exemplo, `notaNulaDeveLancarNullPointerException` tem três `assertThrows`, uma para cada nota). Isso deixa mais difícil saber qual caso falhou. A Sem análise tem menos smells (20 contra 34), mas é a pior suíte da funcionalidade, o que mostra que ter menos smells não quer dizer ter uma suíte melhor. A Completa também teve um oráculo errado (`arredondamentoDeNotaAproximaFronteiraDeTres`, que esperava `APRN` com média 4,3). E na Sem código a LLM escreveu de propósito uma constante que não existe (`RECN`, com o comentário "intentional fail to verify test logic"), o que mostra que ela às vezes coloca código que não serve como teste. Se fôssemos revisar essas suítes, separaríamos as verificações em métodos próprios ou colocaríamos mensagens nelas, usaríamos notas diferentes na tabela parametrizada e acrescentaríamos casos com nota 0 e 10.

**Test smells em geral.** O `Lazy Test` aparece em quase todos os métodos das 12 suítes. Entendemos que isso acontece porque cada funcionalidade tem um único método de produção (`calcularCustoLocacao`, `classificar`, `consolidarParcialmente`), e o tsDetect marca como "preguiçosos" os testes que chamam o mesmo método. Por isso, achamos que nesse caso o smell vem do formato da API e não é um problema real das suítes. Os smells que consideramos mais relevantes são `Assertion Roulette` e `Eager Test` no acadêmico e `Magic Number Test` no aluguel. Outra coisa que vale registrar é que a LLM organizou 11 das 12 suítes em classes `@Nested`, que o tsDetect não analisa, e tivemos que colocar esses grupos na classe principal para conseguir medir os smells (ver [Test smells por perfil](#test-smells-por-perfil)). Isso nos mostrou que o jeito como a LLM organiza a suíte influencia quais ferramentas conseguem avaliá-la.

![Test smells por suíte, empilhados por tipo](docs/graficos/smells-por-suite.svg)

*Figura 3 — Ocorrências de test smells por suíte. `Magic Number Test` aparece só nas suítes Completa e Sem código do aluguel; `Assertion Roulette` e `Eager Test` concentram-se no acadêmico. Menos smells não significa suíte melhor: a Sem análise do acadêmico tem o menor total da funcionalidade e o pior score de mutação.*

**O que mudaríamos se fizéssemos o trabalho de novo.**
1. Na análise, escreveríamos cada valor-limite como uma lista de casos obrigatórios, com as entradas concretas (por exemplo, "14 diárias" ou "excedente de 100 km"), e não só como a fronteira entre duas classes. Pelos mutantes que sobreviveram, a LLM parece ignorar os limites quando eles são descritos de forma mais genérica.
2. Conferiríamos à mão todo valor esperado que depende de mais de uma regra, já que o aluguel teve 6 oráculos errados em 4 suítes.
3. Pediríamos uma verificação por método ou mensagens nas asserções, para diminuir o `Assertion Roulette`.
4. Nos testes parametrizados, verificaríamos se as linhas da tabela realmente testam a condição que o nome do teste promete.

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
| 08/12/2026 | Revisão crítica da discussão | Confirmou que o mutante da linha 103 do aluguel é tratado como equivalente, pediu uma revisão crítica do rascunho e depois pediu que os apontamentos fossem aplicados | Conferiu cada afirmação da discussão com os XML do PIT e do JaCoCo, o código de produção e as suítes. Corrigiu o que não batia com as evidências: os sobreviventes das suítes Sem código e Sem especificação do acadêmico, antes descritos como só os dois da linha 52; os dois sobreviventes da linha 52 que faltavam na lista da Sem análise; o quinto sobrevivente da Sem especificação do aluguel (linha 64, 6 diárias); a contagem de métodos da Sem análise do acadêmico (13, e não 10). Completou o texto com o ramo não coberto da linha 44 do acadêmico, o tipo do único sobrevivente que não é de limite e o aviso de que os exemplos de `Magic Number Test` são oráculos corrigidos | Seção [Discussão](#discussão); `evidencias/<perfil>/pit/`, `evidencias/<perfil>/jacoco/` |
| 08/12/2026 | Ajuste do tom do relatório | Pediu um tom mais estudantil no relatório | Reescreveu os parágrafos de texto corrido (reprodução, erros nas suítes, test smells, discussão e implicações) na primeira pessoa do plural e com frases mais simples. Não mudou números, evidências, conclusões, tabelas, títulos do modelo nem as instruções do docente | Este relatório |
| 08/12/2026 | Remoção da referência ao EvoSuite | Clonou o repositório da disciplina no GitLab e pediu que a IA verificasse se havia resultados do EvoSuite; decidiu remover a seção manualmente | Verificou que não há resultados do EvoSuite no repositório da disciplina e que o commit `0783a08` do docente (24/11/2026, "Remove referência ao EvoSuite e adiciona evidências de demonstração") retirou a comparação com o EvoSuite da atividade, mas não tinha sido incorporado a este repositório. Aplicou as mesmas alterações desse commit no `README.md` e no `.gitignore` e removeu a seção "Referência externa com EvoSuite" deste relatório, como no modelo atualizado | `README.md`; `.gitignore`; este relatório |

### Implicações para a interpretação dos resultados

O bloco **Análise** dos prompts é o material que nós produzimos, e usamos a comparação Completa − Sem análise para estimar o quanto ele contribuiu. Só que esse material foi revisado com ajuda de IA, então a comparação mede o efeito da nossa análise já com essa revisão, e não de uma análise feita sem nenhuma ajuda. Para ver o que cada parte fez, dá para comparar as transcrições dos nossos rascunhos, guardadas em [analises/rascunhos/](analises/rascunhos/), com as versões finais em `analises/`: nós escrevemos os rascunhos da caixa-preta, e a IA revisou, corrigiu e completou essas análises. Por isso, entendemos que a comparação Completa − Sem análise mede o efeito de uma análise feita em conjunto pelo grupo e pela IA.
