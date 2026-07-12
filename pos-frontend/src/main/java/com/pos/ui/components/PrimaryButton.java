package com.pos.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PrimaryButton extends JButton{
    private boolean hovered = false;

    public PrimaryButton(String text){
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(FontLoader.dmSansSemiBold(12f));
        setBorder(new EmptyBorder(9, 20, 9, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter(){
            @Override
            public void mouseEntered(MouseEvent e){
                hovered = true;  repaint();
            }
            @Override
            public void mouseExited(MouseEvent e){
                hovered = false; repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hovered ? PosTheme.ACCENT_DARK : PosTheme.ACCENT);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
        g2.dispose();
        super.paintComponent(g);
    }
}