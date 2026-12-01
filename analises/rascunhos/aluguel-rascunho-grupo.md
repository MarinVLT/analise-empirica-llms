# Critérios de teste — aluguel

> Orientação: As linhas preenchidas usam um pedido fictício e servem para testar a montagem dos prompts. Substituam todas essas linhas pela análise da funcionalidade deste arquivo antes de preparar o plano oficial. Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem as faixas de diárias, quilometragem e atraso e as regras de fidelidade.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Diárias | Inválida: diárias negativas | Número de diárias negativo |
| Quilometragem e horas | Inválida: não inteiros e negativos | Quilometragem e horas não inteiros e negativos |
| Quilometragem e horas | Inválida: não inteiros | Quilometragem e horas não inteiros |
| Quilometragem e horas | Inválida: negativos | Quilometragem e horas negativos |
| Categoria, nível ou seguro | Inválida: nulo | Categoria, nível ou seguro nulo geram NullPointerException |
| Diárias, quilometragem e atraso | Inválida: negativo | Diárias, quilometragem e atraso negativos geram IllegalArgumentException |
| Categoria do veículo | ECONOMICO | Diária de 120 |
| Categoria do veículo | INTERMEDIARIO | Diária de 180 |
| Categoria do veículo | SUV | Diária de 280 |
| Desconto sobre as diárias brutas | 1–2 dias | 0% |
| Desconto sobre as diárias brutas | 3–6 dias | 5% |
| Desconto sobre as diárias brutas | 7–14 dias | 10% |
| Desconto sobre as diárias brutas | 15 ou mais | 15% |
| Nível do cliente (sobre as diárias após desconto) | PRATA | Se diárias >= 7 → 5% × (diárias − desconto no bruto) |
| Nível do cliente (sobre as diárias após desconto) | OURO | Se diárias >= 5 → 10 × (diárias − desconto no bruto) |
| Nível do cliente (sobre as diárias após desconto) | COMUM | Não tem |
| Quilometragem | Franquia | 100 km por diária; acima disso é cobrado |
| Tipo de seguro | SEM_SEGURO, BASICO, COMPLETO | Tipos de seguro |

Resultado: total = (diárias − descontos) + km excedente + seguro + atraso. Retorna um BigDecimal com 2 casas decimais arredondadas para cima.

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| PENDENTE | PENDENTE | PENDENTE |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| PENDENTE | PENDENTE | PENDENTE |

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| PENDENTE | PENDENTE | PENDENTE |
