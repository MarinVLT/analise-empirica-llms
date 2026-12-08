# Registro de execução

- Perfil: aluguel-sem-codigo
- Consulta e tentativas: [001](tentativas/001/metadados.json). A suíte veio da tentativa 001; as anteriores foram recusadas pela API (ver o relatório, seção de reprodução).
- Estado final da geração: `ok`, `finish_reason = stop` (ver [resumo](../resumo.json)).
- Ocorrências e decisões do grupo: o grupo transcreveu a resposta de `tentativas/001/resposta.txt` para `SuiteSemCodigo.java` em 07/12/2026. A conferência linha a linha com a resposta bruta mostrou que a transcrição é fiel, exceto pelos ajustes de integração listados abaixo. Seguindo orientação do docente, os erros encontrados foram registrados e depois corrigidos para que os testes rodassem. A mesma política foi aplicada às 12 suítes: o código de produção não foi alterado; cada ajuste está marcado na suíte com um comentário `// AJUSTE`; e os oráculos foram corrigidos pela especificação, nunca pelo valor que o código devolve. Após os ajustes, `mvnw -Paluguel-sem-codigo test` executou 27 testes, sem falhas, erros ou ignorados, e nenhum teste foi excluído.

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


Nenhum: todos os arquivos da tabela foram gerados e copiados. Comando: `./mvnw -Paluguel-sem-codigo,medir,tsdetect -Dpython.executable=python verify` (BUILD SUCCESS).

## Histórico de ajustes

Resposta original preservada em [`tentativas/001/resposta.txt`](tentativas/001/resposta.txt). Neste perfil: 3 ajuste(s), dos quais 1 de oráculo.

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Classe da suíte | `class CalculadoraCustoLocacaoTest` | `class SuiteSemCodigo` | Integração: nome da classe do perfil (`src/test/java/br/com/aluguelcarros/SuiteSemCodigo.java`). |
| `Fidelidade.ouroQuatroDiariasNaoRecebeFidelidade` | Esperado `720.00`; o comentário da IA afirma "desconto 0% (4 dias)" | Esperado `684.00` | Oráculo: 4 diárias estão na faixa 3–6 → 5%. 4 × 180 = 720 → 684. A ausência de fidelidade OURO com 4 diárias está correta (`ALU-DUR`, `ALU-FID`). |
| Classes internas `@Nested` (7 grupos) | Testes agrupados em classes `@Nested` | Grupos colocados na classe principal: removidos a anotação, a declaração da classe interna e a chave de fechamento; o nome do grupo ficou num comentário `// AJUSTE` | Integração com o tsDetect, que não reconhece métodos em classes `@Nested` (na primeira medição, `NumberOfMethods` = 0 e a medição falhou). Feito com orientação do docente. Métodos e oráculos inalterados; testes, cobertura e mutação idênticos antes e depois. |
