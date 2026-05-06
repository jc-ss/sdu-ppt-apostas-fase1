public enum Jogada {
    PEDRA,
    PAPEL,
    TESOURA;

    public boolean vence(Jogada outra) {
        if (this == PEDRA && outra == TESOURA) return true;
        if (this == PAPEL && outra == PEDRA) return true;
        if (this == TESOURA && outra == PAPEL) return true;
        return false;
    }

    public static Jogada fromInt(int valor) {
        switch (valor) {
            case 1: return PEDRA;
            case 2: return PAPEL;
            case 3: return TESOURA;
            default: throw new IllegalArgumentException("Valor inválido");
        }
    }
}
