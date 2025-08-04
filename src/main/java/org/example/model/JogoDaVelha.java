package org.example.model;

import javax.swing.*;
import java.awt.*;

public class JogoDaVelha extends JPanel {
    private JButton[][] botoes = new JButton[3][3];
    private JLabel mensagem = new JLabel("Sua vez (X)");
    private JButton reiniciar = new JButton("Reiniciar");
    private char jogadorAtual = 'X';
    private int vitoriasX = 0, vitoriasO = 0;
    private JLabel placar = new JLabel("X: 0 | O: 0");

    public JogoDaVelha() {
        setLayout(new BorderLayout());

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(mensagem, BorderLayout.CENTER);
        topo.add(placar, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        JPanel tabuleiro = new JPanel(new GridLayout(3, 3));
        Font fonte = new Font("Arial", Font.BOLD, 40);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                botoes[i][j] = new JButton("");
                botoes[i][j].setFont(fonte);
                tabuleiro.add(botoes[i][j]);

                final int linha = i, coluna = j;
                botoes[i][j].addActionListener(e -> {
                    if (botoes[linha][coluna].getText().equals("") && jogadorAtual == 'X') {
                        botoes[linha][coluna].setText("X");
                        botoes[linha][coluna].setEnabled(false);
                        if (verificarVitoria('X')) {
                            mensagem.setText("Você venceu!");
                            vitoriasX++;
                            atualizarPlacar();
                            desativarBotoes();
                        } else if (verificarEmpate()) {
                            mensagem.setText("Empate!");
                        } else {
                            jogadorAtual = 'O';
                            mensagem.setText("Computador pensando...");
                            SwingUtilities.invokeLater(() -> jogadaComputador());
                        }
                    }
                });
            }
        }

        add(tabuleiro, BorderLayout.CENTER);

        reiniciar.addActionListener(e -> reiniciarJogo());
        add(reiniciar, BorderLayout.SOUTH);
    }

    private void jogadaComputador() {
        JButton escolha = encontrarJogadaInteligente();
        if (escolha != null) {
            escolha.setText("O");
            escolha.setEnabled(false);
        }

        if (verificarVitoria('O')) {
            mensagem.setText("Computador venceu!");
            vitoriasO++;
            atualizarPlacar();
            desativarBotoes();
        } else if (verificarEmpate()) {
            mensagem.setText("Empate!");
        } else {
            jogadorAtual = 'X';
            mensagem.setText("Sua vez (X)");
        }
    }

    private JButton encontrarJogadaInteligente() {
        JButton jogada = encontrarJogadaPara('O');
        if (jogada != null) return jogada;

        jogada = encontrarJogadaPara('X');
        if (jogada != null) return jogada;

        if (botoes[1][1].getText().equals("")) return botoes[1][1];

        int[][] cantos = {{0,0}, {0,2}, {2,0}, {2,2}};
        for (int[] pos : cantos) {
            if (botoes[pos[0]][pos[1]].getText().equals("")) return botoes[pos[0]][pos[1]];
        }

        int[][] laterais = {{0,1}, {1,0}, {1,2}, {2,1}};
        for (int[] pos : laterais) {
            if (botoes[pos[0]][pos[1]].getText().equals("")) return botoes[pos[0]][pos[1]];
        }

        return null;
    }

    private JButton encontrarJogadaPara(char jogador) {
        for (int i = 0; i < 3; i++) {
            if (contar(jogador, botoes[i][0], botoes[i][1], botoes[i][2]) == 2) {
                JButton b = vazio(botoes[i][0], botoes[i][1], botoes[i][2]);
                if (b != null) return b;
            }
            if (contar(jogador, botoes[0][i], botoes[1][i], botoes[2][i]) == 2) {
                JButton b = vazio(botoes[0][i], botoes[1][i], botoes[2][i]);
                if (b != null) return b;
            }
        }

        if (contar(jogador, botoes[0][0], botoes[1][1], botoes[2][2]) == 2) {
            JButton b = vazio(botoes[0][0], botoes[1][1], botoes[2][2]);
            if (b != null) return b;
        }

        if (contar(jogador, botoes[0][2], botoes[1][1], botoes[2][0]) == 2) {
            JButton b = vazio(botoes[0][2], botoes[1][1], botoes[2][0]);
            if (b != null) return b;
        }

        return null;
    }

    private int contar(char jogador, JButton b1, JButton b2, JButton b3) {
        int count = 0;
        if (b1.getText().equals(String.valueOf(jogador))) count++;
        if (b2.getText().equals(String.valueOf(jogador))) count++;
        if (b3.getText().equals(String.valueOf(jogador))) count++;
        return count;
    }

    private JButton vazio(JButton b1, JButton b2, JButton b3) {
        if (b1.getText().equals("")) return b1;
        if (b2.getText().equals("")) return b2;
        if (b3.getText().equals("")) return b3;
        return null;
    }

    private boolean verificarVitoria(char jogador) {
        String simbolo = String.valueOf(jogador);
        for (int i = 0; i < 3; i++) {
            if (botoes[i][0].getText().equals(simbolo) &&
                    botoes[i][1].getText().equals(simbolo) &&
                    botoes[i][2].getText().equals(simbolo)) return true;

            if (botoes[0][i].getText().equals(simbolo) &&
                    botoes[1][i].getText().equals(simbolo) &&
                    botoes[2][i].getText().equals(simbolo)) return true;
        }

        if (botoes[0][0].getText().equals(simbolo) &&
                botoes[1][1].getText().equals(simbolo) &&
                botoes[2][2].getText().equals(simbolo)) return true;

        if (botoes[0][2].getText().equals(simbolo) &&
                botoes[1][1].getText().equals(simbolo) &&
                botoes[2][0].getText().equals(simbolo)) return true;

        return false;
    }

    private boolean verificarEmpate() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (botoes[i][j].getText().equals("")) return false;
        return true;
    }

    private void desativarBotoes() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                botoes[i][j].setEnabled(false);
    }

    private void atualizarPlacar() {
        placar.setText("X: " + vitoriasX + " | O: " + vitoriasO);
    }

    private void reiniciarJogo() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                botoes[i][j].setText("");
                botoes[i][j].setEnabled(true);
            }
        jogadorAtual = 'X';
        mensagem.setText("Sua vez (X)");
    }
}
