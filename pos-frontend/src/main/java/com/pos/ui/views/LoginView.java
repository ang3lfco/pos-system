package com.pos.ui.views;

import com.pos.client.ApiClient;
import com.pos.client.SessionManager;
import com.pos.client.dto.AuthDto;
import com.pos.ui.components.PosTheme;
import com.pos.ui.components.PrimaryButton;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

public class LoginView extends JDialog{
    private final JTextField userField  = new JTextField();
    private final JPasswordField passField  = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");
    private final Runnable onLoginSuccess;

    public LoginView(Frame parent, Runnable onLoginSuccess){
        super(parent, "POS System – Iniciar Sesión", true);
        this.onLoginSuccess = onLoginSuccess;
        buildUi();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(PosTheme.BG);
    }

    private void buildUi(){
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(PosTheme.BG);
        root.setPreferredSize(new Dimension(420, 520));

        JPanel card = new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,14));
                g2.fillRoundRect(2, 3, getWidth()-4, getHeight()-2, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-2, 16, 16);
                g2.setColor(PosTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-2, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 40, 36, 40));
        card.setPreferredSize(new Dimension(360, 440));

        JLabel mark = new JLabel("POS"){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PosTheme.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        mark.setPreferredSize(new Dimension(52, 52));
        mark.setMaximumSize(new Dimension(52, 52));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 16));
        mark.setForeground(Color.WHITE);
        mark.setOpaque(false);
        mark.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Bienvenido");
        title.setFont(PosTheme.FONT_LARGE);
        title.setForeground(PosTheme.TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Ingresa tus credenciales para continuar");
        subtitle.setFont(PosTheme.FONT_SMALL);
        subtitle.setForeground(PosTheme.TEXT_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(PosTheme.BORDER);

        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);
        fields.setAlignmentX(CENTER_ALIGNMENT);

        fields.add(makeLabel("Usuario"));
        fields.add(Box.createVerticalStrut(5));
        styleField(userField);
        fields.add(userField);
        fields.add(Box.createVerticalStrut(14));
        fields.add(makeLabel("Contraseña"));
        fields.add(Box.createVerticalStrut(5));
        styleField(passField);
        fields.add(passField);

        statusLabel.setFont(PosTheme.FONT_SMALL);
        statusLabel.setForeground(PosTheme.RED);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        PrimaryButton btn = new PrimaryButton("Iniciar Sesión");
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());

        card.add(mark);
        card.add(Box.createVerticalStrut(18));
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(sep);
        card.add(Box.createVerticalStrut(24));
        card.add(fields);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(btn);

        root.add(card);
        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(PosTheme.FONT_SMALL);
        l.setForeground(PosTheme.TEXT_SUB);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField field){
        field.setFont(PosTheme.FONT_BASE);
        field.setBackground(PosTheme.BG_INPUT);
        field.setForeground(PosTheme.TEXT);
        field.setCaretColor(PosTheme.ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                PosTheme.BORDER, 1, true
            ),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    private void doLogin(){
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if(username.isEmpty() || password.isEmpty()){
            statusLabel.setText("Completa todos los campos");
            return;
        }
        statusLabel.setForeground(PosTheme.TEXT_MUTED);
        statusLabel.setText("Autenticando…");

        new SwingWorker<AuthDto, Void>(){
            @Override
            protected AuthDto doInBackground() throws Exception{
                return ApiClient.getInstance().post(
                    "/api/auth/login",
                    Map.of("username", username, "password", password),
                    AuthDto.class
                );
            }
            @Override
            protected void done(){
                try{
                    AuthDto auth = get();
                    SessionManager.getInstance().login(
                        auth.getToken(), auth.getUsername(),
                        auth.getFullName() != null ? auth.getFullName() : auth.getUsername(),
                        auth.getRole()
                    );
                    dispose();
                    onLoginSuccess.run();
                }
                catch(Exception ex){
                    statusLabel.setForeground(PosTheme.RED);
                    statusLabel.setText("Usuario o contraseña incorrectos");
                }
            }
        }.execute();
    }
}