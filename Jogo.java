import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Scanner;

public class Jogo {
    private List<Jogador> jogadores;
    private Mesa mesa;
    private Scanner scanner;
    private boolean jogoEncerrado;

    public Jogo (List<Jogador> jogadores, Scanner scanner) {
        this.jogadores = jogadores;
        this.scanner = scanner;
        this.jogoEncerrado = false;
        this.mesa = new Mesa(jogadores.size()*5);
    }

    public void iniciar() {
        System.out.printf("\nO jogo contará com %d jogadores e a mesa começará com %d fichas.\n", jogadores.size(), mesa.getSaldo());
        int rodadaAtual = 1;
        while (!jogoEncerrado){
            executarRodada(rodadaAtual);
            rodadaAtual++;
        }
        
    }

    public void executarRodada(int numeroRodada){
        List<Jogador> jogadoresAtivos = new ArrayList<>();
        for (Jogador j : jogadores) {
            System.out.printf("Jogador %s tem %d fichas.\n", j.getNome(), j.getSaldo());
            j.resetarRodada();
            if (j.getSaldo() == 0) {
                System.out.printf("Jogador %s está sem fichas e não pode apostar nesta rodada.\n", j.getNome());
            }
            else {
                jogadoresAtivos.add(j);
            }
        }
        for (Jogador j : jogadoresAtivos) {
            System.out.printf("\nJogador %s vai apostar: ", j.getNome());
            j.realizarAposta(Integer.parseInt(scanner.nextLine()));                System.out.printf("%s\n", Formatador.formatarJogador(j));
        }
        Set<Jogada> jogadasDaRodada = new HashSet<>();
        for (Jogador j : jogadoresAtivos) {
            System.out.printf("\nJogador %s, escolha sua jogada: 1 - Pedra, 2 - Papel, 3 - Tesoura\n", j.getNome());
            j.setJogadaAtual(Jogada.fromInt(Integer.parseInt((scanner.nextLine()))));
            System.out.printf("O jogador %s escolheu: %s\n", j.getNome(), Formatador.formatarJogada(j.getJogadaAtual()));
            jogadasDaRodada.add(j.getJogadaAtual());
        }
        System.out.printf("Jogadas da rodada: %s\n", jogadasDaRodada);
        int quantidade = jogadasDaRodada.size();
        if (quantidade == 1 || quantidade == 3){
            System.out.printf("Empate! Ninguém ganha ou perde fichas nesta rodada.\n");
        }
        else{
            Jogada j1 = null, j2 = null, jogadaVencedora = null;
            List<Jogador> jogadoresVencedores = new ArrayList<>();
            for (Jogada j : jogadasDaRodada){
                if (j1 == null) j1 = j;
                else j2 = j;
            }
            if(j1.vence(j2)){
                jogadaVencedora = j1;
            }
            else{
                jogadaVencedora = j2;
            }
            System.out.printf("A jogada vencedora é: %s\n", Formatador.formatarJogada(jogadaVencedora));
            for (Jogador j : jogadoresAtivos) {
                if (j.getJogadaAtual() == jogadaVencedora){
                    jogadoresVencedores.add(j);
                }
            }
            System.out.printf("\n%s\n", Formatador.formatarListaVencedores(jogadoresVencedores));
        }
        jogoEncerrado = true;
    }
}



















































/* import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Jogo {
    private List<Jogador> jogadores;
    private Mesa mesa;
    private Scanner scanner;
    private boolean jogoEncerrado;
    private final int LIMITE_EMPATES = 5;

    public Jogo(List<Jogador> jogadores, Scanner scanner) {
        this.jogadores = jogadores;
        this.scanner = scanner;
        this.jogoEncerrado = false;
        int totalFichas = jogadores.size() * 10;
        // arredondamento favorece o jogador: mesa recebe ceil(50%)
        int saldoMesa = (int) Math.ceil(totalFichas / 2.0);
        this.mesa = new Mesa(saldoMesa);
    }

    public void iniciar() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║    🎮  PEDRA-PAPEL-TESOURA COM APOSTAS   ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.printf("  Jogadores: %d  |  Mesa inicial: %d fichas%n",
                jogadores.size(), mesa.getSaldo());
        System.out.println("══════════════════════════════════════════════");

        int rodada = 1;
        while (!jogoEncerrado) {
            System.out.println("\n\n>>> RODADA " + rodada + " <<<");
            executarRodada(rodada);
            rodada++;

            if (contarJogadoresComSaldo() <= 1) {
                jogoEncerrado = true;
            }
        }

        declararCampeaoFinal();
    }

    private void executarRodada(int numeroRodada) {
        // Reinicia estado de todos os jogadores
        for (Jogador j : jogadores) {
            j.resetarRodada();
        }

        imprimirStatusMesa();

        // Apenas jogadores com saldo participam
        List<Jogador> ativos = new ArrayList<>();
        for (Jogador j : jogadores) {
            if (j.getSaldo() > 0) ativos.add(j);
        }

        if (ativos.size() < 2) {
            jogoEncerrado = true;
            return;
        }

        // --- APOSTAS INICIAIS OBRIGATÓRIAS ---
        System.out.println("\n--- Fase de Apostas (ocultas) ---");
        for (Jogador j : ativos) {
            solicitarAposta(j, 1);
        }

        // --- COLETA DE JOGADAS ---
        coletarJogadasOcultas(ativos);

        // --- REVELAÇÃO ---
        System.out.println("\n--- Revelação das Jogadas ---");
        for (Jogador j : ativos) {
            System.out.printf("  %-12s jogou: %s%n", j.getNome(), j.getJogadaAtual());
        }

        // --- DETERMINAÇÃO DO POTE ---
        int pote = 0;
        for (Jogador j : ativos) {
            pote += j.getApostaRodadaAtual();
        }

        // --- LOOP DE RESOLUÇÃO (com possibilidade de empates) ---
        int empates = 0;
        while (true) {
            List<Jogador> vencedores = determinarVencedores(ativos);

            if (vencedores.isEmpty()) {
                // EMPATE
                empates++;
                System.out.printf("%n⚠️  Empate #%d! Pote congelado: %d fichas.%n", empates, pote);

                if (empates >= LIMITE_EMPATES) {
                    System.out.println("🚫 Limite de empates atingido! Encerrando rodada...");
                    aplicarPenalidadeLimiteEmpates(ativos, pote);
                    break;
                }

                // Sub-rodada de desempate
                pote = executarSubRodadaDesempate(ativos, pote);

                if (jogoEncerrado) break;

                // Verifica se sobrou apenas 1 ativo (vitória por desistência)
                List<Jogador> aindaAtivos = new ArrayList<>();
                for (Jogador j : ativos) {
                    if (j.isAtivoNaRodada()) aindaAtivos.add(j);
                }
                if (aindaAtivos.size() == 1) {
                    System.out.printf("%n🏆 %s vence por desistência dos outros!%n", aindaAtivos.get(0).getNome());
                    distribuirPremio(ativos, aindaAtivos, pote);
                    break;
                } else if (aindaAtivos.isEmpty()) {
                    // Todos desistiram — não deve acontecer, mas tratamos
                    System.out.println("Todos desistiram. Nenhum vencedor nesta rodada.");
                    break;
                }
                ativos = aindaAtivos;

                // Coleta novas jogadas
                coletarJogadasOcultas(ativos);
                System.out.println("\n--- Revelação das Jogadas (Desempate) ---");
                for (Jogador j : ativos) {
                    System.out.printf("  %-12s jogou: %s%n", j.getNome(), j.getJogadaAtual());
                }

            } else {
                // HÁ VENCEDOR(ES)
                System.out.print("\n🏆 Vencedor(es): ");
                for (int i = 0; i < vencedores.size(); i++) {
                    System.out.print(vencedores.get(i).getNome());
                    if (i < vencedores.size() - 1) System.out.print(", ");
                }
                System.out.println();
                distribuirPremio(ativos, vencedores, pote);
                break;
            }
        }
    }

    private void imprimirStatusMesa() {
        System.out.println("\n┌────────────────────────────────────────────┐");
        System.out.println("│               STATUS DOS JOGADORES          │");
        System.out.println("├────────────────────────────────────────────┤");
        for (Jogador j : jogadores) {
            System.out.printf("│  %-12s  %2d ficha(s)%n", j.getNome() + ":", j.getSaldo());
        }
        System.out.printf("│  %-12s  %2d ficha(s)%n", "Mesa:", mesa.getSaldo());
        System.out.println("└────────────────────────────────────────────┘");
    }

    private int solicitarAposta(Jogador j, int apostaMinima) {
        System.out.printf("%n  Vez de %s apostar (saldo: %d, mínimo: %d fichas)%n",
                j.getNome(), j.getSaldo(), apostaMinima);

        if (j.getSaldo() == 0) {
            System.out.printf("  %s não tem fichas — All-In com 0 fichas.%n", j.getNome());
            return 0;
        }

        if (j.getSaldo() < apostaMinima) {
            System.out.printf("  %s vai de All-In com %d ficha(s)!%n", j.getNome(), j.getSaldo());
            int aposta = j.getSaldo();
            j.realizarAposta(aposta);
            return aposta;
        }

        while (true) {
            System.out.printf("  Digite o valor da aposta (%d a %d) ou 0 para All-In: ",
                    apostaMinima, j.getSaldo());
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor == 0) {
                    int aposta = j.getSaldo();
                    System.out.printf("  %s vai de All-In com %d ficha(s)!%n", j.getNome(), aposta);
                    j.realizarAposta(aposta);
                    return aposta;
                } else if (valor >= apostaMinima && valor <= j.getSaldo()) {
                    j.realizarAposta(valor);
                    System.out.printf("  %s apostou %d ficha(s). (oculto)%n", j.getNome(), valor);
                    return valor;
                } else {
                    System.out.printf("  Valor inválido. Aposte entre %d e %d (ou 0 = All-In).%n",
                            apostaMinima, j.getSaldo());
                }
            } catch (NumberFormatException e) {
                System.out.println("  Entrada inválida. Digite um número.");
            }
        }
    }

    private void coletarJogadasOcultas(List<Jogador> ativos) {
        System.out.println("\n--- Fase de Jogadas (ocultas) ---");
        for (Jogador j : ativos) {
            System.out.printf("%n  Vez de %s escolher:%n", j.getNome());
            System.out.println("    1 - Pedra ✊   2 - Papel ✋   3 - Tesoura ✌");
            while (true) {
                System.out.print("  Escolha: ");
                try {
                    int opcao = Integer.parseInt(scanner.nextLine().trim());
                    if (opcao >= 1 && opcao <= 3) {
                        j.setJogadaAtual(Jogada.fromInt(opcao));
                        System.out.printf("  %s escolheu. (oculto)%n", j.getNome());
                        break;
                    } else {
                        System.out.println("  Digite 1, 2 ou 3.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  Entrada inválida.");
                }
            }
            limparConsole();
        }
    }

    private void limparConsole() {
        // Imprime linhas em branco para ocultar escolhas anteriores
        for (int i = 0; i < 30; i++) System.out.println();
        System.out.println("   [Tela limpa para o próximo jogador]");
        System.out.println("   Pressione ENTER para continuar...");
        scanner.nextLine();
    }

    private int executarSubRodadaDesempate(List<Jogador> ativos, int pote) {
        System.out.println("\n--- Sub-rodada de Desempate ---");
        List<Jogador> desistentes = new ArrayList<>();

        for (Jogador j : new ArrayList<>(ativos)) {
            if (!j.isAtivoNaRodada()) continue;
            System.out.printf("%n  %s (saldo: %d, apostou %d até agora)%n",
                    j.getNome(), j.getSaldo(), j.getApostaRodadaAtual());
            System.out.println("    1 - Continuar (+1 ficha mínimo)");
            System.out.println("    2 - Desistir   (recupera 50% do apostado)");
            System.out.print("  Escolha: ");

            int escolha = -1;
            while (escolha != 1 && escolha != 2) {
                try {
                    escolha = Integer.parseInt(scanner.nextLine().trim());
                    if (escolha != 1 && escolha != 2) System.out.print("  Digite 1 ou 2: ");
                } catch (NumberFormatException e) {
                    System.out.print("  Digite 1 ou 2: ");
                }
            }

            if (escolha == 2) {
                // Desistir: devolve ceil(50%) do apostado
                int apostado = j.getApostaRodadaAtual();
                int reembolso = (int) Math.ceil(apostado / 2.0);
                int paraMesa = apostado - reembolso;

                j.adicionarSaldo(reembolso);
                mesa.adicionarSaldo(paraMesa);
                pote -= apostado; // remove do pote o que ele havia contribuído

                System.out.printf("  %s desistiu. Recupera %d ficha(s). Mesa recebe %d ficha(s).%n",
                        j.getNome(), reembolso, paraMesa);

                j.setAtivoNaRodada(false);
                desistentes.add(j);
            } else {
                // Continuar: aposta mínimo +1
                int adicional = solicitarAposta(j, 1);
                pote += adicional;
                System.out.printf("  %s continua! Pote agora: %d fichas.%n", j.getNome(), pote);
            }
        }

        // Verifica se o jogo deve ser encerrado por saldo insuficiente
        if (mesa.getSaldo() < 0) {
            jogoEncerrado = true;
        }

        return pote;
    }

    private List<Jogador> determinarVencedores(List<Jogador> ativos) {
        // Verifica se todas as jogadas são iguais ou se há 3 jogadas diferentes (empate geral)
        boolean temPedra = false, temPapel = false, temTesoura = false;
        for (Jogador j : ativos) {
            if (!j.isAtivoNaRodada()) continue;
            switch (j.getJogadaAtual()) {
                case PEDRA -> temPedra = true;
                case PAPEL -> temPapel = true;
                case TESOURA -> temTesoura = true;
            }
        }

        // Empate: todos iguais ou todos os três presentes
        if ((temPedra && temPapel && temTesoura) ||
            (!temPedra && !temPapel) ||
            (!temPedra && !temTesoura) ||
            (!temPapel && !temTesoura)) {
            return new ArrayList<>();
        }

        // Determina a jogada vencedora
        Jogada jogadaVencedora = null;
        if (temPedra && temTesoura && !temPapel) jogadaVencedora = Jogada.PEDRA;
        else if (temPapel && temPedra && !temTesoura) jogadaVencedora = Jogada.PAPEL;
        else if (temTesoura && temPapel && !temPedra) jogadaVencedora = Jogada.TESOURA;

        if (jogadaVencedora == null) return new ArrayList<>();

        List<Jogador> vencedores = new ArrayList<>();
        for (Jogador j : ativos) {
            if (j.isAtivoNaRodada() && j.getJogadaAtual() == jogadaVencedora) {
                vencedores.add(j);
            }
        }
        return vencedores;
    }

    private void distribuirPremio(List<Jogador> ativos, List<Jogador> vencedores, int pote) {
        System.out.printf("%n  Pote da rodada: %d fichas%n", pote);

        int qtdVencedores = vencedores.size();
        int premioBase = pote / qtdVencedores;
        int resto = pote % qtdVencedores;

        System.out.print("\n🏆 Vencedor(es): ");
        for (int i = 0; i < vencedores.size(); i++) {
            System.out.print(vencedores.get(i).getNome());
            if (i < vencedores.size() - 1) System.out.print(", ");
        }
        System.out.println("\n");

        for (int i = 0; i < vencedores.size(); i++) {
            Jogador v = vencedores.get(i);
    
            int premio = premioBase;
            if (resto > 0) {
                premio += 1;
                resto--;
            }

            v.adicionarSaldo(premio);

            System.out.printf("  %s recebe %d fichas.%n", v.getNome(), premio);
        }
    }

    private void aplicarPenalidadeLimiteEmpates(List<Jogador> ativos, int pote) {
        System.out.println("\n⚠️  Penalidade: cada jogador perde 1 ficha adicional para a Mesa.");

        int totalNoPosteParaDevolver = pote;

        for (Jogador j : ativos) {
            if (j.isAtivoNaRodada()) {
                if (j.getSaldo() > 0) {
                    j.deduzirSaldo(1);
                    mesa.adicionarSaldo(1);
                    System.out.printf("  %s perde 1 ficha de penalidade.%n", j.getNome());
                }
                // Devolve o que o jogador havia apostado nessa rodada
                j.adicionarSaldo(j.getApostaRodadaAtual());
                totalNoPosteParaDevolver -= j.getApostaRodadaAtual();
                System.out.printf("  %s recebe de volta %d ficha(s) do pote.%n",
                        j.getNome(), j.getApostaRodadaAtual());
            }
        }

        // Se sobrou algo no pote (de desistentes), vai para a mesa
        if (totalNoPosteParaDevolver > 0) {
            mesa.adicionarSaldo(totalNoPosteParaDevolver);
        }
    }

    private int contarJogadoresComSaldo() {
        int count = 0;
        for (Jogador j : jogadores) {
            if (j.getSaldo() > 0) count++;
        }
        return count;
    }

    private void declararCampeaoFinal() {
        System.out.println("\n\n╔══════════════════════════════════════════╗");
        System.out.println("║              🏆  FIM DE JOGO  🏆           ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("\nPlacar final:");

        Jogador campeao = null;
        for (Jogador j : jogadores) {
            System.out.printf("  %-12s %d ficha(s)%n", j.getNome() + ":", j.getSaldo());
            if (campeao == null || j.getSaldo() > campeao.getSaldo()) {
                campeao = j;
            }
        }
        System.out.printf("%n🥇 CAMPEÃO: %s com %d fichas!%n",
                campeao.getNome(), campeao.getSaldo());
    }
}
 */