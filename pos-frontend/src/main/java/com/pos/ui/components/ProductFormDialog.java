package com.pos.ui.components;

import com.fasterxml.jackson.core.type.TypeReference;
import com.pos.client.ApiClient;
import com.pos.client.dto.CategoryDto;
import com.pos.client.dto.ProductDto;
import com.pos.client.dto.ProductRequestDto;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * dialogo modal para crear o editar un producto.
 * si se pasa un productdto existente entra en modo edicion.
 */
public class ProductFormDialog extends JDialog{

    public interface OnSaved{
        void saved();
    }

    private final ProductDto editing;
    private final OnSaved onSaved;

    private final JTextField skuField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField descField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField costField = new JTextField();
    private final JTextField stockField = new JTextField("0");
    private final JCheckBox trackStock = new JCheckBox("Llevar control de stock");
    private final JCheckBox activeBox = new JCheckBox("Activo", true);
    private final JComboBox<String> categoryCombo = new JComboBox<>();

    private List<CategoryDto> categories = new ArrayList<>();
    private final JLabel statusLabel = new JLabel(" ");

    public ProductFormDialog(Window parent, ProductDto editing, OnSaved onSaved){
        super(parent, editing == null ? "Nuevo Producto" : "Editar Producto", ModalityType.APPLICATION_MODAL);
        this.editing = editing;
        this.onSaved = onSaved;
        
        buildUi();
        loadCategories();
        setSize(480, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buildUi(){
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(PosTheme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PosTheme.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PosTheme.BORDER),
            new EmptyBorder(16, 20, 16, 20)
        ));
        JLabel title = new JLabel(editing == null ? "Nuevo Producto" : "Editar Producto");
        title.setFont(PosTheme.FONT_TITLE);
        title.setForeground(PosTheme.TEXT);
        JLabel sub = new JLabel(editing == null ? "Completa los datos del producto" : "Modifica los datos del producto");
        sub.setFont(PosTheme.FONT_SMALL);
        sub.setForeground(PosTheme.TEXT_MUTED);
        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(Box.createVerticalStrut(3));
        headerText.add(sub);
        header.add(headerText);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PosTheme.BG);
        form.setBorder(new EmptyBorder(20, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1;

        int row = 0;
        addRow(form, gbc, row++, "SKU", skuField);
        addRow(form, gbc, row++, "Nombre", nameField);
        addRow(form, gbc, row++, "Descripción", descField);
        addRow(form, gbc, row++, "Categoría", categoryCombo);
        addRow(form, gbc, row++, "Precio ($)", priceField);
        addRow(form, gbc, row++, "Costo ($)", costField);
        addRow(form, gbc, row++, "Stock", stockField);

        styleField(skuField);
        styleField(nameField);
        styleField(descField);
        styleField(priceField);
        styleField(costField);
        styleField(stockField);
        styleCombo(categoryCombo);

        trackStock.setFont(PosTheme.FONT_BASE);
        trackStock.setForeground(PosTheme.TEXT_SUB);
        trackStock.setBackground(PosTheme.BG);
        trackStock.setSelected(true);
        activeBox.setFont(PosTheme.FONT_BASE);
        activeBox.setForeground(PosTheme.TEXT_SUB);
        activeBox.setBackground(PosTheme.BG);

        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checks.setBackground(PosTheme.BG);
        checks.add(trackStock);
        checks.add(Box.createHorizontalStrut(20));
        checks.add(activeBox);

        gbc.gridy = row++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        form.add(checks, gbc);

        statusLabel.setFont(PosTheme.FONT_SMALL);
        statusLabel.setForeground(PosTheme.RED);
        gbc.gridy = row;
        form.add(statusLabel, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(PosTheme.BG_CARD);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, PosTheme.BORDER));

        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setFont(PosTheme.FONT_BASE);
        cancelBtn.setForeground(PosTheme.TEXT_SUB);
        cancelBtn.setBackground(PosTheme.BG_INPUT);
        cancelBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PosTheme.BORDER, 1, true),
            new EmptyBorder(7, 16, 7, 16)
        ));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        PrimaryButton saveBtn = new PrimaryButton(editing == null ? "Crear Producto" : "Guardar Cambios");
        saveBtn.addActionListener(e -> save());

        btnBar.add(cancelBtn);
        btnBar.add(saveBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(form){{
            setBorder(null);
            setBackground(PosTheme.BG);
            getViewport().setBackground(PosTheme.BG);
        }}, BorderLayout.CENTER);
        root.add(btnBar, BorderLayout.SOUTH);
        setContentPane(root);

        if(editing != null) fillForm();
    }

    private void addRow(JPanel parent, GridBagConstraints gbc, int row, String label, JComponent field){
        gbc.gridy = row * 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel lbl = new JLabel(label);
        lbl.setFont(PosTheme.FONT_SMALL);
        lbl.setForeground(PosTheme.TEXT_SUB);
        parent.add(lbl, gbc);

        gbc.gridy = row * 2 + 1;
        parent.add(field, gbc);
    }

    private void styleField(JTextField f){
        f.setFont(PosTheme.FONT_BASE);
        f.setBackground(Color.WHITE);
        f.setForeground(PosTheme.TEXT);
        f.setCaretColor(PosTheme.ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PosTheme.BORDER, 1, true),
            new EmptyBorder(7, 10, 7, 10)
        ));
    }

    private void styleCombo(JComboBox<?> c){
        c.setFont(PosTheme.FONT_BASE);
        c.setBackground(Color.WHITE);
        c.setForeground(PosTheme.TEXT);
    }

    private void fillForm(){
        skuField.setText(editing.getSku());
        nameField.setText(editing.getName());
        descField.setText(editing.getDescription() != null ? editing.getDescription() : "");
        priceField.setText(editing.getPrice().toPlainString());
        costField.setText("");
        stockField.setText(String.valueOf(editing.getStock()));
        trackStock.setSelected(Boolean.TRUE.equals(editing.getTrackStock()));
        activeBox.setSelected(Boolean.TRUE.equals(editing.getActive()));
    }

    private void loadCategories(){
        new SwingWorker<List<CategoryDto>, Void>(){
            @Override
            protected List<CategoryDto> doInBackground() throws Exception{
                var raw  = ApiClient.getInstance().get("/api/categories", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json, new TypeReference<>() {});
            }
            @Override
            protected void done(){
                try{
                    categories = get();
                    categoryCombo.removeAllItems();
                    for(CategoryDto c : categories){
                        categoryCombo.addItem(c.getName());
                    }
                    if(editing != null && editing.getCategoryName() != null){
                        categoryCombo.setSelectedItem(editing.getCategoryName());
                    }
                }
                catch(Exception ex){
                    statusLabel.setText("No se pudieron cargar las categorías");
                }
            }
        }.execute();
    }

    private void save(){
        if(nameField.getText().isBlank() || skuField.getText().isBlank() || priceField.getText().isBlank()){
            statusLabel.setText("SKU, nombre y precio son obligatorios");
            return;
        }

        BigDecimal price, cost;
        int stock;
        try{
            price = new BigDecimal(priceField.getText().trim());
            cost = costField.getText().isBlank() ? BigDecimal.ZERO : new BigDecimal(costField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
        }
        catch(NumberFormatException ex){
            statusLabel.setText("Precio, costo y stock deben ser numéricos");
            return;
        }

        int catIdx = categoryCombo.getSelectedIndex();
        if(catIdx < 0 || catIdx >= categories.size()){
            statusLabel.setText("Selecciona una categoría");
            return;
        }

        ProductRequestDto req = new ProductRequestDto();
        req.setSku(skuField.getText().trim());
        req.setName(nameField.getText().trim());
        req.setDescription(descField.getText().trim());
        req.setPrice(price);
        req.setCost(cost);
        req.setStock(stock);
        req.setTrackStock(trackStock.isSelected());
        req.setCategoryId(categories.get(catIdx).getId());
        req.setActive(activeBox.isSelected());

        statusLabel.setForeground(PosTheme.TEXT_MUTED);
        statusLabel.setText("Guardando…");

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                if(editing == null){
                    ApiClient.getInstance().post("/api/products", req, Object.class);
                }
                else{
                    ApiClient.getInstance().put("/api/products/" + editing.getId(), req, Object.class);
                }
                return null;
            }
            @Override
            protected void done(){
                try{
                    get();
                    dispose();
                    onSaved.saved();
                }
                catch(Exception ex){
                    statusLabel.setForeground(PosTheme.RED);
                    statusLabel.setText("Error al guardar: " + ex.getMessage());
                }
            }
        }.execute();
    }
}