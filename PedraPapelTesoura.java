import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PedraPapelTesoura {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║    🎮  PEDRA-PAPEL-TESOURA COM APOSTAS   ║");
        System.out.println("║          Universidade Federal de Pelotas ║");
        System.out.println("╚══════════════════════════════════════════╝");

        int numJogadores = 0;
        while (numJogadores < 2 || numJogadores > 6) {
            System.out.print("\nQuantos jogadores? (2 a 6): ");
            try {
                numJogadores = Integer.parseInt(scanner.nextLine().trim());
                if (numJogadores < 2 || numJogadores > 6) {
                    System.out.println("Por favor, informe entre 2 e 6 jogadores.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida.");
            }
        }

        List<Jogador> jogadores = new ArrayList<>();
        for (int i = 1; i <= numJogadores; i++) {
            System.out.printf("Nome do Jogador %d: ", i);
            String nome = scanner.nextLine().trim();
            if (nome.isEmpty()) nome = "Jogador " + i;
            jogadores.add(new Jogador(nome));
        }

        Jogo jogo = new Jogo(jogadores, scanner);
        jogo.iniciar();

        scanner.close();
    }
}