import java.util.List;

public class Formatador {

    public static String formatarJogada(Jogada j) {
        switch (j) {
            case PEDRA: return "Pedra ✊";
            case PAPEL: return "Papel ✋";
            case TESOURA: return "Tesoura ✌";
            default: return "";
        }
    }

    public static String formatarJogador(Jogador j) {
        return j.getNome() + " tem agora " + j.getSaldo() + " fichas";
    }

    public static String formatarListaVencedores(List<Jogador> j) {
    if (j == null || j.isEmpty()) {
        return "Nenhum jogador nesta rodada.";
    }
    
    StringBuilder sb = new StringBuilder();
    sb.append("Lista de jogadores que venceram essa rodada:\n");
    
    for (int i = 0; i < j.size(); i++) {
        sb.append(i + 1).append(". ").append(j.get(i).getNome());
        if (i < j.size() - 1) {
            sb.append("\n");
        }
    }
    
    return sb.toString();
    }
}