import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MenuAlumno extends JFrame {
    private JPanel panelAlumno;
    private JTabbedPane pestanasAlumno;
    private JTable tblCursando;
    private JTable tblAprobadas;
    private JTextField txtMateriaOferta;
    private JTextField txtDescripcionOferta;
    private JTextField txtDocenteOferta;
    private JButton btnInscribirse;
    private JTable tblOfertaCursos;
    private JScrollPane scrollCursando;

    private String documentoAlumnoLogueado = "";
    private int idCursoOfertaSeleccionado = -1;

    public MenuAlumno (String documentoReal) {
        this.documentoAlumnoLogueado = documentoReal;

        setContentPane(panelAlumno);
        setTitle("Panel de Control - Perfil del Alumno");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- Configuración de modelos de tabla fijos (sin edición) ---
        tblCursando.setModel(new DefaultTableModel(
                new Object[]{"Materia", "Descripción", "Docente"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });

        tblAprobadas.setModel(new DefaultTableModel(
                new Object[]{"Materia", "Descripción", "Nota", "Fecha de Aprobación"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });

        tblOfertaCursos.setModel(new DefaultTableModel(
                new Object[]{"ID Curso", "Materia", "Descripción", "Correlativas", "Docente"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } });

        // Bloqueamos edición de las cajas superiores de oferta desde código también
        txtMateriaOferta.setEditable(false);
        txtDescripcionOferta.setEditable(false);
        txtDocenteOferta.setEditable(false);

        // Por ahora no agregamos lógica de red ni listeners

        // Cargar solapa 1
        cargarTablaCursando();
        // Cargar solapa 2
        cargarTablaCursando();
        cargarTablaAprobadas();
        // Cargar solapa 3
        cargarTablaOferta();

        // --- MÓDULO ALU-COD.2.1: Selección de Curso en Oferta (Solapa 3) ---
        tblOfertaCursos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            @SuppressWarnings("all")
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tblOfertaCursos.getSelectedRow();
                if (fila == -1) return;

                String idCursoStr  = tblOfertaCursos.getValueAt(fila, 0).toString();
                String materia     = tblOfertaCursos.getValueAt(fila, 1).toString();
                String descripcion = tblOfertaCursos.getValueAt(fila, 2).toString();
                String docente     = tblOfertaCursos.getValueAt(fila, 4).toString();

                idCursoOfertaSeleccionado = Integer.parseInt(idCursoStr);

                txtMateriaOferta.setText(materia);
                txtDescripcionOferta.setText(descripcion);
                txtDocenteOferta.setText(docente);
            }
        });

        // --- MÓDULO ALU-COD.3.1: Inscripción a Curso Seleccionado (Solapa 3) ---
        btnInscribirse.addActionListener(new ActionListener() {
            @Override
            @SuppressWarnings("all")
            public void actionPerformed(ActionEvent e) {

                if (idCursoOfertaSeleccionado <= 0) {
                    JOptionPane.showMessageDialog(MenuAlumno.this,
                            "Por favor seleccione un curso de la tabla de oferta.",
                            "Sin selección",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirmacion = JOptionPane.showConfirmDialog(MenuAlumno.this,
                        "¿Confirmar la inscripción al curso:\n\"" + txtMateriaOferta.getText() + "\"?",
                        "Confirmar Inscripción",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (confirmacion != JOptionPane.YES_OPTION) return;

                String respuesta = Conexion.inscribirAlumnoAPI(documentoAlumnoLogueado, idCursoOfertaSeleccionado);

                if ("EXITO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuAlumno.this,
                            "Inscripción realizada con éxito.",
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Refrescar las tres vistas
                    cargarTablaCursando();
                    cargarTablaAprobadas();
                    cargarTablaOferta();

                    // Limpiar selección
                    idCursoOfertaSeleccionado = -1;
                    txtMateriaOferta.setText("");
                    txtDescripcionOferta.setText("");
                    txtDocenteOferta.setText("");

                } else if ("ERROR: YA_INSCRIPTO".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(MenuAlumno.this,
                            "Ya se encuentra inscripto en este curso.",
                            "Inscripción duplicada",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(MenuAlumno.this,
                            "Error al inscribirse:\n" + respuesta,
                            "Error de servidor",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });



    }
    // --- MÓDULO ALU-COD.1.1: Cargar Materias Cursando (Solapa 1) ---
    private void cargarTablaCursando() {
        try {
            String json = Conexion.obtenerAlumnoCursandoAPI(documentoAlumnoLogueado);

            DefaultTableModel modelo = (DefaultTableModel) tblCursando.getModel();
            modelo.setRowCount(0);

            org.json.JSONArray registros = new org.json.JSONArray(json);
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);
                modelo.addRow(new Object[]{
                        fila.optString("Materia", ""),
                        fila.optString("Descripcion", ""),
                        fila.optString("Docente", "")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar materias cursando: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO ALU-COD.1.2: Cargar Materias Aprobadas (Solapa 2) ---
    private void cargarTablaAprobadas() {
        try {
            String json = Conexion.obtenerAlumnoAprobadasAPI(documentoAlumnoLogueado);

            DefaultTableModel modelo = (DefaultTableModel) tblAprobadas.getModel();
            modelo.setRowCount(0);

            org.json.JSONArray registros = new org.json.JSONArray(json);
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);
                modelo.addRow(new Object[]{
                        fila.optString("Materia", ""),
                        fila.optString("Descripcion", ""),
                        fila.optInt("Nota", 0),
                        fila.optString("FechaAprobacion", "")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar materias aprobadas: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÓDULO ALU-COD.1.3: Cargar Oferta de Cursos (Solapa 3) ---
    private void cargarTablaOferta() {
        try {
            String json = Conexion.obtenerOfertaAlumnoAPI(documentoAlumnoLogueado);

            DefaultTableModel modelo = (DefaultTableModel) tblOfertaCursos.getModel();
            modelo.setRowCount(0);

            org.json.JSONArray registros = new org.json.JSONArray(json);
            for (int i = 0; i < registros.length(); i++) {
                org.json.JSONObject fila = registros.getJSONObject(i);
                modelo.addRow(new Object[]{
                        fila.optInt("ID_Curso", 0),
                        fila.optString("Materia", ""),
                        fila.optString("Descripcion", ""),
                        fila.optString("Correlativas", ""),
                        fila.optString("Docente", "")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar oferta de cursos: " + ex.getMessage(),
                    "Desvío de Red",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


}
