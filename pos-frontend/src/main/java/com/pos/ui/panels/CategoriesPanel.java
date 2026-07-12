package com.pos.ui.panels;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.dto.CategoryDto;
import com.pos.ui.components.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CategoriesPanel extends JPanel{
    private List<CategoryDto> allCategories = new ArrayList<>();
    private List<CategoryDto> shown = new ArrayList<>();
    private final JTextField searchField = new JTextField();
    private final JPanel grid = new JPanel();
    private final JLabel countLabel = new JLabel("0 categorías");
    private final JCheckBox showInactive = new JCheckBox("Mostrar inactivas");

    public CategoriesPanel(){
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        buildUi();
        loadCategories();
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
        searchField.putClientProperty("JTextField.placeholderText", "Buscar categoría…");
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

        PrimaryButton newBtn = new PrimaryButton("Crear categoría");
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

    private void loadCategories(){
        new SwingWorker<List<CategoryDto>, Void>(){
            @Override
            protected List<CategoryDto> doInBackground() throws Exception{
                var raw  = ApiClient.getInstance().get("/api/categories/all", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }

            @Override
            protected void done(){
                try{
                    allCategories = get();
                    applyFilter();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        CategoriesPanel.this,
                        "Error cargando categorías:\n" + ex.getMessage(),
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void applyFilter(){
        String q = searchField.getText().trim().toLowerCase();
        boolean inclInactive = showInactive.isSelected();

        shown = allCategories.stream()
            .filter(c -> inclInactive || Boolean.TRUE.equals(c.getActive()))
            .filter(c -> q.isEmpty() || c.getName().toLowerCase().contains(q)
                || (c.getDescription() != null 
                && c.getDescription().toLowerCase().contains(q))
            )
            .collect(Collectors.toList());

        rebuildGrid();
    }

    private void rebuildGrid(){
        grid.removeAll();
        int total = shown.size();
        countLabel.setText(total + " categoría" + (total != 1 ? "s" : ""));

        if(shown.isEmpty()){
            JLabel empty = new JLabel("Sin resultados");
            empty.setFont(PosTheme.FONT_BASE);
            empty.setForeground(PosTheme.TEXT_MUTED);
            grid.add(empty);
        }
        else{
            for(CategoryDto c : shown){
                grid.add(makeCategoryCard(c));
            }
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

    private JPanel makeCategoryCard(CategoryDto c){
        boolean inactive = !Boolean.TRUE.equals(c.getActive());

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
                // g2.setColor(inactive ? PosTheme.BORDER : PosTheme.ACCENT);
                // g2.fillRoundRect(0, 0, 4, h - 2, PosTheme.RADIUS, PosTheme.RADIUS);
                // g2.fillRect(0, PosTheme.RADIUS / 2, 4, h - PosTheme.RADIUS);
                g2.setColor(PosTheme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 2, PosTheme.RADIUS, PosTheme.RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(255, 135));
        card.setMinimumSize(new Dimension(255, 135));
        card.setMaximumSize(new Dimension(255, 135));
        // card.setBorder(new EmptyBorder(14, 20, 14, 16));
        card.setBorder(new EmptyBorder(14, 14, 0, 14));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        JPanel iconAndName = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconAndName.setOpaque(false);

        // JLabel icon = new JLabel(String.valueOf(c.getName().charAt(0)).toUpperCase()){
        //     @Override
        //     protected void paintComponent(Graphics g){
        //         Graphics2D g2 = (Graphics2D) g.create();
        //         g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        //         g2.setColor(inactive ? PosTheme.BORDER : PosTheme.ACCENT_DIM);
        //         g2.fillOval(0, 0, getWidth(), getHeight());
        //         g2.dispose();
        //         super.paintComponent(g);
        //     }
        // };
        // icon.setPreferredSize(new Dimension(36, 36));
        // icon.setHorizontalAlignment(SwingConstants.CENTER);
        // icon.setFont(FontLoader.outfitSemiBold(15f));
        // icon.setForeground(inactive ? PosTheme.TEXT_MUTED : PosTheme.ACCENT);
        // icon.setOpaque(false);

        JLabel nameLbl = new JLabel(c.getName());
        nameLbl.setFont(FontLoader.outfitSemiBold(15f));
        nameLbl.setForeground(inactive ? PosTheme.TEXT_MUTED : PosTheme.TEXT);
        // nameLbl.setBorder(new EmptyBorder(0, 8, 0, 0));

        // iconAndName.add(icon);
        iconAndName.add(nameLbl);

        JLabel badge = new JLabel(inactive ? "Inactiva" : "Activa"){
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

        header.add(iconAndName, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        center.setMinimumSize(new Dimension(Integer.MAX_VALUE, 40));
        center.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        String desc = (c.getDescription() != null 
            && !c.getDescription().isBlank())
            ? c.getDescription() : "Sin descripción"
        ;
        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(FontLoader.dmSansSemiBold(11f));
        descLbl.setForeground(PosTheme.TEXT_MUTED);

        long prodCount = c.getProductCount() != null ? c.getProductCount() : 0;
        JLabel prodLbl = new JLabel(prodCount + " producto" + (prodCount != 1 ? "s" : ""));
        prodLbl.setFont(FontLoader.dmSansSemiBold(11f));
        prodLbl.setForeground(prodCount == 0 ? PosTheme.AMBER : PosTheme.TEXT_SUB);

        // center.add(Box.createVerticalGlue());
        center.add(descLbl);
        center.add(prodLbl);
        // center.add(Box.createVerticalGlue());

        JSeparator sep = new JSeparator();
        sep.setForeground(PosTheme.BORDER);

        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(6, 0, 0, 0));
        sepWrap.add(sep);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        // actions.setBackground(Color.RED);
        // JButton editBtn = makeActionBtn("✎", PosTheme.BLUE_DIM,  PosTheme.BLUE,  "Editar");
        JLabel editBtn = new JLabel("Editar");
        editBtn.setOpaque(false);
        // editBtn.setBackground(Color.PINK);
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

        // editBtn.add(e -> openForm(c));
        editBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openForm(c);
            }
        });
        // toggleBtn.addActionListener(e -> toggleActive(c));
        // deleteBtn.addActionListener(e -> deleteCategory(c));

        // if(prodCount > 0){
        //     deleteBtn.setEnabled(false);
        //     deleteBtn.setToolTipText("No se puede eliminar: tiene productos asociados");
        // }

        actions.add(editBtn);
        // actions.add(toggleBtn);
        // actions.add(deleteBtn);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        // footer.setBackground(Color.YELLOW);
        footer.add(actions, BorderLayout.WEST);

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

    private void openForm(CategoryDto c){
        new CategoryFormDialog(
            SwingUtilities.getWindowAncestor(this),
            c,
            this::loadCategories
        ).setVisible(true);
    }

    private void toggleActive(CategoryDto c){
        String msg = Boolean.TRUE.equals(c.getActive())
            ? "¿Desactivar \"" + c.getName() + "\"?\nNo aparecerá en el selector de categorías."
            : "¿Activar \"" + c.getName() + "\"?"
        ;
        int ok = JOptionPane.showConfirmDialog(this, msg, "Confirmar", JOptionPane.YES_NO_OPTION);
        if(ok != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().patch(
                    "/api/categories/" + c.getId() + "/toggle-active", Void.class);
                return null;
            }

            @Override
            protected void done(){
                try{
                    get(); loadCategories();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                        CategoriesPanel.this,
                        "Error: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void deleteCategory(CategoryDto c){
        int ok = JOptionPane.showConfirmDialog(
            this,
            "¿Eliminar \"" + c.getName() + "\" permanentemente?\nEsta acción no se puede deshacer.",
            "Eliminar Categoría",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if(ok != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                ApiClient.getInstance().delete("/api/categories/" + c.getId());
                return null;
            }
            @Override
            protected void done(){
                try{
                    get(); loadCategories();
                }
                catch(Exception ex){
                    String msg = ex.getMessage();
                    if(msg != null && msg.contains("409")){
                        JOptionPane.showMessageDialog(
                            CategoriesPanel.this,
                            "No se puede eliminar: la categoría tiene productos asociados.",
                            "Operación no permitida",
                            JOptionPane.WARNING_MESSAGE
                        );
                    }
                    else{
                        JOptionPane.showMessageDialog(
                            CategoriesPanel.this,
                            "Error al eliminar:\n" + msg, 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        }.execute();
    }
}