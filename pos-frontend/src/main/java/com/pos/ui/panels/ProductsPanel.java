package com.pos.ui.panels;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.dto.ProductDto;
import com.pos.ui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductsPanel extends JPanel{
    private List<ProductDto> allProducts = new ArrayList<>();
    private List<ProductDto> shown = new ArrayList<>();
    private final JTextField searchField = new JTextField();
    private final JPanel grid = new JPanel();
    private final JLabel countLabel = new JLabel("0 productos");
    private final JCheckBox showInactive = new JCheckBox("Mostrar inactivos");

    public ProductsPanel(){
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        buildUi();
        loadProducts();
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
        searchField.putClientProperty("JTextField.placeholderText", "Buscar producto…");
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

        PrimaryButton newBtn = new PrimaryButton("Agregar producto");
        newBtn.addActionListener(e -> openForm(null));

        JPanel searchWrapper = new JPanel(new BorderLayout());
        searchWrapper.setOpaque(false);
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
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override
            public void componentResized(java.awt.event.ComponentEvent e){
                int viewportWidth = scroll.getViewport().getWidth();
                grid.setSize(new Dimension(viewportWidth, Integer.MAX_VALUE));
                int preferredHeight = grid.getLayout().preferredLayoutSize(grid).height;
                grid.setPreferredSize(new Dimension(viewportWidth, preferredHeight));
                grid.revalidate();
            }
        });
        return scroll;
    }

    private void loadProducts(){
        new SwingWorker<List<ProductDto>, Void>(){
            @Override
            protected List<ProductDto> doInBackground() throws Exception{
                var raw  = ApiClient.getInstance().get("/api/products/all", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }
            @Override
            protected void done(){
                try{
                    allProducts = get();
                    applyFilter();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        ProductsPanel.this,
                        "Error cargando productos:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void applyFilter(){
        String q = searchField.getText().trim().toLowerCase();
        boolean inclInactive = showInactive.isSelected();

        shown = allProducts.stream()
            .filter(p -> inclInactive || Boolean.TRUE.equals(p.getActive()))
            .filter(p -> q.isEmpty()
                || p.getName().toLowerCase().contains(q)
                || p.getSku().toLowerCase().contains(q)
                || (p.getCategoryName() != null && p.getCategoryName().toLowerCase().contains(q)))
            .collect(Collectors.toList());

        rebuildGrid();
    }

    private void rebuildGrid(){
        grid.removeAll();
        countLabel.setText(shown.size() + " producto" + (shown.size() != 1 ? "s" : ""));

        if(shown.isEmpty()){
            JLabel empty = new JLabel("Sin resultados");
            empty.setFont(PosTheme.FONT_BASE);
            empty.setForeground(PosTheme.TEXT_MUTED);
            grid.add(empty);
        }
        else{
            for(ProductDto p : shown){
                grid.add(makeProductCard(p));
            }
        }

        SwingUtilities.invokeLater(() -> {
            int viewportWidth = grid.getParent() != null ? grid.getParent().getWidth() : grid.getWidth();
            if (viewportWidth > 0) {
                grid.setSize(new Dimension(viewportWidth, Integer.MAX_VALUE));
                int preferredHeight = grid.getLayout().preferredLayoutSize(grid).height;
                grid.setPreferredSize(new Dimension(viewportWidth, preferredHeight));
            }
            grid.revalidate();
            grid.repaint();
        });
    }

    private JPanel makeProductCard(ProductDto p){
        boolean inactive = !Boolean.TRUE.equals(p.getActive());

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
        card.setPreferredSize(new Dimension(255, 150));
        card.setMinimumSize(new Dimension(255, 150));
        card.setMaximumSize(new Dimension(255, 150));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout(6, 0));
        header.setOpaque(false);

        JLabel name = new JLabel(p.getName());
        name.setFont(FontLoader.outfitSemiBold(15f));
        name.setForeground(inactive ? PosTheme.TEXT_MUTED : PosTheme.TEXT);

        JLabel badge = new JLabel(inactive ? "Inactivo" : "Activo"){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(inactive ? PosTheme.RED_DIM : PosTheme.GREEN_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(FontLoader.dmSansSemiBold(11f));
        badge.setForeground(inactive ? PosTheme.RED : PosTheme.GREEN);
        badge.setBorder(new EmptyBorder(2, 8, 2, 8));
        badge.setOpaque(false);

        header.add(name,  BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        // mid.setBackground(Color.LIGHT_GRAY);

        JLabel cat = new JLabel(p.getCategoryName() != null ? p.getCategoryName() : "—");
        cat.setFont(FontLoader.dmSansSemiBold(11f));
        cat.setForeground(PosTheme.TEXT_MUTED);

        JLabel sku = new JLabel("SKU: " + p.getSku());
        sku.setFont(FontLoader.dmSansSemiBold(11f));
        sku.setForeground(PosTheme.TEXT_MUTED);

        mid.add(cat);
        mid.add(Box.createVerticalStrut(2));
        mid.add(sku);

        if(Boolean.TRUE.equals(p.getTrackStock())){
            JLabel stockLbl = new JLabel("Stock: " + p.getStock());
            stockLbl.setFont(FontLoader.dmSansSemiBold(11f));
            stockLbl.setForeground(p.getStock() <= 5 ? PosTheme.RED : PosTheme.TEXT_MUTED);
            mid.add(Box.createVerticalStrut(2));
            mid.add(stockLbl);
        }
        else{
            JLabel noStock = new JLabel("No disponible");
            noStock.setFont(FontLoader.dmSansSemiBold(11f));
            noStock.setForeground(PosTheme.TEXT_MUTED);
            mid.add(Box.createVerticalStrut(2));
            mid.add(noStock);
        }

        JPanel footer = new JPanel(new BorderLayout(0, 0));
        footer.setOpaque(false);
        // footer.setBackground(Color.YELLOW);

        JLabel price = new JLabel("$" + p.getPrice());
        price.setFont(FontLoader.outfitSemiBold(15f));
        price.setForeground(inactive ? PosTheme.TEXT_MUTED : PosTheme.ACCENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(PosTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        sepWrap.add(sep);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        // actions.setBackground(Color.PINK);

        // JButton editBtn   = makeActionBtn("✎", PosTheme.BLUE_DIM,  PosTheme.BLUE);
        JLabel editBtn = new JLabel("Editar");
        editBtn.setOpaque(false);
        // editBtn.setBackground(Color.PINK);
        editBtn.setFont(FontLoader.dmSansSemiBold(12f));
        editBtn.setForeground(PosTheme.TEXT_MUTED);
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // JButton toggleBtn = makeActionBtn(
        //     inactive ? "✔" : "✖",
        //     inactive ? PosTheme.GREEN_DIM : PosTheme.AMBER_DIM,
        //     inactive ? PosTheme.GREEN : PosTheme.AMBER);
        // JButton deleteBtn = makeActionBtn("🗑", PosTheme.RED_DIM, PosTheme.RED);

        editBtn.setToolTipText("Editar");
        // toggleBtn.setToolTipText(inactive ? "Activar" : "Desactivar");
        // deleteBtn.setToolTipText("Eliminar");

        // editBtn.addActionListener(e -> openForm(p));
        editBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openForm(p);
            }
        });
        // toggleBtn.addActionListener(e -> toggleActive(p));
        // deleteBtn.addActionListener(e -> deleteProduct(p));

        buttons.add(editBtn);
        // buttons.add(toggleBtn);
        // buttons.add(deleteBtn);
        actions.add(buttons);

        footer.add(price, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        // center.setBackground(Color.CYAN);
        mid.setPreferredSize(new Dimension(Integer.MAX_VALUE, 55));
        mid.setMinimumSize(new Dimension(Integer.MAX_VALUE, 55));
        mid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        center.add(mid);
        center.add(Box.createVerticalGlue());
        center.add(sepWrap);
        center.add(footer);

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);

        return card;
    }

    private JButton makeActionBtn(String text, Color bg, Color fg){
        JButton btn = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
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
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void openForm(ProductDto p){
        new ProductFormDialog(
            SwingUtilities.getWindowAncestor(this),
            p,
            () -> loadProducts()
        ).setVisible(true);
    }

    private void toggleActive(ProductDto p){
        String msg = Boolean.TRUE.equals(p.getActive())
            ? "¿Desactivar \"" + p.getName() + "\"?\nNo aparecerá en el catálogo."
            : "¿Activar \"" + p.getName() + "\"?"
        ;
        
        int ok = JOptionPane.showConfirmDialog(
            this,
            msg,
            "Confirmar", JOptionPane.YES_NO_OPTION
        );
        if(ok != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().patch(
                    "/api/products/" + p.getId() + "/toggle-active", Void.class
                );
                return null;
            }
            @Override
            protected void done(){
                try{
                    get(); loadProducts();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        ProductsPanel.this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void deleteProduct(ProductDto p){
        int ok = JOptionPane.showConfirmDialog(
            this,
            "¿Eliminar \"" + p.getName() + "\" permanentemente?\nEsta acción no se puede deshacer.",
            "Eliminar Producto",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if(ok != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().delete("/api/products/" + p.getId());
                return null;
            }
            @Override
            protected void done(){
                try{
                    get(); loadProducts();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        ProductsPanel.this,
                        "Error al eliminar:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}