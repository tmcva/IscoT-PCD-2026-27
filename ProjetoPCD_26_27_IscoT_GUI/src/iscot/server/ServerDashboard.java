package iscot.server;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.net.BindException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class ServerDashboard {

    private static JPanel createPanel() {
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));
        painel.setBackground(new Color(22, 44, 71));

        JLabel titulo = new JLabel("Servidor IscoT", JLabel.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

        JButton desligar = new JButton("Desligar servidor");
        desligar.addActionListener(e -> System.exit(0));

        painel.add(titulo, BorderLayout.CENTER);
        painel.add(desligar, BorderLayout.SOUTH);
        return painel;
    }

    private static void createGUI() {
        JFrame janela = new JFrame("IscoT — Servidor");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(createPanel());
        janela.pack();
        janela.setResizable(false);
        janela.setLocationByPlatform(true);
        janela.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ServerDashboard::createGUI);

        // O accept() bloqueia a thread principal, deixando o Swing livre.
        try {
            new Server().startServing();
        } catch (IOException e) {
            String mensagem = e instanceof BindException
                    ? "O porto já está ocupado. Verifica se o Server já está a correr."
                    : "Erro no servidor. " + e.getMessage();
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, mensagem, "IscoT", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
        }
    }
}
