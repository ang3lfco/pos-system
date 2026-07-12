package com.pos.ui.views;

import com.pos.client.WsClient;
import com.pos.config.AppConfig;
import com.pos.ui.components.*;
import com.pos.ui.panels.ActiveOrdersPanel;
import com.pos.ui.panels.CategoriesPanel;
import com.pos.ui.panels.NewOrderPanel;
import com.pos.ui.panels.ProductsPanel;
import com.pos.ui.panels.UsersPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainWindow extends JFrame{
    private final SidebarPanel sidebar = new SidebarPanel();
    private final TopBar topBar = new TopBar();
    private final StatusBar statusBar = new StatusBar();
    private final JPanel content = new JPanel(new CardLayout());
    private NewOrderPanel newOrderPanel;
    private ActiveOrdersPanel activeOrdersPanel;
    private ProductsPanel productsPanel;
    private CategoriesPanel categoriesPanel;
    private UsersPanel usersPanel;

    public MainWindow(){
        setTitle(AppConfig.get("app.name"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        // setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        buildUi();
        connectWebSocket();
        navigateTo("orders");

        addWindowListener(new WindowAdapter(){
            @Override 
            public void windowClosing(WindowEvent e){
                WsClient.getInstance().disconnect();
            }
        });
    }

    private void buildUi(){
        getContentPane().setBackground(PosTheme.BG);
        setLayout(new BorderLayout());

        newOrderPanel = new NewOrderPanel();
        activeOrdersPanel = new ActiveOrdersPanel();
        productsPanel = new ProductsPanel();
        categoriesPanel   = new CategoriesPanel();
        usersPanel = new UsersPanel();

        content.setBackground(PosTheme.BG);
        content.add(wrap(newOrderPanel), "orders");
        content.add(wrap(activeOrdersPanel), "active");
        // content.add(makePlaceholder("📦", "Productos", "Próximamente"), "products");
        content.add(wrap(productsPanel), "products");
        content.add(wrap(categoriesPanel), "categories");
        content.add(wrap(usersPanel), "users");
        content.add(makePlaceholder("📊", "Reportes", "Próximamente"), "reports");
        content.add(makePlaceholder("⚙", "Configuración", "Próximamente"), "config");

        sidebar.setNavListener(page -> navigateTo(page));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(PosTheme.BG);
        center.add(topBar, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);
        center.add(statusBar, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
    }

    private void navigateTo(String page){
        sidebar.setActivePage(page);
        ((CardLayout) content.getLayout()).show(content, page);

        switch(page){
            case "orders" ->
                topBar.setTitle("Nueva Orden", "Crea y gestiona órdenes");
            case "active" ->
                topBar.setTitle("Órdenes Activas", "Monitor en tiempo real");
            case "products" ->
                topBar.setTitle("Productos", "Catálogo del negocio");
            case "categories" ->
                topBar.setTitle("Categorías", "Gestión de categorías");
            case "users" ->
                topBar.setTitle("Usuarios", "Administración de usuarios");
            case "reports" ->
                topBar.setTitle("Reportes", "Análisis de ventas");
            case "config" ->
                topBar.setTitle("Configuración", "Ajustes del sistema");
        }
    }

    private void connectWebSocket(){
        WsClient ws = WsClient.getInstance();
        ws.onOrderEvent(order -> SwingUtilities.invokeLater(() -> {
            activeOrdersPanel.onOrderEvent(order);
            statusBar.setWsConnected(true);
        }));
        ws.connect();
        new Timer(2000, e -> statusBar.setWsConnected(true)).start();
    }

    private JPanel wrap(JPanel panel){
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PosTheme.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel makePlaceholder(String icon, String title, String sub){
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(PosTheme.BG);
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel ttl = new JLabel(title);
        ttl.setFont(PosTheme.FONT_TITLE);
        ttl.setForeground(PosTheme.TEXT);
        ttl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel s = new JLabel(sub);
        s.setFont(PosTheme.FONT_SMALL);
        s.setForeground(PosTheme.TEXT_MUTED);
        s.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(ico);
        inner.add(Box.createVerticalStrut(12));
        inner.add(ttl);
        inner.add(Box.createVerticalStrut(6));
        inner.add(s);

        p.add(inner);
        return p;
    }
}