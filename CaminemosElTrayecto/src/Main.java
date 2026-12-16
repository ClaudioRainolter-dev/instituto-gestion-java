import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Ejecutamos la ventana en un hilo seguro de Swing para controlar la memoria visual
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Fabricamos la instancia real de tu pantalla Login
                Login pantallaLogin = new Login();
                // El interruptor mágico que la hace visible en tu monitor
                pantallaLogin.setVisible(true);
            }
        });
    }
}


