import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;


public class MenuAdministrador extends JFrame {
    private JPanel panelAdministrador;
    private JTabbedPane pestanasAdmin;
    private JTextField txtDocumento;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtUsuario;
    private JComboBox<String> cboRol;
    private JTextField txtSancion;
    private JButton btnRegistrar;
    private JButton btnBlanquear;
    private JButton btnSancionar;
    private JScrollPane scrollCuentas;
    private JTable tblUsuarios;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextField txtIdentificador;
    private JButton btnHabilitarCurso;
    private JButton btnCancelarCurso;
    private JScrollPane scrollPropuesta;
    private JTable tblPropuestas;
    private JButton btnVerHistorial;
    private JTable tblAuditoriaCursos;
    private JButton btnModificar;
    // Variable global para la Fase II
    private int idCursoSeleccionado = -1;
    private int idCursoAuditoriaSeleccionado = -1;

    // --- MÓDULO ADM-VIS.1: Constructor Principal ---
    public MenuAdministrador() {
        setContentPane(panelAdministrador); // Enlace directo con el lienzo gráfico .form
        setTitle("Panel de Control - Administrador del Sistema");
        setSize(800, 600); // Proporción geométrica expandida para albergar las grillas de datos
        setLocationRelativeTo(null); // Centra la ventana en medio del monitor
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Cierre perimetral rígido del proceso

        // --- MÓDULO ADM-COD.1.1: Configuración de la Grilla Compacta ---
        DefaultTableModel modeloTabla = new DefaultTableModel(
                new Object[]{"Documento", "Nombre Completo", "Usuario", "Correo", "Teléfono", "Rol", "Registro Académico", "Estado", "Motivo de Sanción"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Candado: bloquea la edición directa
            }
        };
        tblUsuarios.setModel(modeloTabla);

        // --- MÓDULO ADM-COD.1.4: Configuración de la Grilla de Propuestas Pendientes (Pestaña 2) ---
        DefaultTableModel modeloPropuestas = new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Docente Proponente", "Tope Alumnos", "Descripción"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Candado: bloquea la edición directa sobre las celdas
            }
        };
        tblPropuestas.setModel(modeloPropuestas);

        // --- MÓDULO ADM-COD.1.5: Configuración de la Grilla de Auditoría General (Pestaña 3) ---
        DefaultTableModel modeloAuditoria = new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Docente a Cargo", "Inscriptos / Máximo", "Estado Actual"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Candado: bloquea la edición directa sobre las celdas
            }
        };
        tblAuditoriaCursos.setModel(modeloAuditoria);

        // --- MÓDULO ADM-COD.1.2: Carga Indexada del Selector de Roles ---
        cboRol.removeAllItems();
        cboRol.addItem("Seleccione un Rol...");
        cboRol.addItem("Administrador");
        cboRol.addItem("Docente");
        cboRol.addItem("Alumno");

        // --- MÓDULO ADM-COD.1.3: Activación Síncrona del Padrón ---
        cargarPadronUsuarios();
        cargarPadronPropuestas();
        cargarPadronAuditoria();


        // --- MÓDULO ADM-COD.3: ACCIÓN DE REGISTRAR CUENTA (RF-02 - AMPLIADO) ---
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all") // Apaga advertencias locales cosméticas de IntelliJ
            public void actionPerformed(ActionEvent e) {
                // 1. Raspamos los textos de las cajas superiores de la interfaz UI/UX
                String documentoInput = txtDocumento.getText().trim();
                String nombreInput = txtNombre.getText().trim();
                String apellidoInput = txtApellido.getText().trim();
                String usuarioInput = txtUsuario.getText().trim();
                String rolSeleccionado = (String) cboRol.getSelectedItem();
                String correoInput = txtCorreo.getText().trim();
                String telefonoInput = txtTelefono.getText().trim();
                String identificadorInput = txtIdentificador.getText().trim();

                // 2. Filtro de consistencia local: Validamos campos obligatorios de datos personales
                if (documentoInput.isEmpty() || nombreInput.isEmpty() || apellidoInput.isEmpty() || usuarioInput.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, complete todos los campos de texto obligatorios.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 3. Filtro de consistencia local: Forzamos a elegir un rol válido (No la opción neutra)
                if (rolSeleccionado == null || rolSeleccionado.equals("Seleccione un Rol...")) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione un rol válido para la cuenta.", "Jerarquía Inválida", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 4. Regla de Negocio Polimórfica (Filtro local): Alumno o Docente exigen Identificador Académico (RF-02)
                if (!rolSeleccionado.equals("Administrador") && identificadorInput.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Las cuentas de Alumnos y Docentes requieren obligatoriamente Matrícula o Legajo.", "Identificador Faltante", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // --- REGLA 4: DISYUNTOR DE SEGURIDAD ANTES DEL ALTA (ARRIBA DEL TRY) ---
                int confirmarAlta = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Verificó los datos? El Documento, el Rol y la Matrícula/Legajo serán INMUTABLES una vez creados.\n¿Desea registrar esta cuenta?",
                        "Confirmación de Alta Rígida", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                if (confirmarAlta != JOptionPane.YES_OPTION) return;

                // 5. Despacho síncrono por red a través de la infraestructura de Conexion.java
                try {
                    String respuestaAPI = Conexion.insertarUsuarioAPI(
                            documentoInput, nombreInput, apellidoInput, usuarioInput, rolSeleccionado,
                            correoInput, telefonoInput, identificadorInput
                    );

                    if (respuestaAPI.equals("EXITO")) {
                        // Cartel de éxito alineado con la regla de negocio del RF-02
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "¡Cuenta registrada con éxito!\nContraseña inicial: " + documentoInput, "Alta Completada", JOptionPane.INFORMATION_MESSAGE);

                        // Vaciamos los casilleros de carga para dejarlos libres en el monitor
                        txtDocumento.setText("");
                        txtNombre.setText("");
                        txtApellido.setText("");
                        txtUsuario.setText("");
                        txtCorreo.setText("");
                        txtTelefono.setText("");
                        txtIdentificador.setText("");
                        txtSancion.setText("");
                        cboRol.setSelectedIndex(0);

                        // Hito Crítico Síncrono: Refrescamos la grilla inferior de forma automática sin latencia
                        cargarPadronUsuarios();

                    } else {
                        // Si ocurrió un error (ej: documento o usuario duplicado en MySQL)
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "No se pudo registrar la cuenta:\n" + respuestaAPI, "Error en Servidor", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de red con XAMPP: " + ex.getMessage(), "Falla de Comunicación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO ADM-COD.3.1: ACCIÓN DE MODIFICAR CUENTA ---
        btnModificar.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {
                // 1. Raspamos los textos de las cajas superiores de la interfaz UI/UX
                String documentoInput = txtDocumento.getText().trim();
                String nombreInput = txtNombre.getText().trim();
                String apellidoInput = txtApellido.getText().trim();
                String usuarioInput = txtUsuario.getText().trim();
                String correoInput = txtCorreo.getText().trim();
                String telefonoInput = txtTelefono.getText().trim();

                // 2. Filtro de consistencia local: El documento es obligatorio para saber a quién modificar
                if (documentoInput.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione un usuario de la lista inferior o ingrese un documento válido.", "Documento Requerido", JOptionPane.WARNING_MESSAGE);
                    txtDocumento.requestFocus();
                    return;
                }

                // 3. Filtro de consistencia local: Validamos que los datos básicos no queden vacíos
                if (nombreInput.isEmpty() || apellidoInput.isEmpty() || usuarioInput.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, complete los campos de Nombre, Apellido y Usuario.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Disyuntor de confirmación de ingeniería para resguardar los datos
                int confirmacion = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Está seguro que desea actualizar los datos del documento: " + documentoInput + "?",
                        "Confirmación de Actualización", JOptionPane.YES_NO_OPTION);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 4. Despacho síncrono por red a través de Conexion.java
                try {
                    String respuestaAPI = Conexion.modificarUsuarioAPI(documentoInput, nombreInput, apellidoInput, usuarioInput, correoInput, telefonoInput);

                    if (respuestaAPI.equals("EXITO")) {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "¡Cuenta modificada con éxito en la base de datos!", "Modificación Completada", JOptionPane.INFORMATION_MESSAGE);

                        // Vaciamos los casilleros de carga para dejarlos prolijos
                        txtDocumento.setText("");
                        txtNombre.setText("");
                        txtApellido.setText("");
                        txtUsuario.setText("");
                        txtCorreo.setText("");
                        txtTelefono.setText("");
                        txtIdentificador.setText("");
                        txtSancion.setText("");
                        cboRol.setSelectedIndex(0);

                        // Hito Crítico Síncrono: Refrescamos la grilla inferior devuelta por la Vista SQL
                        cargarPadronUsuarios();

                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "No se pudo modificar la cuenta:\n" + respuestaAPI, "Error en Servidor", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de red con XAMPP: " + ex.getMessage(), "Falla de Comunicación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        // --- MÓDULO ADM-COD.4: ACCIÓN DE BLANQUEAR CLAVE (RF-05) ---
        btnBlanquear.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {
                // 1. Validamos que el operador haya hecho clic en una fila de la tabla
                int filaSeleccionada = tblUsuarios.getSelectedRow();
                if (filaSeleccionada == -1) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione un usuario de la lista inferior.", "Operación Inválida", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Raspamos el valor de la columna 'Documento' (columna índice 1 de la grilla)
                String documentoSeleccionado = tblUsuarios.getValueAt(filaSeleccionada, 0).toString();

                // Cartel de confirmación de ingeniería para evitar blanqueos accidentales
                int confirmacion = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Está seguro que desea blanquear la contraseña del documento: " + documentoSeleccionado + "?",
                        "Confirmación de Seguridad", JOptionPane.YES_NO_OPTION);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 3. Despacho síncrono por red a través de la infraestructura de Conexion.java
                try {
                    String respuestaAPI = Conexion.blanquearClaveAPI(documentoSeleccionado);

                    if (respuestaAPI.equals("EXITO")) {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "¡Contraseña restablecida con éxito!\nAhora es igual al documento.", "Operación Completada", JOptionPane.INFORMATION_MESSAGE);

                        // Refrescamos la grilla para asegurar la consistencia del monitor
                        cargarPadronUsuarios();
                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "Error en el servidor XAMPP:\n" + respuestaAPI, "Error de Operación", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de comunicación: " + ex.getMessage(), "Falla de Red", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO ADM-COD.5: ACCIÓN DE SANCIONAR CUENTA (RF-07) ---
        btnSancionar.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {
                // 1. Validamos que el operador haya seleccionado un usuario de la tabla
                int filaSeleccionada = tblUsuarios.getSelectedRow();
                if (filaSeleccionada == -1) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione un usuario de la lista inferior para sancionar.", "Operación Inválida", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Validamos que se haya redactado el motivo de la penalización
                String mensajeSancion = txtSancion.getText().trim();
                if (mensajeSancion.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, redacte el motivo de la sanción en el campo superior.", "Mensaje Obligatorio", JOptionPane.WARNING_MESSAGE);
                    txtSancion.requestFocus();
                    return;
                }

                // 3. Raspamos el documento de la columna índice 0 de la grilla
                String documentoSeleccionado = tblUsuarios.getValueAt(filaSeleccionada, 0).toString();

                // Disyuntor de confirmación de ingeniería antes de bloquear la cuenta
                int confirmacion = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Está seguro que desea SANCIONAR y restringir el acceso al documento: " + documentoSeleccionado + "?",
                        "Confirmación de Penalización", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 4. Despacho síncrono por red a través de la infraestructura de Conexion.java
                try {
                    String respuestaAPI = Conexion.sancionarCuentaAPI(documentoSeleccionado, mensajeSancion);

                    if (respuestaAPI.equals("EXITO")) {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "Cuenta sancionada con éxito.\nEl acceso ha sido restringido de forma preventiva.", "Operación Completada", JOptionPane.INFORMATION_MESSAGE);

                        // Limpiamos el campo de texto de la sanción tras el éxito
                        txtSancion.setText("");

                        // Refrescamos la grilla de forma síncrona usando la Vista de MySQL
                        cargarPadronUsuarios();
                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "Error en el servidor XAMPP:\n" + respuestaAPI, "Error de Operación", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de comunicación: " + ex.getMessage(), "Falla de Red", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO ADM-COD.2.1: RECEPTOR DE SELECCIÓN EN GRID REFRACTORIZADO ---
        tblUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = tblUsuarios.getSelectedRow();
                if (filaSeleccionada == -1) return;

                // Raspamos las columnas fidedignas de la nueva Vista SQL
                String doc = tblUsuarios.getValueAt(filaSeleccionada, 0).toString();
                String nombreCompleto = tblUsuarios.getValueAt(filaSeleccionada, 1).toString();
                String userReal = tblUsuarios.getValueAt(filaSeleccionada, 2).toString();
                String correoReal = tblUsuarios.getValueAt(filaSeleccionada, 3).toString();
                String telReal = tblUsuarios.getValueAt(filaSeleccionada, 4).toString();
                String rol = tblUsuarios.getValueAt(filaSeleccionada, 5).toString();
                String registroAcad = tblUsuarios.getValueAt(filaSeleccionada, 6).toString();
                String motivoSancion = tblUsuarios.getValueAt(filaSeleccionada, 8).toString();

                String[] partesNombre = nombreCompleto.split(" ", 2);
                String nombre = partesNombre[0];
                String apellido = (partesNombre.length > 1) ? partesNombre[1] : "";

                // Inyección limpia y real en el monitor superior
                txtDocumento.setText(doc);
                txtNombre.setText(nombre);
                txtApellido.setText(apellido);
                txtUsuario.setText(userReal); // <--- Muestra el usuario real de la base de datos
                txtCorreo.setText(correoReal);
                txtTelefono.setText(telReal);

                if (rol.equals("Administrador")) cboRol.setSelectedIndex(1);
                else if (rol.equals("Docente")) cboRol.setSelectedIndex(2);
                else if (rol.equals("Alumno")) cboRol.setSelectedIndex(3);
                else cboRol.setSelectedIndex(0);

                txtIdentificador.setText(registroAcad.equals("N/A") ? "" : registroAcad);
                txtSancion.setText(motivoSancion.equals("Ninguno") ? "" : motivoSancion);
            }
        });

        // --- MÓDULO ADM-COD.2.3: RECEPTOR DE SELECCIÓN EN GRID DE PROPUESTAS ---
        tblPropuestas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = tblPropuestas.getSelectedRow();
                if (filaSeleccionada == -1) return;

                // Raspamos el ID de la materia (Columna 0 de tu grilla de propuestas)
                String idTexto = tblPropuestas.getValueAt(filaSeleccionada, 0).toString();
                idCursoSeleccionado = Integer.parseInt(idTexto);
            }
        });

        // --- MÓDULO ADM-COD.4.1: ACCIÓN DE HABILITAR CURSO (RF-04) ---
        btnHabilitarCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 1. Disyuntor de control local: validamos que haya seleccionado un curso en la grilla
                if (idCursoSeleccionado == -1) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione una materia de la tabla de propuestas.", "Selección Faltante", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Cuadro de diálogo de confirmación de doble factor (Sí/No) para prevenir errores
                int confirmar = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Desea aprobar la propuesta seleccionada y habilitar el curso en el instituto?",
                        "Confirmación de Habilitación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                if (confirmar != JOptionPane.YES_OPTION) return;

                try {
                    // 3. Despacho síncrono al endpoint inyectando el estado 2 (Habilitado)
                    String respuesta = Conexion.cambiarEstadoCursoAPI(idCursoSeleccionado, 2);

                    if (respuesta.equals("EXITO")) {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "El curso ha sido habilitado correctamente.", "Transición Exitosa", JOptionPane.INFORMATION_MESSAGE);

                        // 4. Reseteamos la variable de trinchera y refrescamos la grilla de inmediato
                        idCursoSeleccionado = -1;
                        cargarPadronPropuestas();
                        cargarPadronAuditoria();

                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "Error en el servidor: " + respuesta, "Falla de Persistencia", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de red con XAMPP: " + ex.getMessage(), "Falla de Comunicación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO ADM-COD.4.2: ACCIÓN DE CANCELAR CURSO PROPUESTO (RF-15) ---
        btnCancelarCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 1. Disyuntor de control local: validamos selección
                if (idCursoSeleccionado == -1) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione una materia de la tabla de propuestas.", "Selección Faltante", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Cuadro de diálogo de confirmación estricta
                int confirmar = JOptionPane.showConfirmDialog(MenuAdministrador.this,
                        "¿Está seguro de que desea cancelar de emergencia esta propuesta? Esta acción es irreversible.",
                        "Alerta de Cancelación Rígida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirmar != JOptionPane.YES_OPTION) return;

                try {
                    // 3. Despacho síncrono al endpoint inyectando el estado 5 (Cancelado)
                    String respuesta = Conexion.cambiarEstadoCursoAPI(idCursoSeleccionado, 5);

                    if (respuesta.equals("EXITO")) {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "La propuesta de curso ha sido cancelada.", "Cancelación Completada", JOptionPane.INFORMATION_MESSAGE);

                        // 4. Limpieza de trinchera y refresco instantáneo de la grilla
                        idCursoSeleccionado = -1;
                        cargarPadronPropuestas();    // refresca propuestas
                        cargarPadronAuditoria();    // refresca auditoría general
                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "Error en el servidor: " + respuesta, "Falla de Persistencia", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de red con XAMPP: " + ex.getMessage(), "Falla de Comunicación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO ADM-COD.2.5: RECEPTOR DE SELECCIÓN EN GRID DE AUDITORÍA ---
        tblAuditoriaCursos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = tblAuditoriaCursos.getSelectedRow();
                if (filaSeleccionada == -1) return;

                // Raspamos el ID del curso de auditoría (Columna 0 de tu grilla)
                String idTexto = tblAuditoriaCursos.getValueAt(filaSeleccionada, 0).toString();
                idCursoAuditoriaSeleccionado = Integer.parseInt(idTexto);
            }
        });

        // --- MÓDULO ADM-COD.4.3: ACCIÓN DE MOSTRAR HISTORIAL DE ESTADOS (RF-03) ---
        btnVerHistorial.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 1. Disyuntor de control local: validamos selección
                if (idCursoAuditoriaSeleccionado == -1) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Por favor, seleccione un curso de la tabla de auditoría.", "Selección Faltante", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    // 2. Traemos el JSON estructurado desde la API síncrona
                    String jsonRespuesta = Conexion.obtenerHistorialCursoAPI(idCursoAuditoriaSeleccionado);

                    if (!jsonRespuesta.isEmpty() && !jsonRespuesta.equals("[]")) {
                        org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

                        // 3. Armamos una cadena de texto limpia para mostrar en el cartel flotante
                        StringBuilder historialTexto = new StringBuilder();
                        historialTexto.append("Línea de Tiempo del Curso ID: ").append(idCursoAuditoriaSeleccionado).append("\n\n");

                        for (int i = 0; i < registros.length(); i++) {
                            org.json.JSONObject fila = registros.getJSONObject(i);
                            historialTexto.append("➔ [")
                                    .append(fila.optString("Fecha", ""))
                                    .append("] Estado: ")
                                    .append(fila.optString("Estado", ""))
                                    .append("\n");
                        }

                        // 4. Despachamos el cuadro de diálogo informativo en el monitor
                        JOptionPane.showMessageDialog(MenuAdministrador.this, historialTexto.toString(), "Historial Cronológico de Estados", JOptionPane.INFORMATION_MESSAGE);

                    } else {
                        JOptionPane.showMessageDialog(MenuAdministrador.this, "El curso seleccionado no registra movimientos en la línea de tiempo.", "Historial Vacío", JOptionPane.INFORMATION_MESSAGE);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuAdministrador.this, "Error de red con XAMPP: " + ex.getMessage(), "Falla de Comunicación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });


    }

    // --- MÓDULO ADM-COD.2: Consumo de la Vista de Usuarios Activos ---
    private void cargarPadronUsuarios() {
        try {
            // 1. Invocamos de forma síncrona al puente de red que lee la Vista
            String jsonRespuesta = Conexion.obtenerUsuariosAPI();

            // 2. Apuntamos al modelo actual de la tabla y barremos cualquier residuo previo
            DefaultTableModel modelo = (DefaultTableModel) tblUsuarios.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano en un arreglo estructurado de JSON (Patrón del Profesor)
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos la matriz fila por fila inyectando los datos compactos
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                modelo.addRow(new Object[]{
                        fila.optString("Documento", ""),
                        fila.optString("Nombre Completo", ""),
                        fila.optString("Usuario", ""),
                        fila.optString("Correo", ""),
                        fila.optString("Teléfono", ""),
                        fila.optString("Rol", ""),
                        fila.optString("Registro Académico", ""),
                        fila.optString("Estado", ""),
                        fila.optString("Motivo de Sanción", "")
                });
            }


        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al sincronizar la grilla de usuarios: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    // --- MÓDULO ADM-COD.2.2: Consumo de la Vista de Cursos Propuestos ---
    private void cargarPadronPropuestas() {
        try {
            // 1. Invocamos de forma síncrona al puente de red que lee la Vista de cursos
            String jsonRespuesta = Conexion.obtenerCursosPropuestosAPI();

            // 2. Apuntamos al modelo de la tabla de la pestaña 2 (tblPropuestas) y barremos residuos
            DefaultTableModel modelo = (DefaultTableModel) tblPropuestas.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano en un arreglo estructurado de JSON con tu librería explícita
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos la matriz fila por fila inyectando los datos ordenados según tu constructor
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Enganchamos tus alias de la Vista con el orden exacto de tus columnas en Java
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                 // Columna 0: ID Curso
                        fila.optString("Materia", ""),        // Columna 1: Materia
                        fila.optString("Profesor", ""),       // Columna 2: Docente Proponente
                        fila.optInt("Cupo", 0),               // Columna 3: Tope Alumnos
                        fila.optString("Descripción", "")     // Columna 4: Descripción
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al sincronizar la grilla de propuestas: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO ADM-COD.2.4: Consumo de la Vista de Auditoría General ---
    private void cargarPadronAuditoria() {
        try {
            // 1. Invocamos de forma síncrona al puente de red que lee la Vista de auditoría general
            String jsonRespuesta = Conexion.obtenerAuditoriaCursosAPI();

            // 2. Apuntamos al modelo actual de la tabla de la pestaña 3 (tblAuditoriaCursos) y barremos residuos
            DefaultTableModel modelo = (DefaultTableModel) tblAuditoriaCursos.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano en un arreglo estructurado de JSON con tu librería explícita
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos la matriz fila por fila inyectando los datos ordenados según tu constructor
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Enganchamos los alias de tu Vista con tus 5 columnas de Java
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                 // Columna 0: ID Curso
                        fila.optString("Materia", ""),        // Columna 1: Materia
                        fila.optString("Docente", ""),        // Columna 2: Docente a Cargo
                        "N/A",                                // Columna 3: Inscriptos / Máximo (Blindado robusto)
                        fila.optString("Estado", "")          // Columna 4: Estado Actual
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al sincronizar la grilla de auditoría: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }





}

