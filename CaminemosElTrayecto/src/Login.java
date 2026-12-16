import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Login extends JFrame {
    private JPanel panelLogin;
    private JTextField txtDocumento;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private JButton btnSalir;

    // --- MÓDULO 1: Constructor Principal ---
    public Login() {
        setContentPane(panelLogin);
        setTitle("Control de Acc Access - Sistema Académico");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- MÓDULO 2.1: Accion de SALIR ---
        btnSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        // --- MÓDULO LOG-ACC.6: ACCIÓN DE INGRESO ---
        btnIngresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String documentoInput = txtDocumento.getText().trim();
                String contrasenaInput = new String(txtContrasena.getPassword()).trim();

                if (documentoInput.isEmpty() || contrasenaInput.isEmpty()) {
                    JOptionPane.showMessageDialog(null,
                            "Por favor, complete todos los campos obligatorios.",
                            "Advertencia de Control",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Deshabilitar botones mientras carga
                btnIngresar.setEnabled(false);
                btnSalir.setEnabled(false);
                btnIngresar.setText("Conectando...");

                // SwingWorker ejecuta la API en un hilo separado
                SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {

                    @Override
                    protected String doInBackground() throws Exception {
                        // ✅ Esto corre en hilo secundario, NO congela la UI
                        String respuesta = Conexion.enviarPeticionLoginAPI(documentoInput, contrasenaInput);
                        System.out.println("Respuesta: [" + respuesta + "]");
                        return respuesta;
                    }

                    @Override
                    protected void done() {
                        // ✅ Esto corre de vuelta en el EDT, seguro para la UI
                        try {
                            String respuestaAPI = get(); // Obtiene el resultado del doInBackground

                            if (respuestaAPI.equals("ERROR")) {
                                JOptionPane.showMessageDialog(Login.this,
                                        "Usuario o contraseña incorrectos.",
                                        "Error de Autenticación",
                                        JOptionPane.ERROR_MESSAGE);
                                txtDocumento.setText("");
                                txtContrasena.setText(null);
                                txtDocumento.requestFocus();

                            } else if (respuestaAPI.startsWith("SANCIONADO:")) {
                                String motivo = respuestaAPI.replace("SANCIONADO:", "");
                                JOptionPane.showMessageDialog(null,
                                        "Cuenta Sancionada:\n" + motivo,
                                        "Acceso Restringido",
                                        JOptionPane.WARNING_MESSAGE);

                            } else {
                                // Aquí viene algo como "1:1" o "2:14"
                                String[] partes = respuestaAPI.split(":");
                                String idRol = partes[0];      // "1", "2" o "3"
                                String idUsuario = partes.length > 1 ? partes[1] : "";  // por ahora no lo usamos

                                JOptionPane.showMessageDialog(null,
                                        "¡Acceso concedido! Bienvenido al sistema.");

                                // --- CONTROL DE CLAVE POR DEFECTO (doc == contraseña) ---
                                if (documentoInput.equals(contrasenaInput)) {
                                    JOptionPane.showMessageDialog(Login.this,
                                            "Por seguridad, debe cambiar su contraseña antes de continuar.",
                                            "Cambio obligatorio de contraseña",
                                            JOptionPane.INFORMATION_MESSAGE);

                                    // Pedimos la nueva clave
                                    String nuevaClave = JOptionPane.showInputDialog(
                                            Login.this,
                                            "Ingrese su nueva contraseña:",
                                            "Cambio de contraseña",
                                            JOptionPane.PLAIN_MESSAGE
                                    );

                                    // Si el usuario canceló o dejó vacío, volvemos al login
                                    if (nuevaClave == null || nuevaClave.trim().isEmpty()) {
                                        JOptionPane.showMessageDialog(Login.this,
                                                "Operación cancelada. La contraseña no ha sido modificada.",
                                                "Cambio cancelado",
                                                JOptionPane.WARNING_MESSAGE);
                                        txtContrasena.setText(null);
                                        return;
                                    }

                                    // Llamamos a la API para cambiar la clave
                                    String resultadoCambio = Conexion.cambiarClaveAPI(documentoInput, nuevaClave.trim());

                                    if ("EXITO".equalsIgnoreCase(resultadoCambio)) {
                                        JOptionPane.showMessageDialog(Login.this,
                                                "Contraseña actualizada con éxito. Vuelva a iniciar sesión.",
                                                "Cambio realizado",
                                                JOptionPane.INFORMATION_MESSAGE);
                                    } else {
                                        JOptionPane.showMessageDialog(Login.this,
                                                "No se pudo actualizar la contraseña. Intente nuevamente.",
                                                "Error en el cambio",
                                                JOptionPane.ERROR_MESSAGE);
                                    }

                                    // Limpiamos y volvemos al login
                                    txtContrasena.setText(null);
                                    txtDocumento.requestFocus();
                                    return; // MUY IMPORTANTE: no seguir a abrir los menús
                                }



                                if (idRol.equals("1")) { // Administrador
                                    Login.this.setVisible(false);
                                    new MenuAdministrador().setVisible(true);
                                    Login.this.dispose();

                                } else if (idRol.equals("2")) { // Docente
                                    Login.this.setVisible(false);
                                    JOptionPane.showMessageDialog(null,
                                            "¡Bienvenido al Panel Docente!",
                                            "Acceso Concedido",
                                            JOptionPane.INFORMATION_MESSAGE);
                                    new MenuDocente(documentoInput).setVisible(true);
                                    Login.this.dispose();

                                } else if (idRol.equals("3")) { // Alumno
                                    Login.this.setVisible(false);
                                    new MenuAlumno(documentoInput).setVisible(true);
                                    Login.this.dispose();
                                }
                            }


                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null,
                                    "Error de comunicación con el servidor: " + ex.getMessage(),
                                    "Error de Red",
                                    JOptionPane.ERROR_MESSAGE);
                        } finally {
                            // Re-habilitar botones siempre al terminar
                            btnIngresar.setEnabled(true);
                            btnSalir.setEnabled(true);
                            btnIngresar.setText("Ingresar");
                        }
                    }
                };

                worker.execute(); // ✅ Lanza el hilo sin bloquear
            }
        });


        // --- MÓDULO 2.1.1: Simetría Rígida de Botones ---
        java.awt.Dimension dimensionSimetrica = new java.awt.Dimension(120, 35);
        btnIngresar.setPreferredSize(dimensionSimetrica);
        btnSalir.setPreferredSize(dimensionSimetrica);
    }
}

