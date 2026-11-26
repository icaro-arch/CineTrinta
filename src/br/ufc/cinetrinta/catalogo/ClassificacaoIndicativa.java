// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Enumeração das faixas de classificação etária (idade mínima recomendada).
 * Importante para a validação da Regra de Negócio RN02 (Perfil Kids <= 12 anos).
 */
public enum ClassificacaoIndicativa {
    LIVRE(0, "L"),
    DEZ_ANOS(10, "10+"),
    DOZE_ANOS(12, "12+"),
    QUATORZE_ANOS(14, "14+"),
    DEZESSEIS_ANOS(16, "16+"),
    DEZOITO_ANOS(18, "18+");

    private final int idadeMinima;
    private final String rotulo;

    ClassificacaoIndicativa(int idadeMinima, String rotulo) {
        this.idadeMinima = idadeMinima;
        this.rotulo = rotulo;
    }

    public int getIdadeMinima() {
        return idadeMinima;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
