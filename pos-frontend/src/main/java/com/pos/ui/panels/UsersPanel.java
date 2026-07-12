package com.pos.ui.panels;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.SessionManager;
import com.pos.client.dto.UserDto;
import com.pos.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UsersPanel extends JPanel{
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<UserDto> allUsers = new ArrayList<>();
    private List<UserDto> shown = new ArrayList<>();
    private final JTextField searchField = new JTextField();
    private final JPanel grid = new JPanel();
    private final JLabel countLabel = new JLabel("0 usuarios");
    private final JCheckBox showInactive = new JCheckBox("Mostrar inactivos");

    public UsersPanel(){
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        buildUi();
        loadUsers();
    }

    private void buildUi(){
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildToolbar(){
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        countLabel.setFont(FontLoader.dmSansSemiBold(11f));
        countLabel.setForeground(PosTheme.TEXT_MUTED);
        showInactive.setFont(FontLoader.dmSansSemiBold(11f));
        showInactive.setForeground(PosTheme.TEXT_SUB);
        showInactive.setOpaque(false);
        showInactive.addActionListener(e -> applyFilter());
        left.add(countLabel);
        left.add(showInactive);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);

        searchField.setFont(FontLoader.dmSansSemiBold(12f));
        searchField.setBackground(Color.WHITE);
        searchField.setForeground(PosTheme.TEXT);
        searchField.setCaretColor(PosTheme.ACCENT);
        searchField.putClientProperty("JTextField.placeholderText", "Buscar usuario…");
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PosTheme.BORDER, 1, false),
            new EmptyBorder(6, 12, 6, 12)
        ));
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                applyFilter();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                applyFilter();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                applyFilter();
            }
        });

        PrimaryButton newBtn = new PrimaryButton("Registrar usuario");
        newBtn.addActionListener(e -> openForm(null));

        JPanel searchWrapper = new JPanel(new BorderLayout());
        searchWrapper.setOpaque(false); // hereda el fondo del panel padre
        searchWrapper.setBorder(new EmptyBorder(0, 0, 0, 8));
        searchWrapper.add(searchField);

        right.add(searchWrapper);
        right.add(newBtn);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildContent(){
        grid.setLayout(new WrapLayout(FlowLayout.LEFT, 7, 14));
        grid.setOpaque(false);

        JScrollPane scroll = new JScrollPane(grid){
            @Override
            public boolean isValidateRoot(){
                return true;
            }
        };
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override
            public void componentResized(java.awt.event.ComponentEvent e){
                int vw = scroll.getViewport().getWidth();
                grid.setSize(new Dimension(vw, Integer.MAX_VALUE));
                int ph = grid.getLayout().preferredLayoutSize(grid).height;
                grid.setPreferredSize(new Dimension(vw, ph));
                grid.revalidate();
            }
        });
        return scroll;
    }

    private void loadUsers(){
        new SwingWorker<List<UserDto>, Void>(){
            @Override
            protected List<UserDto> doInBackground() throws Exception{
                var raw  = ApiClient.getInstance().get("/api/users/all", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }
            
            @Override
            protected void done(){
                try{
                    allUsers = get();
                    applyFilter();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        UsersPanel.this,
                        "Error cargando usuarios:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void applyFilter(){
        String q = searchField.getText().trim().toLowerCase();
        boolean inclInactive = showInactive.isSelected();

        shown = allUsers.stream()
            .filter(u -> inclInactive || Boolean.TRUE.equals(u.getActive()))
            .filter(u -> q.isEmpty()
                || u.getUsername().toLowerCase().contains(q)
                || u.getFullName().toLowerCase().contains(q)
                || (u.getRoleName() != null && u.getRoleName().toLowerCase().contains(q)))
            .collect(Collectors.toList());
        
        rebuildGrid();
    }

    private void rebuildGrid(){
        grid.removeAll();
        int total = shown.size();
        countLabel.setText(total + " usuario" + (total != 1 ? "s" : ""));

        if(shown.isEmpty()){
            JLabel empty = new JLabel("Sin resultados");
            empty.setFont(PosTheme.FONT_BASE);
            empty.setForeground(PosTheme.TEXT_MUTED);
            grid.add(empty);
        }
        else{
            for(UserDto u : shown) grid.add(makeUserCard(u));
        }

        SwingUtilities.invokeLater(() -> {
            int vw = grid.getParent() != null ? grid.getParent().getWidth() : grid.getWidth();
            if(vw > 0){
                grid.setSize(new Dimension(vw, Integer.MAX_VALUE));
                int ph = grid.getLayout().preferredLayoutSize(grid).height;
                grid.setPreferredSize(new Dimension(vw, ph));
            }
            grid.revalidate();
            grid.repaint();
        });
    }

    private JPanel makeUserCard(UserDto u){
        boolean inactive = !Boolean.TRUE.equals(u.getActive());
        boolean isSelf = u.getUsername().equals(SessionManager.getInstance().getUsername());

        JPanel card = new JPanel(new BorderLayout(0, 10)){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fillRoundRect(1, 2, w - 2, h - 1, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.setColor(inactive ? new Color(0xFAFAFA) : Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 2, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.setColor(PosTheme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 2, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(255, 155));
        card.setMinimumSize(new Dimension(255, 155));
        card.setMaximumSize(new Dimension(255, 155));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout(0, 0));
        header.setOpaque(false);

        JPanel avatarAndName = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        avatarAndName.setOpaque(false);

        String initials = getInitials(u.getFullName());
        Color avatarBg = inactive ? PosTheme.BORDER : roleColor(u.getRoleName());
        JLabel avatar = new JLabel(initials){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(avatarBg);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setFont(FontLoader.outfitSemiBold(15f));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(false);

        JPanel nameBlock = new JPanel();
        nameBlock.setBorder(new EmptyBorder(0, 10, 0, 0));
        nameBlock.setLayout(new BoxLayout(nameBlock, BoxLayout.Y_AXIS));
        nameBlock.setOpaque(false);
        // nameBlock.setBackground(Color.ORANGE);

        JLabel fullNameLbl = new JLabel(u.getFullName());
        fullNameLbl.setFont(FontLoader.outfitSemiBold(15f));
        fullNameLbl.setForeground(inactive ? PosTheme.TEXT_MUTED : PosTheme.TEXT);

        JLabel usernameLbl = new JLabel("@" + u.getUsername());
        usernameLbl.setFont(FontLoader.dmSansSemiBold(12f));
        usernameLbl.setForeground(PosTheme.TEXT_MUTED);

        nameBlock.add(fullNameLbl);
        nameBlock.add(usernameLbl);

        avatarAndName.add(avatar);
        avatarAndName.add(nameBlock);

        JLabel roleLbl = makeRolePill(u.getRoleName(), inactive);
        roleLbl.setFont(FontLoader.dmSansSemiBold(11f));

        // JLabel badge = new JLabel(inactive ? "Inactivo" : "Activo"){
        //     @Override
        //     protected void paintComponent(Graphics g){
        //         Graphics2D g2 = (Graphics2D) g.create();
        //         g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        //         g2.setColor(inactive ? PosTheme.RED_DIM : PosTheme.GREEN_DIM);
        //         g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
        //         g2.dispose();
        //         super.paintComponent(g);
        //     }
        // };
        // badge.setFont(FontLoader.dmSansSemiBold(11f));
        // badge.setForeground(inactive ? PosTheme.RED : PosTheme.GREEN);
        // badge.setBorder(new EmptyBorder(2, 8, 2, 8));
        // badge.setOpaque(false);

        header.add(roleLbl, BorderLayout.NORTH);
        header.add(avatarAndName, BorderLayout.CENTER);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.X_AXIS));
        center.setPreferredSize(new Dimension(Integer.MAX_VALUE, 20));
        center.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        center.setMinimumSize(new Dimension(Integer.MAX_VALUE, 20));
        center.setOpaque(false);
        // center.setBackground(Color.PINK);

        

        String dateStr = u.getCreatedAt() != null
                ? "Creado: " + u.getCreatedAt().format(DATE_FMT) : "";
        JLabel dateLbl = new JLabel(dateStr);
        dateLbl.setOpaque(false);
        // dateLbl.setBackground(Color.GREEN);
        dateLbl.setFont(FontLoader.dmSansSemiBold(11f));
        dateLbl.setForeground(PosTheme.TEXT_MUTED);

        // Badge "Tú" si es el usuario en sesión
        // if (isSelf) {
        //     JLabel selfBadge = new JLabel("Tú") {
        //         @Override protected void paintComponent(Graphics g) {
        //             Graphics2D g2 = (Graphics2D) g.create();
        //             g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        //             g2.setColor(PosTheme.ACCENT_DIM);
        //             g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
        //             g2.dispose();
        //             super.paintComponent(g);
        //         }
        //     };
        //     selfBadge.setFont(FontLoader.dmSansSemiBold(11f));
        //     selfBadge.setForeground(PosTheme.ACCENT);
        //     selfBadge.setBorder(new EmptyBorder(2, 6, 2, 8));
        //     selfBadge.setOpaque(false);
        //     JPanel selfRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        //     selfRow.setOpaque(false);
        //     selfRow.add(selfBadge);
        //     center.add(Box.createVerticalStrut(4));
        //     center.add(selfRow);
        // }

        
        // JPanel roleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        // roleRow.setOpaque(false);
        // roleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        // dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        // roleRow.add(roleLbl);
        
        // center.add(Box.createVerticalStrut(4));
        // center.add(roleRow);
        center.add(dateLbl);
        // center.add(Box.createVerticalStrut(4));

        JSeparator sep = new JSeparator();
        sep.setForeground(PosTheme.BORDER);
        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(0, 0, 8, 0));
        sepWrap.add(sep);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        // JButton editBtn   = makeActionBtn("✎", PosTheme.BLUE_DIM, PosTheme.BLUE, "Editar");
        JLabel editBtn = new JLabel("Editar");
        editBtn.setOpaque(false);
        editBtn.setFont(FontLoader.dmSansSemiBold(12f));
        editBtn.setForeground(PosTheme.TEXT_MUTED);
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // JButton toggleBtn = makeActionBtn(
        //     inactive ? "✔" : "✖",
        //     inactive ? PosTheme.GREEN_DIM : PosTheme.AMBER_DIM,
        //     inactive ? PosTheme.GREEN : PosTheme.AMBER,
        //     inactive ? "Activar" : "Desactivar"
        // );
        // JButton deleteBtn = makeActionBtn("🗑", PosTheme.RED_DIM, PosTheme.RED, "Eliminar");

        // editBtn.addActionListener(e -> openForm(u));
        editBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openForm(u);
            }
        });
        // toggleBtn.addActionListener(e -> toggleActive(u));
        // deleteBtn.addActionListener(e -> deleteUser(u));

        // if(isSelf){
        //     toggleBtn.setEnabled(false);
        //     toggleBtn.setToolTipText("No puedes desactivar tu propia cuenta");
        //     deleteBtn.setEnabled(false);
        //     deleteBtn.setToolTipText("No puedes eliminar tu propia cuenta");
        // }

        actions.add(editBtn);
        // actions.add(toggleBtn);
        // actions.add(deleteBtn);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(actions, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.add(center);
        body.add(Box.createVerticalGlue());
        body.add(sepWrap);
        body.add(footer);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // metodos auxiliares

    private String getInitials(String fullName){
        if(fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        if(parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
    }

    private Color roleColor(String roleName){
        if(roleName == null) return PosTheme.TEXT_MUTED;
        return switch(roleName.toUpperCase()){
            case "ADMIN" -> new Color(0x7C3AED);
            case "MANAGER" -> new Color(0x0369A1);
            case "CASHIER", "CAJERO" -> PosTheme.ACCENT;
            default -> new Color(0x0F766E);
        };
    }

    private JLabel makeRolePill(String roleName, boolean inactive){
        Color pillBg = inactive ? new Color(0xF3F4F6) : rolePillBg(roleName);
        Color pillFg = inactive ? PosTheme.TEXT_MUTED : roleColor(roleName);

        JLabel pill = new JLabel(roleName != null ? roleName : "—"){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pillBg);
                // g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(FontLoader.dmSansSemiBold(11f));
        pill.setForeground(pillFg);
        pill.setBorder(new EmptyBorder(2, 0, 10, 10));
        pill.setOpaque(false);
        return pill;
    }

    private Color rolePillBg(String roleName){
        if(roleName == null) return new Color(0xF3F4F6);
        return switch (roleName.toUpperCase()) {
            case "ADMIN" -> new Color(0xEDE9FE);
            case "MANAGER" -> new Color(0xE0F2FE);
            case "CASHIER", "CAJERO" -> PosTheme.ACCENT_DIM;
            default -> new Color(0xCCFBF1);
        };
    }

    private JButton makeActionBtn(String text, Color bg, Color fg, String tooltip){
        JButton btn = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? bg : new Color(0xF3F4F6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(28, 28));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setToolTipText(tooltip);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void openForm(UserDto u){
        new UserFormDialog(
            SwingUtilities.getWindowAncestor(this), 
            u,
            this::loadUsers
        ).setVisible(true);
    }

    private void toggleActive(UserDto u){
        String msg = Boolean.TRUE.equals(u.getActive())
            ? "¿Desactivar a \"" + u.getFullName() + "\"?\nNo podrá iniciar sesión."
            : "¿Activar a \"" + u.getFullName() + "\"?"
        ;
        
        int ok = JOptionPane.showConfirmDialog(this, msg, "Confirmar", JOptionPane.YES_NO_OPTION);
        if(ok != JOptionPane.YES_OPTION) return;
        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().patch(
                    "/api/users/" + u.getId() + "/toggle-active", Void.class
                );
                return null;
            }
            @Override
            protected void done(){
                try{
                    get(); loadUsers();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        UsersPanel.this,
                        "Error: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void deleteUser(UserDto u){
        int ok = JOptionPane.showConfirmDialog(
            this,
            "¿Eliminar a \"" + u.getFullName() + "\" permanentemente?\nEsta acción no se puede deshacer.",
            "Eliminar Usuario",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if(ok != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().delete("/api/users/" + u.getId());
                return null;
            }
            @Override
            protected void done(){
                try{
                    get(); loadUsers();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        UsersPanel.this,
                        "Error al eliminar:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}
