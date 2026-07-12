package com.pos.ui.panels;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.dto.OrderDto;
import com.pos.ui.components.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ActiveOrdersPanel extends JPanel{
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");
    private List<OrderDto> orders = new ArrayList<>();
    private final JPanel cardsPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 7, 14));
    private final JLabel countLabel = new JLabel("0 órdenes activas");

    public ActiveOrdersPanel(){
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        buildUi();
        loadOrders();
    }

    private void buildUi(){
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        countLabel.setFont(FontLoader.dmSansSemiBold(11f));
        countLabel.setForeground(PosTheme.TEXT_MUTED);

        PrimaryButton refreshBtn = new PrimaryButton("Actualizar");
        refreshBtn.addActionListener(e -> loadOrders());

        toolbar.add(countLabel, BorderLayout.WEST);
        toolbar.add(refreshBtn, BorderLayout.EAST);

        cardsPanel.setOpaque(false);

        JPanel wrapper = new JPanel(new BorderLayout()){
            @Override
            public Dimension getPreferredSize(){
                if(getParent() != null){
                    Dimension d = super.getPreferredSize();
                    d.width = getParent().getWidth();
                    return d;
                }
                return super.getPreferredSize();
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(cardsPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override
            public void componentResized(java.awt.event.ComponentEvent e){
                wrapper.revalidate();
            }
        });

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadOrders(){
        new SwingWorker<List<OrderDto>, Void>(){
            @Override
            protected List<OrderDto> doInBackground() throws Exception{
                var raw = ApiClient.getInstance().get("/api/orders/active", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }
            @Override protected void done(){
                try{
                    orders = get();
                    sortOrders();
                    rebuildCards();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        ActiveOrdersPanel.this,
                        "Error cargando órdenes:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    public void onOrderEvent(OrderDto incoming){
        if(orders == null){
            loadOrders(); return;
        }

        boolean isActive = List.of("OPEN", "IN_PROGRESS", "READY", "DELIVERED").contains(incoming.getStatus());
        orders.removeIf(o -> o.getId().equals(incoming.getId()));
        if(isActive) orders.add(incoming);

        sortOrders();
        rebuildCards();
        Toolkit.getDefaultToolkit().beep();
    }

    private void rebuildCards(){
        cardsPanel.removeAll();
        countLabel.setText(orders.size() + " orden" + (orders.size() != 1 ? "es activas" : " activa"));

        if(orders.isEmpty()){
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            empty.setPreferredSize(new Dimension(400, 200));
            JLabel lbl = new JLabel("Sin órdenes activas");
            lbl.setFont(FontLoader.dmSansSemiBold(11f));
            lbl.setForeground(PosTheme.TEXT_MUTED);
            empty.add(lbl);
            cardsPanel.add(empty);
        }
        else{
            for (OrderDto o : orders){
                cardsPanel.add(makeOrderCard(o));
            }
        }

        SwingUtilities.invokeLater(() -> {
            cardsPanel.revalidate();
            cardsPanel.repaint();
        });
    }

    /*
    - White card, subtle border, very light shadow
    - Header: order number (bold) + time (muted, right-aligned)
    - Body: 3 info rows with small icons (location, person, cart)
    - Horizontal separator line
    - Footer: total (bold, accent color) + status badge (right)
    - Thin colored bar at the BOTTOM of the card
    */

    private JPanel makeOrderCard(OrderDto o){
        final Color accentColor = accentForStatus(o.getStatus());

        JPanel card = new JPanel(new BorderLayout(0, 0)){
            @Override
            protected
            void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(0, 0, 0, 8));
                g2.fillRoundRect(1, 2, w - 2, h - 1, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.setColor(new Color(0xE5E7EB));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, PosTheme.RADIUS, PosTheme.RADIUS);

                int barH = 3;
                int barY = h - 1 - barH;
                int totalBarW = w - 1;

                Shape oldClip = g2.getClip();
                g2.setClip(new java.awt.geom.RoundRectangle2D.Float(
                    0, 0, w - 1, h - 1, PosTheme.RADIUS, PosTheme.RADIUS)
                );
                g2.setColor(new Color(0xE5E7EB));
                g2.fillRect(0, barY, totalBarW, barH + 1);

                int progress = progressForStatus(o.getStatus());
                int filledW  = (int)(totalBarW * (progress / 100.0));
                g2.setColor(accentColor);
                g2.fillRect(0, barY, filledW, barH + 1);
                g2.setClip(oldClip);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(255, 175));
        card.setMinimumSize(new Dimension(255, 175));
        card.setMaximumSize(new Dimension(255, 175));
        card.setBorder(new EmptyBorder(14, 14, 18, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));

        String numStr = o.getOrderNumber() != null
            ? "#" + o.getOrderNumber().replaceAll("[^0-9]", "")
            : "#--"
        ;
        if(numStr.length() > 5) numStr = "#" + numStr.substring(numStr.length() - 4);

        JLabel orderNum = new JLabel(numStr);
        orderNum.setFont(FontLoader.outfitSemiBold(15f));
        orderNum.setForeground(new Color(0x111827));

        JLabel hora = new JLabel(o.getCreatedAt() != null ? o.getCreatedAt().format(FMT) : "--:--");
        hora.setFont(FontLoader.dmSansSemiBold(11f));
        hora.setForeground(new Color(0x9CA3AF));

        header.add(orderNum, BorderLayout.WEST);
        header.add(hora, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 0, 10, 0));

        String mesaText = o.getTableLabel() != null ? o.getTableLabel() : "Mostrador";
        addInfoRow(body, "📍", mesaText);
        addInfoRow(body, "👤", o.getUserFullName() != null ? o.getUserFullName() : "—");
        if(o.getItems() != null && !o.getItems().isEmpty()){
            addInfoRow(body, "🛒",
                o.getItems().size() + " producto" + (o.getItems().size() != 1 ? "s" : "")
            );
        }

        JSeparator sep = new JSeparator(JSeparator.HORIZONTAL);
        sep.setForeground(new Color(0xF3F4F6));
        sep.setBackground(new Color(0xF3F4F6));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        sepWrap.add(sep);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel total = new JLabel("$" + String.format("%.2f",
            o.getTotal() != null ? o.getTotal() : java.math.BigDecimal.ZERO
        ));
        total.setFont(FontLoader.outfitSemiBold(15f));
        total.setForeground(new Color(0x111827));

        JLabel badge = makeStatusBadge(o);

        footer.add(total, BorderLayout.WEST);
        footer.add(badge, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(body);
        center.add(sepWrap);
        center.add(footer);

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);

        return card;
    }

    private void addInfoRow(JPanel parent, String iconChar, String text){
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 1));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel ico = new JLabel(iconChar);
        ico.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 11));
        ico.setForeground(new Color(0x9CA3AF));

        JLabel lbl = new JLabel(text);
        lbl.setFont(FontLoader.dmSansSemiBold(11f));
        lbl.setForeground(new Color(0x6B7280));

        row.add(ico);
        row.add(lbl);
        parent.add(row);
    }

    private JLabel makeStatusBadge(OrderDto o){
        Color dotColor = fgForStatus(o.getStatus());
        String labelText = shortLabelForStatus(o.getStatus());

        JLabel badge = new JLabel(){
            {
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText("Clic para cambiar estado");
                setBorder(new EmptyBorder(3, 0, 3, 0));
                addMouseListener(new MouseAdapter(){
                    @Override
                    public void mouseClicked(MouseEvent e){
                        openStatusModal(o);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int dotSize = 7;
                int dotY = (getHeight() - dotSize) / 2;

                g2.setColor(dotColor);
                g2.fillOval(0, dotY, dotSize, dotSize);
                g2.setColor(new Color(0x6B7280));
                g2.setFont(FontLoader.dmSansSemiBold(11f));
                
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(labelText, dotSize + 5, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize(){
                FontMetrics fm = getFontMetrics(PosTheme.FONT_SMALL);
                int w = 7 + 5 + fm.stringWidth(shortLabelForStatus(o.getStatus())) + 4;
                return new Dimension(w, 20);
            }
        };
        return badge;
    }

    private void openStatusModal(OrderDto order){
        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog modal = new JDialog(parent, "Cambiar Estado", Dialog.ModalityType.APPLICATION_MODAL);
        modal.setUndecorated(true);
        modal.setBackground(new Color(0, 0, 0, 0));

        JPanel root = new JPanel(new BorderLayout(0, 0)){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(3, 4, getWidth() - 6, getHeight() - 4, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 16, 16);
                g2.setColor(PosTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 16, 16);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Cambiar Estado");
        title.setFont(FontLoader.outfitSemiBold(15f));
        title.setForeground(PosTheme.TEXT);

        JLabel sub = new JLabel(order.getOrderNumber());
        sub.setFont(FontLoader.dmSansSemiBold(11f));
        sub.setForeground(PosTheme.TEXT_MUTED);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 16, 0));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(3));
        headerPanel.add(sub);

        String[][] statuses = {
            {"OPEN", "Abierta", "#2563EB", "#DBEAFE"},
            {"IN_PROGRESS", "En Proceso", "#D97706", "#FEF3C7"},
            {"READY", "Lista", "#16A34A", "#DCFCE7"},
            {"DELIVERED", "Entregada", "#7C3AED", "#EDE9FE"},
            {"PAID", "Pagada", "#16A34A", "#DCFCE7"},
            {"CANCELLED", "Cancelada", "#DC2626", "#FEE2E2"},
        };

        JPanel optionsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        optionsPanel.setOpaque(false);

        for(String[] s : statuses){
            String statusKey = s[0];
            String statusLabel = s[1];
            Color fgColor = Color.decode(s[2]);
            Color bgColor = Color.decode(s[3]);
            boolean isCurrent = statusKey.equals(order.getStatus());

            JPanel option = new JPanel(new BorderLayout(8, 0)){
                private boolean hov = false;
                {
                    setOpaque(false);
                    setBorder(new EmptyBorder(10, 14, 10, 14));
                    setCursor(isCurrent ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    if(!isCurrent){
                        addMouseListener(new MouseAdapter(){
                            @Override
                            public void mouseEntered(MouseEvent e){
                                hov = true;  repaint();
                            }
                            @Override
                            public void mouseExited(MouseEvent e){
                                hov = false; repaint();
                            }
                            @Override
                            public void mouseClicked(MouseEvent e){
                                modal.dispose();
                                applyStatus(order, statusKey);
                            }
                        });
                    }
                }
                @Override
                protected void paintComponent(Graphics g){
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if(isCurrent){
                        g2.setColor(bgColor);
                    }
                    else{
                        g2.setColor(hov ? bgColor : new Color(0xF9FAFB));
                    }
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS, PosTheme.RADIUS);
                    g2.setColor(isCurrent ? fgColor : PosTheme.BORDER);
                    g2.setStroke(new BasicStroke(isCurrent ? 1.5f : 1f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, PosTheme.RADIUS, PosTheme.RADIUS);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };

            JLabel dot = new JLabel("●");
            dot.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            dot.setForeground(fgColor);

            JPanel dotWrap = new JPanel(new GridBagLayout());
            dotWrap.setOpaque(false);
            dotWrap.add(dot);
            dotWrap.setPreferredSize(new Dimension(16, 16));

            JLabel nameLbl = new JLabel(statusLabel);
            nameLbl.setFont(isCurrent ? FontLoader.outfitSemiBold(15f) : FontLoader.outfitRegular(15f));
            nameLbl.setForeground(isCurrent ? fgColor : PosTheme.TEXT);

            JLabel currentTag = new JLabel(isCurrent ? "actual" : "");
            currentTag.setFont(FontLoader.dmSansSemiBold(11f));
            currentTag.setForeground(PosTheme.TEXT_MUTED);

            option.add(dotWrap, BorderLayout.WEST);
            option.add(nameLbl, BorderLayout.CENTER);
            option.add(currentTag, BorderLayout.EAST);
            optionsPanel.add(option);
        }

        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setFont(FontLoader.outfitSemiBold(12f));
        cancelBtn.setForeground(PosTheme.TEXT_SUB);
        cancelBtn.setBackground(PosTheme.BG_INPUT);
        cancelBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PosTheme.BORDER, 1, true),
            new EmptyBorder(7, 20, 7, 20)
        ));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> modal.dispose());

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnBar.setOpaque(false);
        btnBar.setBorder(new EmptyBorder(14, 0, 0, 0));
        btnBar.add(cancelBtn);

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(optionsPanel, BorderLayout.CENTER);
        root.add(btnBar, BorderLayout.SOUTH);

        modal.setContentPane(root);
        modal.setSize(360, 340);
        modal.setLocationRelativeTo(parent);
        modal.setVisible(true);
    }

    private void applyStatus(OrderDto order, String newStatus){
        new SwingWorker<OrderDto, Void>(){
            @Override
            protected OrderDto doInBackground() throws Exception{
                return ApiClient.getInstance().patch(
                    "/api/orders/" + order.getId() + "/status?status=" + newStatus,
                    OrderDto.class
                );
            }
            @Override
            protected void done(){
                try{
                    OrderDto updated = get();
                    boolean isActive = List.of("OPEN", "IN_PROGRESS", "READY", "DELIVERED").contains(updated.getStatus());
                    orders.removeIf(o -> o.getId().equals(updated.getId()));
                    if(isActive) orders.add(updated);
                    sortOrders();
                    rebuildCards();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        ActiveOrdersPanel.this,
                        "Error al cambiar estado:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    // metodos auxiliares

    private String shortLabelForStatus(String s){
        return switch(s){
            case "OPEN" -> "Abierta";
            case "IN_PROGRESS" -> "En proceso";
            case "READY" -> "Lista";
            case "DELIVERED" -> "Entregada";
            case "PAID" -> "Pagada";
            case "CANCELLED" -> "Cancelada";
            default -> s;
        };
    }

    private Color fgForStatus(String s){
        return switch(s){
            case "OPEN" -> new Color(0x2563EB);
            case "IN_PROGRESS" -> new Color(0xD97706);
            case "READY" -> new Color(0x16A34A);
            case "DELIVERED" -> new Color(0x7C3AED);
            case "PAID" -> new Color(0x16A34A);
            case "CANCELLED" -> new Color(0xDC2626);
            default -> PosTheme.TEXT_MUTED;
        };
    }

    private Color accentForStatus(String s){
        return switch(s){
            case "OPEN" -> new Color(0x2563EB);
            case "IN_PROGRESS" -> new Color(0xD97706);
            case "READY" -> new Color(0x16A34A);
            case "DELIVERED" -> new Color(0x7C3AED);
            case "PAID" -> new Color(0x16A34A);
            case "CANCELLED" -> new Color(0xDC2626);
            default -> PosTheme.BORDER;
        };
    }

    private void sortOrders(){
        orders.sort((a, b) -> {
            if(a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if(a.getCreatedAt() == null) return 1;
            if(b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
    }

    private int progressForStatus(String s){
        return switch(s){
            case "OPEN" -> 20;
            case "IN_PROGRESS" -> 50;
            case "READY" -> 80;
            case "DELIVERED" -> 100;
            case "PAID" -> 100;
            case "CANCELLED" -> 100;
            default -> 0;
        };
    }
}