// Responsável pelo código e apresentação: Gustavo Nicolas Teixeira Pinheiro (RF03 / RN03)
package br.ufc.cinetrinta.engajamento;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import br.ufc.cinetrinta.catalogo.Genero;
import br.ufc.cinetrinta.catalogo.Midia;
import br.ufc.cinetrinta.usuarios.ContaAssinante;
import br.ufc.cinetrinta.usuarios.TipoPlano;

/**
 * Classe responsável pela geração dos relatórios gerenciais, rankings de audiência
 * e métricas financeiras da plataforma (RF03).
 */
public class GeradorRelatorios {

    /**
     * 1. Ranking Top 10 Títulos Mais Assistidos / Mais Bem Avaliados.
     */
    public List<Midia> gerarTop10MaisAssistidos(List<Midia> catalogoCompleto) {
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

    /**
     * 2. Relatório de Consumo Agrupado por Gênero.
     */
    public Map<Genero, Integer> gerarConsumoPorGenero(List<Midia> catalogoCompleto) {
        Map<Genero, Integer> mapa = new LinkedHashMap<>();
        for (Genero g : Genero.values()) {
            mapa.put(g, 0);
        }
        if (catalogoCompleto == null) {
            return mapa;
        }
        for (Midia m : catalogoCompleto) {
            if (m != null && m.getGenero() != null) {
                mapa.merge(m.getGenero(), m.getTotalVisualizacoes(), Integer::sum);
            }
        }
        return mapa;
    }

    /**
     * Calcula os totais financeiros e a contagem por plano sem duplicar lógica na interface.
     */
    public ResumoFinanceiro calcularResumoFinanceiro(List<ContaAssinante> contasAtivas) {
        Map<TipoPlano, Integer> contagem = new EnumMap<>(TipoPlano.class);
        for (TipoPlano p : TipoPlano.values()) {
            contagem.put(p, 0);
        }
        int totalContas = 0;
        double faturamentoTotal = 0.0;

        if (contasAtivas != null) {
            for (ContaAssinante c : contasAtivas) {
                if (c != null && c.getPlano() != null) {
                    contagem.merge(c.getPlano(), 1, Integer::sum);
                    totalContas++;
                    faturamentoTotal += c.getPlano().getValorMensalidade();
                }
            }
        }
        return new ResumoFinanceiro(totalContas, faturamentoTotal, contagem);
    }

    /**
     * 3. Relatório Financeiro de Assinaturas Ativas e Faturamento Mensal Estimado.
     */
    public String gerarRelatorioFinanceiro(List<ContaAssinante> contasAtivas) {
        ResumoFinanceiro resumo = calcularResumoFinanceiro(contasAtivas);

        StringBuilder construtorTexto = new StringBuilder();
        construtorTexto.append("=== RELATÓRIO FINANCEIRO CINETRINTA ===\n");
        construtorTexto.append(String.format(Locale.US, "Total de contas ativas: %d\n\n", resumo.totalContas()));
        for (TipoPlano plano : TipoPlano.values()) {
            int qtd = resumo.contasPorPlano().getOrDefault(plano, 0);
            double subtotal = qtd * plano.getValorMensalidade();
            construtorTexto.append(String.format(
                Locale.US,
                "- %-14s | Contas: %2d | Mensalidade: R$ %6.2f | Subtotal: R$ %8.2f\n",
                plano.getNome(), qtd, plano.getValorMensalidade(), subtotal
            ));
        }
        construtorTexto.append("------------------------------------------------------------\n");
        construtorTexto.append(String.format(Locale.US, "FATURAMENTO MENSAL ESTIMADO: R$ %.2f", resumo.faturamentoTotal()));
        return construtorTexto.toString();
    }

    public record ResumoFinanceiro(int totalContas, double faturamentoTotal, Map<TipoPlano, Integer> contasPorPlano) {
    }
}
