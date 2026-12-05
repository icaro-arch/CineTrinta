// Responsável pelo código e apresentação: Davi Osugi Alencar Ferreira Gomes (RF01)
package br.ufc.cinetrinta.catalogo;

/**
 * Representa as classificações indicativas do catálogo.
 */
public enum ClassificacaoIndicativa {

    LIVRE("L", 0),
    DEZ_ANOS("10+", 10),
    DOZE_ANOS("12+", 12),
    QUATORZE_ANOS("14+", 14),
    DEZESSEIS_ANOS("16+", 16),
    DEZOITO_ANOS("18+", 18);

    // Os atributos não devem ser alterados.
    private final int idadeMinima;
    private final String rotulo;

    // Cada constante do enum recebe seus valores pelo construtor.
    private ClassificacaoIndicativa(String rotulo, int idadeMinima) {
        this.rotulo = rotulo;
        this.idadeMinima = idadeMinima;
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
