package com.pos.ui.components;

import com.pos.client.ApiClient;
import com.pos.client.dto.CategoryDto;
import com.pos.client.dto.CategoryRequestDto;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class CategoryFormDialog extends JDialog{

    public interface OnSaved{
        void saved();
    }

    private final CategoryDto editing;
    private final OnSaved onSaved;

    private final JTextField nameField = new JTextField();
    private final JTextField descField = new JTextField();
    private final JCheckBox activeBox = new JCheckBox("Activa", true);
    private final JLabel statusLabel = new JLabel(" ");

    public CategoryFormDialog(Window parent, CategoryDto editing, OnSaved onSaved){
        super(parent, editing == null ? "Nueva Categoría" : "Editar Categoría", ModalityType.APPLICATION_MODAL);
        this.editing = editing;
        this.onSaved = onSaved;
        
        buildUi();
        if(editing != null) fillForm();
        setSize(420, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buildUi(){
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PosTheme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PosTheme.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PosTheme.BORDER),
            new EmptyBorder(16, 20, 16, 20)
        ));

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setOpaque(false);

        JLabel title = new JLabel(editing == null ? "Nueva Categoría" : "Editar Categoría");
        title.setFont(PosTheme.FONT_TITLE);
        title.setForeground(PosTheme.TEXT);

        JLabel sub = new JLabel(editing == null
            ? "Ingresa los datos de la nueva categoría"
            : "Modifica los datos de la categoría");
        sub.setFont(PosTheme.FONT_SMALL);
        sub.setForeground(PosTheme.TEXT_MUTED);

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
        gbc.gridwidth = 2;

        styleField(nameField);
        styleField(descField);
        nameField.putClientProperty("JTextField.placeholderText", "ej. Bebidas");
        descField.putClientProperty("JTextField.placeholderText", "Opcional");

        addRow(form, gbc, 0, "Nombre *", nameField);
        addRow(form, gbc, 1, "Descripción", descField);

        activeBox.setFont(PosTheme.FONT_BASE);
        activeBox.setForeground(PosTheme.TEXT_SUB);
        activeBox.setBackground(PosTheme.BG);
        gbc.gridy = 4;
        form.add(activeBox, gbc);

        statusLabel.setFont(PosTheme.FONT_SMALL);
        statusLabel.setForeground(PosTheme.RED);
        gbc.gridy = 5;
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

        PrimaryButton saveBtn = new PrimaryButton(editing == null ? "Crear Categoría" : "Guardar Cambios");
        saveBtn.addActionListener(e -> save());

        btnBar.add(cancelBtn);
        btnBar.add(saveBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnBar, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel parent, GridBagConstraints gbc, int row, String label, JComponent field){
        gbc.gridy = row * 2;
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

    private void fillForm(){
        nameField.setText(editing.getName());
        descField.setText(editing.getDescription() != null ? editing.getDescription() : "");
        activeBox.setSelected(Boolean.TRUE.equals(editing.getActive()));
    }

    private void save(){
        String name = nameField.getText().trim();
        if(name.isBlank()){
            statusLabel.setText("El nombre es obligatorio");
            return;
        }
        if(name.length() > 80){
            statusLabel.setText("El nombre no puede superar los 80 caracteres");
            return;
        }

        CategoryRequestDto req = new CategoryRequestDto();
        req.setName(name);
        req.setDescription(descField.getText().trim().isEmpty() ? null : descField.getText().trim());
        req.setActive(activeBox.isSelected());

        statusLabel.setForeground(PosTheme.TEXT_MUTED);
        statusLabel.setText("Guardando…");

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                if(editing == null){
                    ApiClient.getInstance().post("/api/categories", req, Object.class);
                }
                else{
                    ApiClient.getInstance().put("/api/categories/" + editing.getId(), req, Object.class);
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
                    String msg = ex.getMessage();
                    
                    // extrae mensaje legible de errores HTTP
                    if(msg != null && msg.contains("400")){
                        statusLabel.setText("Nombre duplicado o datos inválidos");
                    }
                    else{
                        statusLabel.setText("Error: " + msg);
                    }
                }
            }
        }.execute();
    }
}