package com.pos.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.pos.ui.views.LoginView;
import com.pos.ui.views.MainWindow;
import javax.swing.*;
import com.pos.client.SessionManager;

public class PosApp{
    public static void main(String[] args){

        /* configuración de flatlaf, carga el tema claro que reemplaza el 
        L&F(LookAndFeel) antiguo por defecto de swing. */
        try{
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 6);
            UIManager.put("TabbedPane.tabHeight", 36);
        }
        catch(Exception e){
            System.err.println("flatlaf no esta disponible, se usara L&F por defecto.");
        }
        
        /* se envia el codigo de la interfaz al EDT(Event Dispatch Thread) 
        - hilo oficial de swing para manipular los componentes. */
        SwingUtilities.invokeLater(() -> {

            // se crea un frame padre invisible para el login.
            JFrame owner = new JFrame();
            owner.setUndecorated(true);
            owner.setVisible(true);
            owner.setLocationRelativeTo(null);

            /* se crea el login, la funcion lambda(anonima) queda almacenada internamente
            y en espera de la interaccion del usuario, despues se muestra el login. 
            
            cuando el usuario inicia sesion exitosamente en loginview se ejecuta 
            el callback onLoginSuccess, se cierra el login y se abre 
            la ventana principal. */
            LoginView login = new LoginView(owner, () -> {
               owner.dispose();
                MainWindow mainWindow = new MainWindow();
                mainWindow.setVisible(true);
            });
            login.setVisible(true);

            /* si se cancelo el inicio de sesion o 
            la autenticacion no fue completada el sistema se cerrara
            en automatico. */
            if(!SessionManager.getInstance().isLoggedIn()){
                owner.dispose();
                System.exit(0);
            }
        });
    }
}
