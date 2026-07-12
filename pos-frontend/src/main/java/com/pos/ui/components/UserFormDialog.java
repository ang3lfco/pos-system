package com.pos.ui.components;

import com.pos.client.ApiClient;
import com.pos.client.dto.RoleDto;
import com.pos.client.dto.UserDto;
import com.pos.client.dto.UserRequestDto;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UserFormDialog extends JDialog{

    public interface OnSaved{
        void saved();
    }

    private final UserDto editing;
    private final OnSaved onSaved;

    private final JTextField usernameField = new JTextField();
    private final JTextField fullNameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JComboBox<String> roleCombo = new JComboBox<>();
    private final JCheckBox activeBox = new JCheckBox("Activo", true);
    private final JLabel statusLabel = new JLabel(" ");

    private List<RoleDto> roles = new ArrayList<>();

    public UserFormDialog(Window parent, UserDto editing, OnSaved onSaved){
        super(parent, editing == null ? "Nuevo Usuario" : "Editar Usuario", ModalityType.APPLICATION_MODAL);
        this.editing = editing;
        this.onSaved = onSaved;
        
        buildUi();
        loadRoles();
        setSize(460, editing == null ? 480 : 460);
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

        JLabel title = new JLabel(editing == null ? "Nuevo Usuario" : "Editar Usuario");
        title.setFont(PosTheme.FONT_TITLE);
        title.setForeground(PosTheme.TEXT);

        JLabel sub = new JLabel(
            editing == null
            ? "Completa los datos del nuevo usuario"
            : "Modifica los datos del usuario"
        );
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

        styleField(usernameField);
        styleField(fullNameField);
        stylePasswordField(passwordField);
        stylePasswordField(confirmField);

        usernameField.putClientProperty("JTextField.placeholderText", "ej. jperez");
        fullNameField.putClientProperty("JTextField.placeholderText", "ej. Juan Pérez");

        int row = 0;
        addRow(form, gbc, row++, "Usuario *", usernameField);
        addRow(form, gbc, row++, "Nombre completo *", fullNameField);
        addRow(form, gbc, row++, "Rol *", roleCombo);

        String passLabel = editing == null ? "Contraseña *" : "Nueva contraseña (dejar vacío para no cambiar)";
        addRow(form, gbc, row++, passLabel, passwordField);
        addRow(form, gbc, row++, "Confirmar contraseña", confirmField);

        styleCombo(roleCombo);

        activeBox.setFont(PosTheme.FONT_BASE);
        activeBox.setForeground(PosTheme.TEXT_SUB);
        activeBox.setBackground(PosTheme.BG);
        gbc.gridy = row++ * 2;
        form.add(activeBox, gbc);

        statusLabel.setFont(PosTheme.FONT_SMALL);
        statusLabel.setForeground(PosTheme.RED);
        gbc.gridy = row * 2;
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

        PrimaryButton saveBtn = new PrimaryButton(editing == null ? "Crear Usuario" : "Guardar Cambios");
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

    private void stylePasswordField(JPasswordField f){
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
        usernameField.setText(editing.getUsername());
        fullNameField.setText(editing.getFullName());
        activeBox.setSelected(Boolean.TRUE.equals(editing.getActive()));
    }

    private void loadRoles(){
        new SwingWorker<List<RoleDto>, Void>(){
            @Override
            protected List<RoleDto> doInBackground() throws Exception{
                var raw = ApiClient.getInstance().get("/api/users/roles", Object.class);
                var json = ApiClient.getInstance().mapper.writeValueAsString(raw);
                return ApiClient.getInstance().mapper.readValue(json,
                    new com.fasterxml.jackson.core.type.TypeReference<>() {}
                );
            }
            @Override
            protected void done(){
                try{
                    roles = get();
                    roleCombo.removeAllItems();
                    for(RoleDto r : roles) roleCombo.addItem(r.getName());
                    if(editing != null && editing.getRoleId() != null){
                        roles.stream()
                            .filter(r -> r.getId().equals(editing.getRoleId()))
                            .findFirst()
                            .ifPresent(r -> roleCombo.setSelectedItem(r.getName()));
                    }
                }
                catch(Exception ex){
                    statusLabel.setText("No se pudieron cargar los roles");
                }
            }
        }.execute();
    }

    private void save(){
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if(username.isBlank()){
            statusLabel.setText("El usuario es obligatorio");
            return;
        }
        if(username.length() < 3){
            statusLabel.setText("El usuario debe tener al menos 3 caracteres");
            return;
        }
        if(fullName.isBlank()){
            statusLabel.setText("El nombre completo es obligatorio");
            return;
        }
        if(editing == null && password.isBlank()){
            statusLabel.setText("La contraseña es obligatoria");
            return;
        }
        if(!password.isBlank() && password.length() < 4){
            statusLabel.setText("La contraseña debe tener al menos 4 caracteres");
            return;
        }
        if(!password.equals(confirm)){
            statusLabel.setText("Las contraseñas no coinciden");
            return;
        }

        int roleIdx = roleCombo.getSelectedIndex();
        if(roleIdx < 0 || roleIdx >= roles.size()){
            statusLabel.setText("Selecciona un rol"); return;
        }

        UserRequestDto req = new UserRequestDto();
        req.setUsername(username.toLowerCase());
        req.setFullName(fullName);
        req.setRoleId(roles.get(roleIdx).getId());
        req.setActive(activeBox.isSelected());
        req.setPassword(password.isBlank() ? null : password);

        statusLabel.setForeground(PosTheme.TEXT_MUTED);
        statusLabel.setText("Guardando…");

        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground() throws Exception{
                if(editing == null){
                    ApiClient.getInstance().post("/api/users", req, Object.class);
                }
                else{
                    ApiClient.getInstance().put("/api/users/" + editing.getId(), req, Object.class);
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
                    if(msg != null && msg.contains("400")){
                        statusLabel.setText("Usuario ya existe o datos inválidos");
                    }
                    else{
                        statusLabel.setText("Error: " + msg);
                    }
                }
            }
        }.execute();
    }
}