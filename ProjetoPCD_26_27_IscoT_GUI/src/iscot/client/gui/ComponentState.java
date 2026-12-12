package iscot.client.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public abstract class ComponentState extends JPanel {

    private boolean ativo;

    protected ComponentState() {
        setPreferredSize(new Dimension(100, 100));
        setOpaque(false);
    }

    public final boolean isAtivo() {
        return ativo;
    }

    public final void setAtivo(boolean ativo) {
        SwingUtilities.invokeLater(() -> {
            this.ativo = ativo;
            repaint();
        });
    }

    protected final Color corEstado() {
        return ativo
            ? new Color(30, 160, 75)
            : new Color(165, 170, 175);
    }

    @Override
    protected abstract void paintComponent(Graphics g);
}