# Rascunho do grupo — caixa-branca do pôquer

Rascunho elaborado pelo grupo em 01/12/2026 na forma de comentários sobre uma cópia do código de produção (`Mao.java`, sem o Javadoc). O código de produção não foi alterado. A versão final da análise, completada com apoio de IA, está em `analises/poquer.md`.

```java

package br.com.poquer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Mao {
    private final List<ValorCarta> valores;
    private final List<Naipe> naipes;

    public Mao(List<ValorCarta> valores, List<Naipe> naipes) {
        this.valores = List.copyOf(valores);
        this.naipes = List.copyOf(naipes);
        //VERIFICAR SE A MÃO POSSUI CINCO CARTAS DISTINTAS
        if (this.valores.size() != 5 || this.naipes.size() != 5) {
            throw new IllegalArgumentException("Uma mão deve conter cinco valores e cinco naipes");
        }

        Set<Map.Entry<ValorCarta, Naipe>> cartasDistintas = new HashSet<>();
        for (int indice = 0; indice < this.valores.size(); indice++) {
            // Adiciona a carta (valor, naipe) ao conjunto de cartas distintas
            // Se a carta já estiver presente, o método add retornará false, indicando que há cartas duplicadas
            if (!cartasDistintas.add(Map.entry(this.valores.get(indice), this.naipes.get(indice)))) {
                throw new IllegalArgumentException("Uma mão deve conter cinco cartas distintas");
            }
        }
    }

    public ClassificacaoMao classificar() {
        // Ordena os valores das cartas e verifica se há uma sequência
        List<Integer> valoresOrdenados = valores.stream()
                .map(ValorCarta::numero).distinct().sorted().toList();
        // Verifica se a sequência é uma sequência alta com Ás (10, J, Q, K, A)
        boolean sequenciaAltaComAs = valoresOrdenados.equals(List.of(1, 10, 11, 12, 13));
        // Verifica se há uma sequência normal (diferença de 4 entre o maior e o menor valor)
        boolean sequencia = sequenciaAltaComAs
                || (valoresOrdenados.size() == 5 && valoresOrdenados.get(4) - valoresOrdenados.get(0) == 4);
        // Verifica se todas as cartas têm o mesmo naipe
        boolean mesmoNaipe = naipes.stream().allMatch(naipe -> naipe == naipes.get(0));

        int[] frequencias = new int[14];
        // Conta a frequência de cada valor de carta
        for (ValorCarta valor : valores) {
            frequencias[valor.numero()]++;
        }
        int pares = 0;
        int maiorFrequencia = 0;
        // Verifica a frequência de cada valor de carta para determinar pares, trincas, quadras, etc.
        for (int frequencia : frequencias) {
            // Se a frequência for 2, incrementa o contador de pares
            if (frequencia == 2) {
                pares++;
            }
            // Atualiza a maior frequência encontrada até agora
            maiorFrequencia = Math.max(maiorFrequencia, frequencia);
        }

        // Classifica a mão com base nas condições verificadas
        if (mesmoNaipe && sequenciaAltaComAs) {
            // Se todas as cartas têm o mesmo naipe e formam uma sequência alta (10, J, Q, K, A), é uma sequência real do mesmo naipe
            return ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE;
        }
        if (mesmoNaipe && sequencia) {
            // Se todas as cartas têm o mesmo naipe e formam uma sequência, é uma sequência do mesmo naipe
            return ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE;
        }
        // Se a maior frequência encontrada for 4, significa que há uma quadra
        if (maiorFrequencia == 4) {
            return ClassificacaoMao.QUADRA;
        }
        // Se a maior frequência encontrada for 3 e houver um par, significa que há uma trinca e um par
        if (maiorFrequencia == 3 && pares == 1) {
            return ClassificacaoMao.TRINCA_E_PAR;
        }
        // Se todas as cartas têm o mesmo naipe, é uma mão com cinco cartas do mesmo naipe
        if (mesmoNaipe) {
            return ClassificacaoMao.CINCO_DO_MESMO_NAIPE;
        }// Se as cartas formam uma sequência, é uma mão com cinco cartas em sequência
        if (sequencia) {
            return ClassificacaoMao.SEQUENCIA;
        }// Se a maior frequência encontrada for 3, significa que há uma trinca
        if (maiorFrequencia == 3) {
            return ClassificacaoMao.TRINCA;
        }// Se houver dois pares, é uma mão com dois pares
        if (pares == 2) {
            return ClassificacaoMao.DOIS_PARES;
        }// Se houver um par, é uma mão com um par
        if (pares == 1) {
            return ClassificacaoMao.UM_PAR;
        }// Se nenhuma das condições acima for atendida, é uma mão com carta alta
        return ClassificacaoMao.CARTA_ALTA;
    }
}
```
