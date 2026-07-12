package com.pos.ui.components;

import javax.swing.*;
import java.awt.*;

public class StatusBadge extends JLabel{

    public StatusBadge(String status){
        super(labelFor(status));
        setFont(PosTheme.FONT_SMALL);
        setForeground(fgFor(status));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
    }

    private static String labelFor(String s){
        return switch (s){
            case "OPEN" -> "● Abierta";
            case "IN_PROGRESS" -> "● En proceso";
            case "READY" -> "● Lista";
            case "DELIVERED" -> "● Entregada";
            case "PAID" -> "● Pagada";
            case "CANCELLED" -> "● Cancelada";
            default -> "● " + s;
        };
    }

    private static Color fgFor(String s){
        return switch (s){
            case "OPEN" -> PosTheme.BLUE;
            case "IN_PROGRESS" -> PosTheme.AMBER;
            case "READY" -> PosTheme.GREEN;
            case "DELIVERED" -> new Color(0x7C3AED);
            case "PAID" -> PosTheme.GREEN;
            case "CANCELLED" -> PosTheme.RED;
            default -> PosTheme.TEXT_MUTED;
        };
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = bgFor(getText());
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
        g2.dispose();
        super.paintComponent(g);
    }

    private Color bgFor(String label){
        if(label.contains("Abierta")) return PosTheme.BLUE_DIM;
        if(label.contains("proceso")) return PosTheme.AMBER_DIM;
        if(label.contains("Lista")) return PosTheme.GREEN_DIM;
        if(label.contains("Entregada")) return new Color(0xEDE9FE);
        if(label.contains("Pagada")) return PosTheme.GREEN_DIM;
        if(label.contains("Cancelada")) return PosTheme.RED_DIM;
        return new Color(0xF3F4F6);
    }
}