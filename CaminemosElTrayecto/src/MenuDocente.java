import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;

public class MenuDocente extends JFrame {
    private JPanel panelDocente;
    private JTabbedPane pestanasDocente;
    private JPanel panelPropuestas;
    private JTextField txtNombreCurso;
    private JTextField txtDescricion;
    private JTextField txtTopeAlumnos;
    private JComboBox cboCorrelativa1;
    private JComboBox cboCorrelativa2;
    private JButton btnProponer;
    private JTable tblCursosPropuestos;
    private JScrollPane scrollPropuestas;
    private JPanel panelAulasActivas;
    private JTextField txtIdCursoActivo;
    private JTextField txtNombreCursoActivo;
    private JTextField txtEstadoCursoActivo;
    private JButton btnCerrarMatricula;
    private JButton btnFinalizar;
    private JScrollPane scrollActivos;
    private JTable tblAulasActivas;
    private JPanel panelActas;
    private JTextField txtDocAlumno;
    private JTextField txtNombreAlumno;
    private JTextField txtNotaFinal;
    private JButton btnCargarNota;
    private JScrollPane scrollActas;
    private JTable tblActaNotas;
    private JPanel panelRehabilitacion;
    private JTextField txtIdCursoFinalizado;
    private JTextField txtNombreCursoFinalizado;
    private JTextField txtAlumnosTotales;
    private JTextField txtFechaFinalizacion;
    private JButton btnRehabilitar;
    private JScrollPane scrollRehabilitar;
    private JTable tblCursosFinalizados;
    private JPanel panelCancelados;
    private JScrollPane scrollCancelados;
    private JTable tblCursosCancelados;

    // --- VARIABLES GLOBALES DE TRINCHERA (MEMORIA DEL MOUSE) ---
    private int idCursoActivoSeleccionado = -1;
    private int idCursoFinalizadoSeleccionado = -1;
    private String docAlumnoSeleccionado = "";
    // Almacena el ID único del profesor que inició sesión en el instituto
    private String documentoDocenteLogueado = "";

    // --- MÓDULO DOC-VIS.1: Constructor Principal Real por Documento ---
    public MenuDocente(String documentoReal) {
        // Almacenamos el documento fidedigno del profesor que inició sesión
        this.documentoDocenteLogueado = documentoReal;

        setContentPane(panelDocente);
        setTitle("Panel de Control - Perfil del Docente");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- MÓDULO DOC-COD.1.1: Inicialización de Grillas Fijas ---
        configurarTablasFijas();

        // --- MÓDULO DOC-COD.1.2: Activación Síncrona de fondo en Hilo Seguro ---
        // Explicación: Creamos un hilo secundario independiente para que las peticiones web
        // a XAMPP corran de fondo sin congelar ni trabar el Login de la pantalla principal.
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Las consultas viajan por red de forma segura en paralelo
                cargarTablaPropuestas();
                cargarTablaAulasActivas();
                cargarTablaCursosFinalizados();
                cargarTablaCursosCancelados();
                cargarCombosCorrelativas();
            }
        }).start(); // Encendemos el motor de fondo de forma inmediata

        // --- MÓDULO DOC-COD.3.2: RECEPTOR DE CLICS EN AULAS ACTIVAS (SOLAPA 2) ---
        tblAulasActivas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = tblAulasActivas.getSelectedRow();
                if (filaSeleccionada == -1) return;

                String idCursoStr = tblAulasActivas.getValueAt(filaSeleccionada, 0).toString();
                String nombreCursoStr = tblAulasActivas.getValueAt(filaSeleccionada, 1).toString();
                String estadoStr = tblAulasActivas.getValueAt(filaSeleccionada, 5).toString();

                idCursoActivoSeleccionado = Integer.parseInt(idCursoStr);

                txtIdCursoActivo.setText(idCursoStr);
                txtNombreCursoActivo.setText(nombreCursoStr);
                txtEstadoCursoActivo.setText(estadoStr);
                cargarActasDeCurso(idCursoActivoSeleccionado);
            }

        });

        // --- MÓDULO DOC-COD.3.1: Acción de Proponer Curso (Solapa 1) ---
        btnProponer.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                // 1. Capturamos y saneamos los campos de entrada
                String nombreCurso = txtNombreCurso.getText().trim();
                String descripcion = txtDescricion.getText().trim();
                String cupoStr     = txtTopeAlumnos.getText().trim();

                // Correlativas: pueden ser "Ninguna" o un texto real
                String correl1 = cboCorrelativa1.getSelectedItem() != null ? cboCorrelativa1.getSelectedItem().toString() : "Ninguna";
                String correl2 = cboCorrelativa2.getSelectedItem() != null ? cboCorrelativa2.getSelectedItem().toString() : "Ninguna";

                // 2. Validaciones mínimas en cliente
                if (nombreCurso.isEmpty() || descripcion.isEmpty() || cupoStr.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor complete Nombre, Descripción y Tope de Alumnos.",
                            "Datos incompletos",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int cupo;
                try {
                    cupo = Integer.parseInt(cupoStr);
                    if (cupo <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "El Tope de Alumnos debe ser un número entero positivo.",
                            "Dato inválido",
                            JOptionPane.WARNING_MESSAGE);
                    txtTopeAlumnos.requestFocus();
                    return;
                }

                // 3. Confirmación antes de impactar en BD
                int confirmacion = JOptionPane.showConfirmDialog(MenuDocente.this,
                        "¿Confirmar el envío de la propuesta del curso:\n\"" + nombreCurso + "\"?",
                        "Confirmar Propuesta",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 4. Despacho síncrono a través de Conexion.java
                try {
                    String respuestaAPI = Conexion.insertarPropuestaDocenteAPI(
                            documentoDocenteLogueado,
                            nombreCurso,
                            descripcion,
                            String.valueOf(cupo),
                            correl1,
                            correl2
                    );

                    System.out.println("DEBUG Propuesta - Respuesta API: [" + respuestaAPI + "]");

                    if ("EXITO".equalsIgnoreCase(respuestaAPI)) {
                        JOptionPane.showMessageDialog(MenuDocente.this,
                                "Propuesta enviada con éxito.",
                                "Operación completada",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Limpiamos formulario
                        txtNombreCurso.setText("");
                        txtDescricion.setText("");
                        txtTopeAlumnos.setText("");
                        cboCorrelativa1.setSelectedItem("Ninguna");
                        cboCorrelativa2.setSelectedItem("Ninguna");

                        // Opcional: resetear correlativas a "Ninguna"
                        // cboCorrelativa1.setSelectedItem("Ninguna");
                        // cboCorrelativa2.setSelectedItem("Ninguna");

                        // Refrescamos tabla de propuestas personales
                        cargarTablaPropuestas();

                    } else {
                        JOptionPane.showMessageDialog(MenuDocente.this,
                                "Error al enviar la propuesta:\n" + respuestaAPI,
                                "Error de servidor",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error de comunicación: " + ex.getMessage(),
                            "Falla de red",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO JAVA-CON.8XX: Lista de Cursos para Correlativas (Docente) ---
        btnCerrarMatricula.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                // 1. Validar que haya curso seleccionado
                if (txtIdCursoActivo.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor seleccione un curso en la tabla Aulas Activas.",
                            "Sin selección",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idCurso = Integer.parseInt(txtIdCursoActivo.getText().trim());
                String estadoActual = txtEstadoCursoActivo.getText().trim();

                // 2. Restringir: solo se puede cerrar si el estado es Habilitado
                if (!estadoActual.equalsIgnoreCase("Habilitado")) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Este curso no está Habilitado.\nNo se puede cerrar la matrícula.",
                            "Operación inválida",
                            JOptionPane.WARNING_MESSAGE);

                    // Limpiar cajas como pediste
                    txtIdCursoActivo.setText("");
                    txtNombreCursoActivo.setText("");
                    txtEstadoCursoActivo.setText("");

                    return;
                }

                // 3. Confirmación
                int confirmacion = JOptionPane.showConfirmDialog(MenuDocente.this,
                        "¿Está seguro que desea CERRAR la matrícula del curso:\n\"" + txtNombreCursoActivo.getText() + "\"?",
                        "Confirmar Cierre de Matrícula",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 4. Llamar a la API
                String respuesta = Conexion.cerrarMatriculaAPI(idCurso);

                if ("EXITO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Matrícula cerrada con éxito.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Limpiar cajas de curso activo
                    txtIdCursoActivo.setText("");
                    txtNombreCursoActivo.setText("");
                    txtEstadoCursoActivo.setText("");

                    // Resetear selección lógica
                    idCursoActivoSeleccionado = -1;

                    // Refrescar tabla de Aulas Activas
                    cargarTablaAulasActivas();

                } else if ("ERROR: NO_HABILITADO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "El curso ya no está en estado Habilitado.\nNo se puede cerrar la matrícula.",
                            "Estado inválido",
                            JOptionPane.WARNING_MESSAGE);

                    // Limpiar cajas
                    txtIdCursoActivo.setText("");
                    txtNombreCursoActivo.setText("");
                    txtEstadoCursoActivo.setText("");

                } else {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error al cerrar matrícula:\n" + respuesta,
                            "Error de servidor",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- MÓDULO DOC-COD.3.3: Carga de Nota Final (Solapa 3) ---
        btnCargarNota.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                // 1. Validar que haya un alumno seleccionado
                String docAlumno = txtDocAlumno.getText().trim();
                if (docAlumno.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor seleccione un alumno en la tabla de Actas.",
                            "Sin selección",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Validar que haya un curso activo seleccionado
                if (idCursoActivoSeleccionado <= 0) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "No hay un curso activo seleccionado.",
                            "Curso no definido",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 3. Validar nota
                String notaStr = txtNotaFinal.getText().trim();
                if (notaStr.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor ingrese una nota.",
                            "Dato faltante",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int nota;
                try {
                    nota = Integer.parseInt(notaStr);
                    if (nota < 0 || nota > 10) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "La nota debe ser un número entero entre 0 y 10.",
                            "Nota inválida",
                            JOptionPane.WARNING_MESSAGE);
                    txtNotaFinal.requestFocus();
                    return;
                }

                // 4. Confirmación
                int confirmacion = JOptionPane.showConfirmDialog(MenuDocente.this,
                        "¿Confirmar la nota " + nota + " para el alumno:\n" + txtNombreAlumno.getText() + "?",
                        "Confirmar Nota",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 5. Llamar a la API
                String respuesta = Conexion.cargarNotaAPI(docAlumno, idCursoActivoSeleccionado, nota);

                if ("EXITO_APROBADO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Nota cargada. El alumno ha sido APROBADO.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                } else if ("EXITO_DESAPROBADO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Nota cargada. El alumno ha sido DESAPROBADO y su inscripción fue eliminada.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                } else {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error al cargar la nota:\n" + respuesta,
                            "Error de servidor",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 6. Refrescar tabla de actas y limpiar campos
                cargarActasDeCurso(idCursoActivoSeleccionado);
                txtDocAlumno.setText("");
                txtNombreAlumno.setText("");
                txtNotaFinal.setText("");
            }
        });

        tblActaNotas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tblActaNotas.getSelectedRow();
                if (fila == -1) return;

                String doc = tblActaNotas.getValueAt(fila, 0).toString();
                String nombre = tblActaNotas.getValueAt(fila, 1).toString();

                txtDocAlumno.setText(doc);
                txtNombreAlumno.setText(nombre);
            }
        });

        // --- MÓDULO DOC-COD.3.4: Finalización de Curso (Solapa 2) ---
        btnFinalizar.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                // 1. Validar que haya curso seleccionado
                if (idCursoActivoSeleccionado <= 0) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor seleccione un curso en la tabla Aulas Activas.",
                            "Sin selección",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String estadoActual = txtEstadoCursoActivo.getText().trim();

                // 2. Solo se puede finalizar si está Cerrado (ya no se inscribe nadie)
                if (!estadoActual.equalsIgnoreCase("Cerrado")) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Solo puede finalizar cursos en estado CERRADO.\nCierre la matrícula antes de finalizar.",
                            "Estado inválido",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 3. Consultar si aún hay alumnos Cursando usando la misma API de actas
                try {
                    String json = Conexion.obtenerActasCursoAPI(documentoDocenteLogueado, idCursoActivoSeleccionado);
                    org.json.JSONArray registros = new org.json.JSONArray(json);

                    if (registros.length() > 0) {
                        // Aún hay alumnos Cursando
                        JOptionPane.showMessageDialog(MenuDocente.this,
                                "Aún tiene alumnos sin nota en este curso.\n" +
                                        "Por favor termine de calificar en la solapa 'Actas de Notas' antes de finalizar.",
                                "Calificación incompleta",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error al verificar actas: " + ex.getMessage(),
                            "Falla de red",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 4. Confirmación final
                int confirmacion = JOptionPane.showConfirmDialog(MenuDocente.this,
                        "¿Está seguro que desea FINALIZAR el curso:\n\"" + txtNombreCursoActivo.getText() + "\"?",
                        "Confirmar Finalización",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 5. Llamada a la API de finalización (sin JDBC directo)
                String respuesta = Conexion.finalizarCursoAPI(idCursoActivoSeleccionado);

                if ("EXITO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Curso finalizado con éxito.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Limpiar campos de curso activo
                    txtIdCursoActivo.setText("");
                    txtNombreCursoActivo.setText("");
                    txtEstadoCursoActivo.setText("");

                    // Refrescar tablas
                    cargarTablaAulasActivas();
                    cargarTablaCursosFinalizados();

                    // Limpiar actas
                    DefaultTableModel modeloActas = (DefaultTableModel) tblActaNotas.getModel();
                    modeloActas.setRowCount(0);
                    txtDocAlumno.setText("");
                    txtNombreAlumno.setText("");
                    txtNotaFinal.setText("");

                } else if ("ERROR: NO_CERRADO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "El curso ya no está en estado CERRADO.\nActualice la vista y verifique.",
                            "Estado inválido",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error al finalizar el curso:\n" + respuesta,
                            "Error de servidor",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        // --- MÓDULO DOC-COD.3.6: Selección de Curso Finalizado (Solapa 4) ---
        tblCursosFinalizados.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tblCursosFinalizados.getSelectedRow();
                if (fila == -1) return;

                String idCursoStr   = tblCursosFinalizados.getValueAt(fila, 0).toString();
                String nombreCurso  = tblCursosFinalizados.getValueAt(fila, 1).toString();
                String alumnosTot   = tblCursosFinalizados.getValueAt(fila, 3).toString();
                String fechaFin     = tblCursosFinalizados.getValueAt(fila, 4).toString();

                txtIdCursoFinalizado.setText(idCursoStr);
                txtNombreCursoFinalizado.setText(nombreCurso);
                txtAlumnosTotales.setText(alumnosTot);
                txtFechaFinalizacion.setText(fechaFin);
            }
        });


        // --- MÓDULO DOC-COD.3.5: Rehabilitación de Curso Finalizado (Solapa 4) ---
        btnRehabilitar.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                // 1. Validar que haya un curso finalizado seleccionado
                String idCursoStr = txtIdCursoFinalizado.getText().trim();
                if (idCursoStr.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Por favor seleccione un curso en la tabla de Cursos Finalizados.",
                            "Sin selección",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int idCurso = Integer.parseInt(idCursoStr);

                // 2. Confirmación
                int confirmacion = JOptionPane.showConfirmDialog(MenuDocente.this,
                        "¿Está seguro que desea REHABILITAR el curso:\n\"" + txtNombreCursoFinalizado.getText() + "\"?",
                        "Confirmar Rehabilitación",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                // 3. Llamar a la API de rehabilitación
                String respuesta = Conexion.rehabilitarCursoAPI(idCurso);

                if ("EXITO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Curso rehabilitado con éxito.\nVuelve al estado HABILITADO.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                    // 4. Limpiar campos de la solapa 4
                    txtIdCursoFinalizado.setText("");
                    txtNombreCursoFinalizado.setText("");
                    txtAlumnosTotales.setText("");
                    txtFechaFinalizacion.setText("");

                    // 5. Refrescar tablas
                    cargarTablaCursosFinalizados(); // vuelve a cargar Finalizados
                    cargarTablaAulasActivas();      // el curso rehabilitado debe aparecer como Habilitado

                } else if ("ERROR: NO_FINALIZADO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "El curso ya no está en estado FINALIZADO.\nActualice la vista y verifique.",
                            "Estado inválido",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(MenuDocente.this,
                            "Error al rehabilitar el curso:\n" + respuesta,
                            "Error de servidor",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });


    }

    private void configurarTablasFijas() {
        // Cabecera Solapa 1: Expandida de forma fidedigna a 6 columnas
        tblCursosPropuestos.setModel(new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Descripción", "Tope Alumnos", "Correlativas", "Fecha de Envío"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });


        // Cabecera Solapa 2: Saneada milimétricamente a 7 columnas según tu hoja de control
        tblAulasActivas.setModel(new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Tope Alumnos", "Inscriptos", "Correlativas", "Estado Actual", "Fecha"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });


        // Cabecera Solapa 3
        tblActaNotas.setModel(new DefaultTableModel(
                new Object[]{"Documento", "Alumno", "Condición", "Nota"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });

        // Cabecera Solapa 4
        tblCursosFinalizados.setModel(new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Descripción", "Alumnos Totales", "Fecha Finalización"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });

        // Cabecera Solapa 5
        tblCursosCancelados.setModel(new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Descripción", "Fecha de Cancelación"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });
    }

    // --- MÓDULO DOC-COD.2.1: Consumo de la Vista de Propuestas Personales ---
    private void cargarTablaPropuestas() {
        try {
            // 1. Invocamos el puente de red síncrono enviando el ID del docente logueado
            String jsonRespuesta = Conexion.obtenerDocPropuestasAPI(documentoDocenteLogueado);

            // 2. Apuntamos al modelo de la grilla de la solapa 1 y barremos los residuos viejos
            DefaultTableModel modelo = (DefaultTableModel) tblCursosPropuestos.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano recibido en un arreglo estructurado de JSON
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos el arreglo fila por fila para inyectar los datos en el monitor
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Mapeamos los alias fidedignos de la vista SQL doc_cursos_propuestos_vw (6 columnas)
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                 // Columna 0: ID Curso
                        fila.optString("Materia", ""),        // Columna 1: Nombre de la materia
                        fila.optString("Descripción", ""),    // Columna 2: Detalle del curso
                        fila.optInt("Cupo", 0),               // Columna 3: Tope de alumnos
                        fila.optString("Correlativas", ""),   // Columna 4: ¡INYECCIÓN CRUCIAL DE CORRELATIVAS DE TRINCHERA!
                        fila.optString("Fecha", "")           // Columna 5: Fecha y hora de envío
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al sincronizar propuestas: " + ex.getMessage(), "Desvío de Red", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO DOC-COD.2.2: Consumo de la Vista de Aulas Activas ---
    private void cargarTablaAulasActivas() {
        try {
            // 1. Invocamos el puente de red síncrono enviando el ID del docente logueado
            String jsonRespuesta = Conexion.obtenerDocActivasAPI(documentoDocenteLogueado);


            // 2. Apuntamos al modelo de la grilla de la solapa 2 (tblAulasActivas) y barremos residuos
            DefaultTableModel modelo = (DefaultTableModel) tblAulasActivas.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano recibido en un arreglo estructurado de JSON
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos el arreglo fila por fila para inyectar las 7 columnas reales en el monitor
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Mapeamos los alias fidedignos de la vista SQL doc_aulas_activas_vw
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                 // Columna 0: ID Curso
                        fila.optString("Materia", ""),        // Columna 1: Nombre de la materia
                        fila.optInt("Cupo", 0),               // Columna 2: Tope máximo de alumnos (Tope Alumnos)
                        fila.optInt("Inscriptos", 0),         // Columna 3: Conteo real de alumnos cursando
                        fila.optString("Correlativas", ""),   // Columna 4: Lista de requisitos previos
                        fila.optString("Estado", ""),         // Columna 5: Estado actual (Habilitado o Cerrado)
                        fila.optString("Fecha", "")           // Columna 6: Fecha del último cambio de estado
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al sincronizar aulas activas: " + ex.getMessage(), "Desvío de Red", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO DOC-COD.2.4: Consumo de la Vista de Cursos Finalizados ---
    private void cargarTablaCursosFinalizados() {
        try {
            // 1. Invocamos el puente de red síncrono enviando el ID del docente logueado
            String jsonRespuesta = Conexion.obtenerDocFinalizadosAPI(documentoDocenteLogueado);


            // 2. Apuntamos al modelo de la grilla de la solapa 4 (tblCursosFinalizados) y barremos residuos
            DefaultTableModel modelo = (DefaultTableModel) tblCursosFinalizados.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano recibido en un arreglo de JSON estructurado
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos la matriz fila por fila para inyectar las 5 columnas en el monitor gráfico
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Mapeamos los alias fidedignos de la vista SQL doc_cursos_finalizados_vw
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                       // Columna 0: ID Curso
                        fila.optString("Materia", ""),              // Columna 1: Nombre de la materia
                        fila.optString("Descripción", ""),          // Columna 2: Detalle o descripción
                        fila.optInt("Alumnos_Totales", 0),          // Columna 3: Recuento histórico comercial de alumnos
                        fila.optString("Fecha", "")                 // Columna 4: Fecha y hora de finalización
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al sincronizar cursos finalizados: " + ex.getMessage(), "Desvío de Red", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO DOC-COD.2.5: Consumo de la Vista de Archivo Pasivo de Cancelados ---
    private void cargarTablaCursosCancelados() {
        try {
            // 1. Invocamos el puente de red síncrono enviando el ID del docente logueado
            String jsonRespuesta = Conexion.obtenerDocCanceladosAPI(documentoDocenteLogueado);


            // 2. Apuntamos al modelo de la grilla de la solapa 5 (tblCursosCancelados) y barremos residuos
            DefaultTableModel modelo = (DefaultTableModel) tblCursosCancelados.getModel();
            modelo.setRowCount(0);

            // 3. Convertimos el texto plano recibido en un arreglo de JSON estructurado
            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // 4. Recorremos el arreglo fila por fila para inyectar las 4 columnas históricas en el monitor
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);

                // Mapeamos los alias fidedignos de la vista SQL doc_cursos_cancelados_vw
                modelo.addRow(new Object[]{
                        fila.optInt("ID", 0),                       // Columna 0: ID Curso
                        fila.optString("Materia", ""),              // Columna 1: Nombre de la materia
                        fila.optString("Descripción", ""),          // Columna 2: Detalle o descripción
                        fila.optString("Fecha", "")                 // Columna 3: Fecha y hora de cancelación de la propuesta
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al sincronizar archivo de cancelados: " + ex.getMessage(), "Desvío de Red", JOptionPane.ERROR_MESSAGE);
        }
    }
    // --- MÓDULO DOC-COD.1.3: Poblar Combos de Correlativas ---
    private void cargarCombosCorrelativas() {
        try {
            String jsonRespuesta = Conexion.obtenerCursosParaCorrelativasAPI();

            org.json.JSONArray registros = new org.json.JSONArray(jsonRespuesta);

            // Limpiamos y agregamos "Ninguna" como primera opción
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    cboCorrelativa1.removeAllItems();
                    cboCorrelativa2.removeAllItems();

                    cboCorrelativa1.addItem("Ninguna");
                    cboCorrelativa2.addItem("Ninguna");

                    for (int i = 0; i < registros.length(); i++) {
                        org.json.JSONObject fila = registros.getJSONObject(i);
                        String nombreCurso = fila.optString("nombre", "");
                        cboCorrelativa1.addItem(nombreCurso);
                        cboCorrelativa2.addItem(nombreCurso);
                    }
                }
            });

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar correlativas: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO DOC-COD.2.4xx: Cargar alumnos Cursando en Actas (Solapa 3) ---
    private void cargarActasDeCurso(int idCurso) {
        try {
            String json = Conexion.obtenerActasCursoAPI(documentoDocenteLogueado, idCurso);

            DefaultTableModel modelo = (DefaultTableModel) tblActaNotas.getModel();
            modelo.setRowCount(0);

            org.json.JSONArray registros = new org.json.JSONArray(json);
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);
                modelo.addRow(new Object[]{
                        fila.optString("Documento", ""),
                        fila.optString("Alumno", ""),
                        fila.optString("Condicion", ""),
                        fila.optInt("Nota", 0)
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar actas: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }



}
