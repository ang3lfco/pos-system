package com.pos.ui.panels;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.dto.CreateOrderRequestDto;
import com.pos.client.dto.OrderDto;
import com.pos.client.dto.ProductDto;
import com.pos.ui.components.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NewOrderPanel extends JPanel{
    private List<ProductDto> allProducts = new ArrayList<>();
    private List<ProductDto> shown = new ArrayList<>();
    private String activeCategory = "Todos";
    private final List<CartItem> cart = new ArrayList<>();
    private final JPanel categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JTextField searchField = new JTextField();
    private final JPanel productGrid = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JPanel cartItemsPanel = new JPanel();
    private final JLabel subtotalLbl = new JLabel("$0.00");
    private final JLabel taxLbl = new JLabel("$0.00");
    private final JLabel totalLbl = new JLabel("$0.00");

    public NewOrderPanel(){
        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        buildUi();
        loadProducts();
    }

    private void buildUi(){
        add(buildCatalogSide(), BorderLayout.CENTER);
        add(buildCartSide(), BorderLayout.EAST);
    }

    private JPanel buildCatalogSide(){
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        topRow.setPreferredSize(new Dimension(Integer.MAX_VALUE, 34));

        searchField.setFont(FontLoader.dmSansSemiBold(13f));
        searchField.setBackground(Color.WHITE);
        searchField.setForeground(PosTheme.TEXT);
        searchField.setCaretColor(PosTheme.ACCENT);
        searchField.putClientProperty("JTextField.placeholderText", "Buscar producto…");
        searchField.setPreferredSize(new Dimension(Integer.MAX_VALUE, 34));
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        searchField.addActionListener(e -> filterProducts());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                filterProducts();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                filterProducts();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                filterProducts();
            }
        });
        topRow.add(searchField, BorderLayout.CENTER);

        categoryBar.setOpaque(false);
        categoryBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        topSection.add(topRow);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(categoryBar);
        topSection.add(Box.createVerticalStrut(12));

        productGrid.setOpaque(false);
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.setBorder(new EmptyBorder(0, 0, 0, 15));
        gridWrapper.add(productGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setOpaque(false);
        wrapper.add(topSection, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel buildCartSide(){
        JLabel header = new JLabel("Orden Actual");
        header.setFont(FontLoader.outfitSemiBold(18f));
        header.setForeground(PosTheme.TEXT);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        cartItemsPanel.setLayout(new BoxLayout(cartItemsPanel, BoxLayout.Y_AXIS));
        cartItemsPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cartItemsPanel);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, PosTheme.BORDER));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel totals = new JPanel(new GridLayout(3, 2, 0, 6));
        totals.setOpaque(false);
        totals.setBorder(new EmptyBorder(14, 0, 14, 0));

        subtotalLbl.setFont(FontLoader.dmSansSemiBold(13f));
        taxLbl.setFont(FontLoader.dmSansSemiBold(13f));
        totalLbl.setFont(FontLoader.dmSansSemiBold(18f));
        totalLbl.setForeground(PosTheme.ACCENT);

        JLabel lblSubtotal = new JLabel("Subtotal");
        lblSubtotal.setFont(FontLoader.dmSansSemiBold(13f));
        lblSubtotal.setForeground(PosTheme.TEXT_SUB);

        JLabel lblTax = new JLabel("IVA (16%)");
        lblTax.setFont(FontLoader.dmSansSemiBold(13f));
        lblTax.setForeground(PosTheme.TEXT_SUB);

        JLabel lblTotal = new JLabel("Total");
        lblTotal.setFont(FontLoader.dmSansSemiBold(18f));
        lblTotal.setForeground(PosTheme.TEXT);

        addTotalRow(totals, lblSubtotal, subtotalLbl);
        addTotalRow(totals, lblTax, taxLbl);
        addTotalRow(totals, lblTotal, totalLbl);

        PrimaryButton confirmBtn = new PrimaryButton("Confirmar Orden");
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        confirmBtn.addActionListener(e -> confirmOrder());

        JButton clearBtn = new JButton("Limpiar");
        clearBtn.setFont(FontLoader.dmSansSemiBold(12f));
        clearBtn.setForeground(PosTheme.RED);
        clearBtn.setBackground(PosTheme.RED_DIM);
        clearBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xFECACA), 1, true),
            new EmptyBorder(6, 14, 6, 14)
        ));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearCart());

        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        btnPanel.setOpaque(false);
        btnPanel.add(confirmBtn);
        btnPanel.add(clearBtn);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(totals, BorderLayout.NORTH);
        bottom.add(btnPanel, BorderLayout.SOUTH);

        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        JPanel full = new JPanel(new BorderLayout());
        full.setOpaque(false);
        full.setPreferredSize(new Dimension(300, 0));
        full.add(card);
        return full;
    }

    private void addTotalRow(JPanel parent, JLabel label, JLabel value){
        parent.add(label);
        parent.add(value);
    }

    private void loadProducts(){
        new SwingWorker<List<ProductDto>, Void>(){
            @Override
            protected List<ProductDto> doInBackground() throws Exception{
                var raw  = ApiClient.getInstance().get("/api/products", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }
            @Override
            protected void done(){
                try{
                    allProducts = get();
                    buildCategoryChips();
                    filterProducts();
                }
                catch(Exception ex){
                    showError("No se pudo cargar el catálogo:\n" + ex.getMessage());
                }
            }
        }.execute();
    }

    private void buildCategoryChips(){
        categoryBar.removeAll();

        List<String> cats = new ArrayList<>();
        cats.add("Todos");
        allProducts.stream().map(ProductDto::getCategoryName).distinct().sorted().forEach(cats::add);

        for(String cat : cats){
            JButton chip = makeChip(cat);
            chip.addActionListener(e -> {
                activeCategory = cat;
                buildCategoryChips();
                filterProducts();
            });
            categoryBar.add(chip);
        }
        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private JButton makeChip(String text){
        boolean active = text.equals(activeCategory);
        JButton btn = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? PosTheme.ACCENT_DARK : PosTheme.TEXT_MUTED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FontLoader.dmSansSemiBold(13f));
        btn.setForeground(active ? PosTheme.ACCENT_DIM : Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void filterProducts(){
        String query = searchField.getText().trim().toLowerCase();
        shown = allProducts.stream()
            .filter(p -> activeCategory.equals("Todos") || activeCategory.equals(p.getCategoryName()))
            .filter(p -> query.isEmpty()
                || p.getName().toLowerCase().contains(query)
                || p.getSku().toLowerCase().contains(query))
            .collect(Collectors.toList());

        rebuildGrid();
    }

    private void rebuildGrid(){
        productGrid.removeAll();

        if(shown.isEmpty()){
            JLabel empty = new JLabel("Sin productos", SwingConstants.CENTER);
            empty.setForeground(PosTheme.TEXT_MUTED);
            empty.setFont(PosTheme.FONT_BASE);
            productGrid.add(empty);
        }
        else{
            for(ProductDto p : shown){
                productGrid.add(makeProductCard(p));
            }
        }

        SwingUtilities.invokeLater(() -> {
            productGrid.revalidate();
            productGrid.repaint();
        });
    }

    private JPanel makeProductCard(ProductDto p){
        JPanel card = new JPanel(new BorderLayout(16, 0)){
            private boolean hov = false;
            {
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(new EmptyBorder(10, 14, 10, 14));
                addMouseListener(new java.awt.event.MouseAdapter(){
                    public void mouseEntered(java.awt.event.MouseEvent e){
                        hov = true;  repaint();
                    }
                    public void mouseExited(java.awt.event.MouseEvent e){
                        hov = false; repaint();
                    }
                    public void mouseClicked(java.awt.event.MouseEvent e){
                        addToCart(p);
                    }
                });
            }
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
                g2.setColor(hov ? PosTheme.ACCENT_DIM : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
                g2.setColor(hov ? PosTheme.ACCENT : PosTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, PosTheme.RADIUS_SM, PosTheme.RADIUS_SM);
                g2.dispose();
            }
        };

        JLabel name = new JLabel(p.getName());
        name.setFont(FontLoader.outfitSemiBold(15f));
        name.setForeground(PosTheme.TEXT);

        JLabel cat = new JLabel(p.getCategoryName());
        cat.setFont(FontLoader.dmSansSemiBold(12f));
        cat.setForeground(PosTheme.TEXT_MUTED);

        JPanel left = new JPanel(new BorderLayout(0, 2));
        left.setOpaque(false);
        left.add(name, BorderLayout.NORTH);
        left.add(cat, BorderLayout.SOUTH);

        JLabel sku = new JLabel(p.getSku());
        sku.setFont(FontLoader.dmSansSemiBold(12f));
        sku.setForeground(PosTheme.TEXT_MUTED);
        sku.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel price = new JLabel("$" + p.getPrice());
        price.setFont(FontLoader.dmSansSemiBold(15f));
        price.setForeground(PosTheme.ACCENT);
        price.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        right.add(sku);
        right.add(price);

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void addToCart(ProductDto p){
        for(CartItem ci : cart){
            if(ci.product.getId().equals(p.getId())){
                ci.qty++;
                refreshCartUi();
                return;
            }
        }
        cart.add(new CartItem(p, 1));
        refreshCartUi();
    }

    private void refreshCartUi(){
        cartItemsPanel.removeAll();

        if(cart.isEmpty()){
            JLabel empty = new JLabel("Sin productos", SwingConstants.CENTER);
            empty.setFont(PosTheme.FONT_SMALL);
            empty.setForeground(PosTheme.TEXT_MUTED);
            empty.setAlignmentX(CENTER_ALIGNMENT);
            cartItemsPanel.add(Box.createVerticalStrut(20));
            cartItemsPanel.add(empty);
        }
        else{
            for(CartItem ci : cart){
                cartItemsPanel.add(makeCartItemRow(ci));
                cartItemsPanel.add(makeDivider());
            }
        }

        cartItemsPanel.revalidate();
        cartItemsPanel.repaint();
        recalcTotals();
    }

    private JPanel makeCartItemRow(CartItem ci){
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(8, 0, 8, 10));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel name = new JLabel(ci.product.getName());
        name.setFont(FontLoader.outfitSemiBold(14f));
        name.setForeground(PosTheme.TEXT);

        JLabel price = new JLabel("$" + ci.product.getPrice().multiply(BigDecimal.valueOf(ci.qty)));
        price.setFont(FontLoader.dmSansSemiBold(14f));
        price.setForeground(PosTheme.TEXT_SUB);

        JButton minus = makeQtyBtn("−");
        JLabel qtyLbl = new JLabel(String.valueOf(ci.qty), SwingConstants.CENTER);
        JButton plus = makeQtyBtn("+");

        minus.setFont(FontLoader.dmSansSemiBold(16f));
        plus.setFont(FontLoader.dmSansSemiBold(16f));
        qtyLbl.setFont(FontLoader.dmSansSemiBold(14f));
        qtyLbl.setPreferredSize(new Dimension(24, 24));

        minus.addActionListener(e -> {
            if(ci.qty > 1) ci.qty--; else cart.remove(ci);
            refreshCartUi();
        });
        plus.addActionListener(e -> {
            ci.qty++;
            refreshCartUi(); 
        });

        JPanel qtyCtrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        qtyCtrl.setOpaque(false);
        qtyCtrl.add(minus);
        qtyCtrl.add(qtyLbl);
        qtyCtrl.add(plus);

        JPanel left = new JPanel(new BorderLayout(0, 2));
        left.setOpaque(false);
        left.add(name, BorderLayout.NORTH);
        left.add(qtyCtrl, BorderLayout.SOUTH);

        row.add(left, BorderLayout.CENTER);
        row.add(price, BorderLayout.EAST);
        return row;
    }

    private JButton makeQtyBtn(String text){
        JButton btn = new JButton(text);
        btn.setFont(PosTheme.FONT_BASE);
        btn.setPreferredSize(new Dimension(24, 24));
        btn.setFocusPainted(false);
        btn.setBackground(PosTheme.BG_INPUT);
        btn.setBorder(BorderFactory.createLineBorder(PosTheme.BORDER, 1, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JSeparator makeDivider(){
        JSeparator sep = new JSeparator();
        sep.setForeground(PosTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private void recalcTotals(){
        BigDecimal sub = cart.stream()
            .map(ci -> ci.product.getPrice().multiply(BigDecimal.valueOf(ci.qty)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = sub.multiply(new BigDecimal("0.16"));
        BigDecimal total = sub.add(tax);

        subtotalLbl.setText("$" + String.format("%.2f", sub));
        taxLbl.setText("$" + String.format("%.2f", tax));
        totalLbl.setText("$" + String.format("%.2f", total));
    }

    private void clearCart(){
        cart.clear();
        refreshCartUi();
    }

    private void confirmOrder(){
        if(cart.isEmpty()){
            showError("El carrito está vacío");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(
            this,
            "¿Confirmar la orden?\nTotal: " + totalLbl.getText(),
            "Confirmar Orden",
            JOptionPane.YES_NO_OPTION
        );
        if(ok != JOptionPane.YES_OPTION) return;

        CreateOrderRequestDto req = new CreateOrderRequestDto();
        req.setItems(cart.stream()
            .map(ci -> new CreateOrderRequestDto.ItemDto(ci.product.getId(), ci.qty))
            .collect(Collectors.toList()));

        new SwingWorker<OrderDto, Void>(){
            @Override
            protected OrderDto doInBackground() throws Exception{
                return ApiClient.getInstance().post("/api/orders", req, OrderDto.class);
            }
            @Override
            protected void done(){
                try{
                    OrderDto order = get();
                    JOptionPane.showMessageDialog(
                        NewOrderPanel.this,
                        "✔  Orden creada: " + order.getOrderNumber()
                        + "\nTotal: $" + order.getTotal(),
                        "Orden Confirmada",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    clearCart();
                }
                catch(Exception ex){
                    showError("Error al crear la orden:\n" + ex.getMessage());
                }
            }
        }.execute();
    }

    private void showError(String msg){
        JOptionPane.showMessageDialog(
            this,
            msg,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private static class CartItem{
        ProductDto product;
        int qty;
        
        CartItem(ProductDto p, int q){
            product = p;
            qty = q;
        }
    }
}