package com.pos.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CardPanel extends JPanel{

    public CardPanel(){
        this(new BorderLayout());
    }

    public CardPanel(LayoutManager layout){
        super(layout);
        setBackground(PosTheme.BG_CARD);
        setBorder(new EmptyBorder(18, 18, 18, 18));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 12));
        g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
        g2.setColor(PosTheme.BG_CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
        g2.setColor(PosTheme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
        g2.dispose();
    }
}