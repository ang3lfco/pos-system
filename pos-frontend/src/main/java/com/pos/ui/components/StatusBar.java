package com.pos.ui.components;

import com.pos.client.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatusBar extends JPanel{
    private final JLabel userLabel = new JLabel();
    private final JLabel wsLabel   = new JLabel();

    public StatusBar(){
        setBackground(PosTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, PosTheme.BORDER),
            new EmptyBorder(6, 16, 6, 16)
        ));
        setLayout(new BorderLayout());

        userLabel.setFont(PosTheme.FONT_SMALL);
        userLabel.setForeground(PosTheme.TEXT_SUB);

        wsLabel.setFont(PosTheme.FONT_SMALL);

        JLabel dot = new JLabel("●");
        dot.setForeground(PosTheme.ACCENT);
        dot.setFont(PosTheme.FONT_SMALL);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(dot);
        right.add(userLabel);
        
        add(right, BorderLayout.WEST);
        add(wsLabel, BorderLayout.EAST);
        setWsConnected(false);
        refresh();
    }

    public void refresh(){
        SessionManager s = SessionManager.getInstance();
        if(s.isLoggedIn()){
            userLabel.setText("  " + s.getFullName() + "   ·   " + s.getRole());
        }
        else{
            userLabel.setText("Sin sesión");
        }
    }

    public void setWsConnected(boolean connected){
        if(connected){
            wsLabel.setText("● En línea");
            wsLabel.setForeground(PosTheme.GREEN);
        }
        else{
            wsLabel.setText("● Sin conexión");
            wsLabel.setForeground(PosTheme.RED);
        }
    }
}