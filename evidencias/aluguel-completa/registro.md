# Registro de execução

- Perfil: aluguel-completa
- Consulta e tentativas: [001](tentativas/001/metadados.json). A suíte veio da tentativa 001; as anteriores foram recusadas pela API (ver o relatório, seção de reprodução).
- Estado final da geração: `ok`, `finish_reason = stop` (ver [resumo](../resumo.json)).
- Ocorrências e decisões do grupo: o grupo transcreveu a resposta de `tentativas/001/resposta.txt` para `SuiteCompleta.java` em 07/12/2026. A conferência linha a linha com a resposta bruta mostrou que a transcrição é fiel, exceto pelos ajustes de integração listados abaixo. Seguindo orientação do docente, os erros encontrados foram registrados e depois corrigidos para que os testes rodassem. A mesma política foi aplicada às 12 suítes: o código de produção não foi alterado; cada ajuste está marcado na suíte com um comentário `// AJUSTE`; e os oráculos foram corrigidos pela especificação, nunca pelo valor que o código devolve. Após os ajustes, `mvnw -Paluguel-completa test` executou 31 testes, sem falhas, erros ou ignorados, e nenhum teste foi excluído.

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


PENDENTE: `execucao.log`, `surefire/`, `jacoco/`, `pit/` e `tsdetect/` ainda não foram gerados. A medição (`-Paluguel-completa,medir,tsdetect verify`) ainda não foi executada.

## Histórico de ajustes

Resposta original preservada em [`tentativas/001/resposta.txt`](tentativas/001/resposta.txt). Neste perfil: 4 ajuste(s), dos quais 2 de oráculo.

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| Classe da suíte | `class CalculadoraCustoLocacaoTest` | `class SuiteCompleta` | Integração: nome da classe do perfil (`src/test/java/br/com/aluguelcarros/SuiteCompleta.java`). |
| `verificaEscalaDoResultado` | `assertEquals(RoundingMode.HALF_UP, total.round(new java.math.MathContext(0, RoundingMode.HALF_UP)).roundingMode());` | Asserção removida; o método mantém `assertEquals(2, total.scale())` | Compilação: `BigDecimal` não tem o método `roundingMode()`. A asserção não tem equivalente válido (`MathContext(0)` é precisão ilimitada), então foi removida. |
| `fidelidadePrataSemDireitoPorDiariasInsuficientes` | Esperado `342.00` (ECONOMICO, PRATA, 6 diárias); o comentário da IA usa 360 como valor bruto | Esperado `684.00` | Oráculo: 6 × R$ 120 = R$ 720; 3–6 diárias → 5% → R$ 684; PRATA só tem fidelidade a partir de 7 diárias (`ALU-DUR`, `ALU-FID`). |
| `seguroCompleto` | Esperado `675.00` (INTERMEDIARIO, 3 diárias, COMPLETO) | Esperado `648.00` | Oráculo: a IA esqueceu o desconto por duração. 3 × 180 = 540; 3 diárias → 5% → 513; seguro 3 × 45 = 135; total 648 (`ALU-DUR`, `ALU-SEG`). |
