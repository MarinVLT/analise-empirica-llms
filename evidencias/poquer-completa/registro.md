# Registro de execução

- Perfil: poquer-completa
- Consulta e tentativas: [001](tentativas/001/metadados.json), [002](tentativas/002/metadados.json), [003](tentativas/003/metadados.json), [004](tentativas/004/metadados.json). A suíte veio da tentativa 004; as anteriores foram recusadas pela API (ver o relatório, seção de reprodução).
- Estado final da geração: `ok`, `finish_reason = stop` (ver [resumo](../resumo.json)).
- Ocorrências e decisões do grupo: o grupo transcreveu a resposta de `tentativas/004/resposta.txt` para `SuiteCompleta.java` em 07/12/2026. A conferência linha a linha com a resposta bruta mostrou que a transcrição é fiel, exceto pelos ajustes de integração listados abaixo. Seguindo orientação do docente, os erros encontrados foram registrados e depois corrigidos para que os testes rodassem. A mesma política foi aplicada às 12 suítes: o código de produção não foi alterado; cada ajuste está marcado na suíte com um comentário `// AJUSTE`; e os oráculos foram corrigidos pela especificação, nunca pelo valor que o código devolve. Após os ajustes, `mvnw -Ppoquer-completa test` executou 22 testes, sem falhas, erros ou ignorados, e nenhum teste foi excluído.

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/NNN/` |
| Saída da execução Maven | `execucao.log` |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` e `tsdetect/summary.json` |


Nenhum: todos os arquivos da tabela foram gerados e copiados. Comando: `./mvnw -Ppoquer-completa,medir,tsdetect -Dpython.executable=python verify` (BUILD SUCCESS).

## Histórico de ajustes

Resposta original preservada em [`tentativas/004/resposta.txt`](tentativas/004/resposta.txt). Neste perfil: 7 ajuste(s), dos quais 0 de oráculo.

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Classe da suíte | `class MaoTest` | `class SuiteCompleta` | Integração: nome da classe do perfil (`src/test/java/br/com/poquer/SuiteCompleta.java`). |
| `doisPares` | Primeira atribuição com `ValorCarta.SES` (inexistente), seguida de reatribuição pela própria IA com `SETE` | `SES` trocado por `SETE` na primeira atribuição | Compilação: constante inexistente. Usado o valor que a própria IA escolheu na linha seguinte; o resultado do teste não muda. |
| `cartaAlta` | Primeira atribuição com `ValorCarta.J` (inexistente), reatribuída pela IA com `VALETE` | `J` trocado por `VALETE` | Compilação: constante inexistente; mesmo critério acima. |
| `passagemReiAsNaoSequencia` | Primeira atribuição com `J`, `QUEEN` e `KING` (inexistentes), reatribuída pela IA com `VALETE`, `DAMA` e `REI` | Trocados por `VALETE`, `DAMA` e `REI` | Compilação: constantes inexistentes; mesmo critério acima. |
| `ConstrutorValidacoes.elementoNuloEmValores` | Lista montada com `List.of(..., null, ...)` | `List.of` trocado por `Arrays.asList` | Integração: `List.of` lança `NullPointerException` ao montar a lista, fora do `assertThrows`, e o teste terminava com erro sem chegar ao construtor de `Mao`. Com `Arrays.asList`, o teste verifica o que a IA pretendia (`POQ-E1`). |
| `ConstrutorValidacoes.elementoNuloEmNaipes` | Idem, na lista de naipes | `List.of` trocado por `Arrays.asList` | Integração: mesmo motivo do item anterior. |
| Classes internas `@Nested` (2 grupos) | Testes agrupados em classes `@Nested` | Grupos colocados na classe principal: removidos a anotação, a declaração da classe interna e a chave de fechamento; o nome do grupo ficou num comentário `// AJUSTE` | Integração com o tsDetect, que não reconhece métodos em classes `@Nested` (na primeira medição, `NumberOfMethods` = 0 e a medição falhou). Feito com orientação do docente. Métodos e oráculos inalterados; testes, cobertura e mutação idênticos antes e depois. |
