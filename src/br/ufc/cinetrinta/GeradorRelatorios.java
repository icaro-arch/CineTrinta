// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RF03 / RN03)
package br.ufc.cinetrinta.engajamento;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Relatorios: Ranking de popularidade em relação a views e avaliações, consumo por genero e financeiro
 */
public class GeradorRelatorios {

    /**
     * Relatorio mais assistidos
     */

    public List<Midia> gerarTop10MaisAssistidos(List<Midia> catalogoCompleto) {
        //Ordena-se em ordem decrescente quanto ao numero de visualizações, para desempate usa-se o metodo
        //thenComparing e o desempate prioriza a media das avaliações e em ultimo caso o titulo.

        if (catalogoCompleto == null || catalogoCompleto.isEmpty()) {
            return new ArrayList<>();
        }
        List<Midia> ordenadas = new ArrayList<>(catalogoCompleto);
        ordenadas.sort(
            Comparator.comparingInt(Midia::getTotalVisualizacoes).reversed()
                .thenComparing(Comparator.comparingDouble(Midia::getMediaAvaliacoes).reversed())
                .thenComparing(Midia::getTitulo, String.CASE_INSENSITIVE_ORDER)
        );
        return new ArrayList<>(ordenadas.subList(0, Math.min(10, ordenadas.size())));
    }

    public List<Midia> gerarTop10MaisBemAvaliados(List<Midia> catalogoCompleto) {
        //analogo ao de Mais Assistidos, desempata com visualizações e titulo, respectivamente
        if (catalogoCompleto == null || catalogoCompleto.isEmpty()) {
            return new ArrayList<>();
        }
        List<Midia> ordenadas = new ArrayList<>(catalogoCompleto);
        ordenadas.sort(
            Comparator.comparingDouble(Midia::getMediaAvaliacoes).reversed()
                .thenComparing(Comparator.comparingInt(Midia::getTotalVisualizacoes).reversed())
                .thenComparing(Midia::getTitulo, String.CASE_INSENSITIVE_ORDER)
        );
        return new ArrayList<>(ordenadas.subList(0, Math.min(10, ordenadas.size())));
    }

    /**
     * Relatorio de Consumo por Genero
     */

    //É interessante que o consumo por genero inclua o numero de visualizações para uma possivel adição de titulos
    //no catalogo
    public Map<Genero, Integer> gerarConsumoPorGenero(List<Midia> catalogoCompleto) {
        Map<Genero, Integer> mapa = new LinkedHashMap<>();
        //Criamos o mapa com todos os generos
        for (Genero g : Genero.values()) {
            mapa.put(g, 0);
        }
        //Evita a exceção de ponteiro nulo no for-each seguinte
        if (catalogoCompleto == null) {
            return mapa;
        }
        //utiliza-se o put para atualizar o contador de visualizações dentro do mapa
        for (Midia m : catalogoCompleto) {
            if (m != null && m.getGenero() != null) {
                Genero genero = m.getGenero();
                int visualizacoesAtuais = mapa.get(genero);
                int novasVisualizacoes = m.getTotalVisualizacoes();

                mapa.put(genero, visualizacoesAtuais + novasVisualizacoes);
            }
        }
        return mapa;
    }

    /**
     * Calcula os totais financeiros e a contagem por plano
     */

    // ResumoFinanceiro serve pra armazenar multiplas informações informações sem precisar criar uma classe so pra isso (record)

    public record ResumoFinanceiro(int totalContas, double faturamentoTotal,
                                   Map<TipoPlano, Integer> contasPorPlano) {
    }

    public ResumoFinanceiro calcularResumoFinanceiro(List<ContaAssinante> contasAtivas) {
        Map<TipoPlano, Integer> contagem = new HashMap<>();
        for (TipoPlano p : TipoPlano.values()) {
            contagem.put(p, 0);
        }
        int totalContas = 0;
        double faturamentoTotal = 0.0;

        if (contasAtivas != null) {
            for (ContaAssinante c : contasAtivas) {
                if (c != null && c.getPlano() != null) {
                    TipoPlano plano = c.getPlano();
                    contagem.put(plano, contagem.get(plano) + 1);
                    totalContas++;
                    faturamentoTotal += plano.getValorMensalidade();
                }
            }
        }
        return new ResumoFinanceiro(totalContas, faturamentoTotal, contagem);
    }

    /**
     *Relatório Financeiro
     */
    public String gerarRelatorioFinanceiro(List<ContaAssinante> contasAtivas) {
        ResumoFinanceiro resumo = calcularResumoFinanceiro(contasAtivas);

        StringBuilder construtorTexto = new StringBuilder();
        construtorTexto.append("=== RELATÓRIO FINANCEIRO CINETRINTA ===\n");
        construtorTexto.append(String.format("Total de contas ativas: %d\n\n", resumo.totalContas()));
        for (TipoPlano plano : TipoPlano.values()) {
            int qtd = resumo.contasPorPlano().getOrDefault(plano, 0);
            double subtotal = qtd * plano.getValorMensalidade();
            construtorTexto.append(String.format("- %-14s | Contas: %2d | Mensalidade: R$ %6.2f | Subtotal: R$ %8.2f\n",
                plano.getNome(), qtd, plano.getValorMensalidade(), subtotal
            ));
        }
        construtorTexto.append("------------------------------------------------------------\n");
        construtorTexto.append(String.format("FATURAMENTO MENSAL ESTIMADO: R$ %.2f", resumo.faturamentoTotal()));
        return construtorTexto.toString();
    }

}
