package com.pos.ui.components;

import com.pos.client.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TopBar extends JPanel{
    private final JLabel titleLabel = new JLabel();
    private final JLabel subLabel = new JLabel();

    public TopBar(){
        setBackground(PosTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PosTheme.BORDER),
            new EmptyBorder(12, 24, 12, 24)
        ));
        setLayout(new BorderLayout(12, 0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        titleLabel.setFont(FontLoader.outfitSemiBold(18f));
        titleLabel.setForeground(PosTheme.TEXT);
        subLabel.setFont(FontLoader.dmSansSemiBold(13f));
        subLabel.setForeground(PosTheme.TEXT_MUTED);
        left.add(titleLabel);
        left.add(Box.createHorizontalStrut(10));
        left.add(subLabel);

        // SessionManager s = SessionManager.getInstance();
        // JLabel userLabel = new JLabel(s.getFullName() + "  ·  " + s.getRole());
        // userLabel.setFont(PosTheme.FONT_SMALL);
        // userLabel.setForeground(PosTheme.TEXT_SUB);

        // JLabel dot = new JLabel("●");
        // dot.setForeground(PosTheme.ACCENT);
        // dot.setFont(PosTheme.FONT_SMALL);

        // JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        // right.setOpaque(false);
        // right.add(dot);
        // right.add(userLabel);

        add(left,  BorderLayout.WEST);
        // add(right, BorderLayout.EAST);
    }

    public void setTitle(String title, String subtitle){
        titleLabel.setText(title);
        subLabel.setText(subtitle);
    }
}