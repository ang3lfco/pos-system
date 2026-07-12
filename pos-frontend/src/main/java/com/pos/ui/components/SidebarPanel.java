package com.pos.ui.components;

import com.pos.client.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel{

    public interface NavListener{
        void onNavigate(String page);
    }

    private final List<NavItem> items = new ArrayList<>();
    private String activePage = "orders";
    private NavListener listener;
    private final JLabel clockLabel = new JLabel();
    private final JLabel dateLabel = new JLabel();

    public SidebarPanel(){
        setPreferredSize(new Dimension(220, 0));
        setMinimumSize(new Dimension(220, 0));
        setBackground(PosTheme.BG_SIDEBAR);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, PosTheme.BORDER));
        setLayout(new BorderLayout());

        add(buildLogo(), BorderLayout.NORTH);
        add(buildNav(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        startClock();
    }

    public void setNavListener(NavListener l){
        this.listener = l;
    }

    public void setActivePage(String page){
        this.activePage = page;
        items.forEach(i -> i.setActive(i.pageId.equals(page)));
    }

    private JPanel buildLogo(){
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 16));
        p.setBackground(PosTheme.BG_SIDEBAR);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, PosTheme.BORDER));

        JLabel mark = new JLabel("P"){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PosTheme.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        mark.setPreferredSize(new Dimension(32, 32));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 16));
        mark.setForeground(Color.WHITE);
        mark.setOpaque(false);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBackground(PosTheme.BG_SIDEBAR);

        JLabel name = new JLabel("Sistema POS");
        name.setFont(FontLoader.outfitSemiBold(18f));
        name.setForeground(PosTheme.TEXT);

        JLabel sub = new JLabel("Restaurante");
        sub.setFont(FontLoader.dmSansSemiBold(13f));
        sub.setForeground(PosTheme.TEXT_MUTED);

        text.add(name);
        text.add(sub);

        p.add(mark);
        p.add(text);
        return p;
    }

    private JScrollPane buildNav(){
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(PosTheme.BG_SIDEBAR);
        nav.setBorder(new EmptyBorder(10, 10, 10, 10));

        addSection(nav, "OPERACIONES");
        addNavItem(nav, "orders", "🛒", "Nueva Orden");
        addNavItem(nav, "active", "📋", "Órdenes Activas");

        addSection(nav, "ADMINISTRATIVO");
        addNavItem(nav, "products", "📦", "Productos");
        addNavItem(nav, "categories", "🏷", "Categorías");
        addNavItem(nav, "users", "👥", "Usuarios");

        addSection(nav, "PRÓXIMAMENTE");
        addNavItem(nav, "reports", "📊", "Reportes");
        addNavItem(nav, "config", "⚙", "Configuración");

        nav.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(nav);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(PosTheme.BG_SIDEBAR);
        return scroll;
    }

    private void addSection(JPanel parent, String title){
        JLabel lbl = new JLabel(title);
        lbl.setFont(FontLoader.dmSansSemiBold(13F));
        lbl.setForeground(PosTheme.TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(12, 8, 4, 0));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private void addNavItem(JPanel parent, String pageId, String icon, String label){
        NavItem item = new NavItem(pageId, icon, label);
        item.setActive(pageId.equals(activePage));
        item.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e){
                setActivePage(pageId);
                if (listener != null) listener.onNavigate(pageId);
            }
        });
        items.add(item);
        parent.add(item);
        parent.add(Box.createVerticalStrut(2));
    }

    private JPanel buildFooter(){
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(PosTheme.BG_SIDEBAR);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, PosTheme.BORDER),
            new EmptyBorder(14, 0, 14, 0)
        ));

        clockLabel.setFont(FontLoader.outfitSemiBold(20f));
        clockLabel.setForeground(PosTheme.TEXT);
        clockLabel.setAlignmentX(CENTER_ALIGNMENT);

        dateLabel.setFont(FontLoader.dmSansSemiBold(14f));
        dateLabel.setForeground(PosTheme.TEXT_MUTED);
        dateLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Info usuario
        JLabel userLbl = new JLabel("  " + SessionManager.getInstance().getFullName());
        userLbl.setFont(FontLoader.dmSansSemiBold(12f));
        userLbl.setForeground(PosTheme.TEXT_SUB);
        userLbl.setAlignmentX(CENTER_ALIGNMENT);

        p.add(clockLabel);
        p.add(Box.createVerticalStrut(2));
        p.add(dateLabel);
        p.add(Box.createVerticalStrut(10));
        p.add(userLbl);

        return p;
    }

    private void startClock(){
        updateClock();
        Timer t = new Timer(1000, e -> updateClock());
        t.start();
    }

    private void updateClock(){
        LocalDateTime now = LocalDateTime.now();
        clockLabel.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        dateLabel.setText(now.format(
            DateTimeFormatter.ofPattern("EEE dd MMM yyyy",
            new java.util.Locale("es", "MX"))
        ));
    }

    private static class NavItem extends JPanel{
        final String pageId;
        private boolean active = false;
        private boolean hovered = false;

        NavItem(String pageId, String icon, String label){
            this.pageId = pageId;
            setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(false);

            JLabel ico = new JLabel(icon);
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

            JLabel txt = new JLabel(label);
            txt.setFont(FontLoader.dmSansSemiBold(13f));
            txt.setForeground(PosTheme.TEXT_SUB);

            add(ico);
            add(txt);

            addMouseListener(new MouseAdapter(){
                @Override
                public void mouseEntered(MouseEvent e){
                    hovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e){
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean a){
            active = a;
            for(Component c : getComponents()){
                if(c instanceof JLabel lbl && !(((JLabel)c).getText().length() <= 2)){
                    lbl.setForeground(active ? PosTheme.ACCENT : PosTheme.TEXT_SUB);
                    // lbl.setFont(active ? PosTheme.FONT_BOLD : PosTheme.FONT_BASE);
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g){
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if(active){
                g2.setColor(PosTheme.ACCENT_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
            }
            else if(hovered){
                g2.setColor(new Color(0xF3F4F6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}