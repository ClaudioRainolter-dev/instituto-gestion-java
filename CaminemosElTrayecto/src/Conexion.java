import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Conexion {
    // La URL base apuntando rígidamente a la subcarpeta de accesos en tu XAMPP
    private static final String URL_LOGIN = "http://localhost/Instituto_Api/acceso/login.php";

    // --- MÓDULO JAVA-CON.1: Petición Síncrona de Autenticación sin Bucles ---
    public static String enviarPeticionLoginAPI(String documento, String contrasena) throws Exception {
        String parametros = "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8) +
                "&contrasena=" + URLEncoder.encode(contrasena, StandardCharsets.UTF_8);

        URL url = new URL(URL_LOGIN + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // Fijamos un tiempo de espera límite para que la red no se cuelgue eternamente
        con.setConnectTimeout(4000);
        con.setReadTimeout(4000);

        // Capturamos la respuesta del servidor de forma directa y blindada
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder respuesta = new StringBuilder();

            // Leemos el bloque completo de la respuesta de una sola vez sin bucles infinitos
            char[] buffer = new char[1024];
            int bytesLeidos;
            while ((bytesLeidos = br.read(buffer)) != -1) {
                respuesta.append(buffer, 0, bytesLeidos);
            }

            con.disconnect();
            return respuesta.toString().trim();
        }
    }



    public Connection con; // Creamos la variable de tipo conexión para usarla después
    public void conectar() throws SQLException {
        String driver = "com.mysql.cj.jdbc.Driver";// Guardamos el driver en una variable
        String url = "jdbc:mysql://localhost:3306/instituto_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        // Guardamos la ruta de la base de datos (revisá después el nombre)
        String user = "root";// Guardamos usuario por defecto
        String password = "ClauNew2026";// Guardamos contraseña por defecto
        try {
            Class.forName(driver);// Buscamos el driver que cargamos en las librerías
            con = DriverManager.getConnection(url, user, password);// Ejecutamos la conex.y la guardamos en la variab 'con'
            if (!con.isClosed()) {// Si la conexión no está cerrada, mostramos el éxito
                System.out.println("Conexión exitosa");
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        } catch (ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }
    }

    // La URL base apuntando rígidamente a la subcarpeta de consultas en tu XAMPP
    private static final String URL_GET_USUARIOS = "http://localhost/Instituto_Api/consultas/usuarios/get_usuarios.php";

    // --- MÓDULO JAVA-CON.2: Petición Síncrona de Lectura de Padrón ---
    public static String obtenerUsuariosAPI() throws Exception {
        // 1. Armamos la URL y encendemos el motor de conexión HTTP (Método GET idéntico al del profesor)
        URL url = new URL(URL_GET_USUARIOS);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // 2. Capturamos el texto estructurado en JSON leyendo la tubería de entrada
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // 3. Cierre y optimización de memoria
        br.close();
        con.disconnect();

        // Retornamos el JSON puro en texto plano hacia el Administrador
        return respuesta.toString().trim();
    }

    public static String cambiarClaveAPI(String documento, String nuevaClave) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/acceso/cambiar_clave.php"
                    + "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8)
                    + "&nueva_clave=" + URLEncoder.encode(nuevaClave, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder respuesta = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    respuesta.append(linea);
                }
                resultado = respuesta.toString().trim(); // debería ser "EXITO"
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }


    // La URL base apuntando rígidamente a la subcarpeta de altas en tu XAMPP
    private static final String URL_INSERT_USUARIO = "http://localhost/Instituto_Api/altas/usuarios/insert_usuario.php";

    // --- MÓDULO JAVA-CON.3: Petición Síncrona de Alta de Cuentas Ampliada ---
    @SuppressWarnings("all") // Bloquea las sugerencias de String Templates de Java 21 y barre el color marron
    public static String insertarUsuarioAPI(String documento, String nombre, String apellido, String usuario, String rol, String correo, String telefono, String identificador) throws Exception {
        // Codificamos los ocho parámetros de forma segura bajo el estándar UTF_8
        String parametros = "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8) +
                "&nombre=" + URLEncoder.encode(nombre, StandardCharsets.UTF_8) +
                "&apellido=" + URLEncoder.encode(apellido, StandardCharsets.UTF_8) +
                "&usuario=" + URLEncoder.encode(usuario, StandardCharsets.UTF_8) +
                "&rol=" + URLEncoder.encode(rol, StandardCharsets.UTF_8) +
                "&correo=" + URLEncoder.encode(correo, StandardCharsets.UTF_8) +
                "&telefono=" + URLEncoder.encode(telefono, StandardCharsets.UTF_8) +
                "&identificador=" + URLEncoder.encode(identificador, StandardCharsets.UTF_8);

        // Armamos la URL completa y encendemos el motor HTTP
        URL url = new URL(URL_INSERT_USUARIO + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // Capturamos la bandeja de respuesta del servidor XAMPP
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // Limpieza de memoria y cierre de canales
        br.close();
        con.disconnect();

        // Retorna "EXITO" o el texto del error enviado por PHP
        return respuesta.toString().trim();
    }

    // La URL base apuntando rígidamente a la subcarpeta de actualizaciones de usuarios en tu XAMPP
    private static final String URL_BLANQUEAR_CLAVE = "http://localhost/Instituto_Api/actualizaciones/usuarios/blanquear_clave.php";

    // --- MÓDULO JAVA-CON.4: Petición Síncrona de Blanqueo de Contraseñas ---
    @SuppressWarnings("all") // Bloquea las sugerencias de String Templates de Java 21 y barre el color marron
    public static String blanquearClaveAPI(String documento) throws Exception {
        // Codificamos el parámetro de forma segura bajo el estándar UTF_8
        String parametros = "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8);

        // Armamos la URL completa y encendemos el motor HTTP
        URL url = new URL(URL_BLANQUEAR_CLAVE + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // Capturamos la bandeja de respuesta del servidor XAMPP
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // Limpieza de memoria y cierre de canales
        br.close();
        con.disconnect();

        // Retorna la cadena de control ("EXITO" o el texto del error)
        return respuesta.toString().trim();
    }
    // La URL base apuntando rígidamente a la subcarpeta de actualizaciones de usuarios en tu XAMPP
    private static final String URL_SANCIONAR_CUENTA = "http://localhost/Instituto_Api/actualizaciones/usuarios/sancionar_cuenta.php";

    // --- MÓDULO JAVA-CON.5: Petición Síncrona de Sanción de Cuentas ---
    @SuppressWarnings("all") // Bloquea las sugerencias de String Templates de Java 21 y barre el color marron
    public static String sancionarCuentaAPI(String documento, String mensaje) throws Exception {
        // Codificamos ambos parámetros de forma segura bajo el estándar UTF_8
        String parametros = "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8) +
                "&mensaje=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

        // Armamos la URL completa y encendemos el motor HTTP
        URL url = new URL(URL_SANCIONAR_CUENTA + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // Capturamos la bandeja de respuesta del servidor XAMPP
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // Limpieza de memoria y cierre de canales
        br.close();
        con.disconnect();

        // Retorna la cadena de control ("EXITO" o el texto del error)
        return respuesta.toString().trim();
    }

    private static final String URL_UPDATE_USUARIO = "http://localhost/Instituto_Api/actualizaciones/usuarios/update_usuario.php";

    // --- MÓDULO JAVA-CON.6: Petición Síncrona de Actualización de Datos ---
    @SuppressWarnings("all")
    public static String modificarUsuarioAPI(String documento, String nombre, String apellido, String usuario, String correo, String telefono) throws Exception {
        String parametros = "?documento=" + URLEncoder.encode(documento, StandardCharsets.UTF_8) +
                "&nombre=" + URLEncoder.encode(nombre, StandardCharsets.UTF_8) +
                "&apellido=" + URLEncoder.encode(apellido, StandardCharsets.UTF_8) +
                "&usuario=" + URLEncoder.encode(usuario, StandardCharsets.UTF_8) +
                "&correo=" + URLEncoder.encode(correo, StandardCharsets.UTF_8) +
                "&telefono=" + URLEncoder.encode(telefono, StandardCharsets.UTF_8);

        URL url = new URL(URL_UPDATE_USUARIO + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        br.close();
        con.disconnect();
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.7: Petición Síncrona de Lectura de Propuestas ---
    public static String obtenerCursosPropuestosAPI() throws Exception {
        // 1. Armamos la URL local de forma directa y encendemos el motor de conexión HTTP (Método GET)
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_propuestas.php");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // 2. Capturamos el texto estructurado en JSON leyendo la tubería de entrada en UTF-8
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // 3. Cierre de conectores y optimización de memoria
        br.close();
        con.disconnect();

        // Retornamos el JSON puro en texto plano hacia el Administrador
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.8: Petición Síncrona de Cambio de Estado de Curso ---
    @SuppressWarnings("all")
    public static String cambiarEstadoCursoAPI(int idCurso, int idEstado) throws Exception {
        // 1. Armamos los parámetros pegados a la URL de forma síncrona
        String parametros = "?id_curso=" + idCurso + "&id_estado=" + idEstado;

        // 2. Encendemos el motor de conexión HTTP apuntando al endpoint de actualizaciones
        URL url = new URL("http://localhost/Instituto_Api/actualizaciones/cursos/cambiar_estado_curso.php" + parametros);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // 3. Capturamos la bandeja de respuesta del servidor XAMPP en UTF-8
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // 4. Limpieza de memoria y cierre de canales
        br.close();
        con.disconnect();

        // Retorna "EXITO" o el texto del error enviado por PHP
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.9: Petición Síncrona de Lectura de Auditoría ---
    public static String obtenerAuditoriaCursosAPI() throws Exception {
        // 1. Armamos la URL local de forma directa y encendemos el motor de conexión HTTP (Método GET)
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_auditoria_cursos.php");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // 2. Capturamos el texto estructurado en JSON leyendo la tubería de entrada en UTF-8
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // 3. Cierre de conectores y optimización de memoria
        br.close();
        con.disconnect();

        // Retornamos el JSON puro en texto plano hacia el Administrador
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.10: Petición Síncrona de Historial de Curso ---
    public static String obtenerHistorialCursoAPI(int idCurso) throws Exception {
        // 1. Armamos la URL local inyectando el parámetro del curso
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_historial_curso.php?id_curso=" + idCurso);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        // 2. Capturamos el texto estructurado en JSON leyendo en UTF-8
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = br.readLine()) != null) {
            respuesta.append(linea);
        }

        // 3. Cierre de conectores y optimización de memoria
        br.close();
        con.disconnect();

        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.11: Lectura Síncrona de Propuestas por Documento ---
    @SuppressWarnings("all")
    public static String obtenerDocPropuestasAPI(String documentoDocente) throws Exception {
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_doc_propuestas.php?id_docente=" + documentoDocente);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) { respuesta.append(linea); }
        br.close(); con.disconnect();
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.12: Lectura Síncrona de Aulas Activas por Documento ---
    @SuppressWarnings("all")
    public static String obtenerDocActivasAPI(String documentoDocente) throws Exception {
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_aulas_activas.php"
                + "?doc_docente=" + URLEncoder.encode(documentoDocente, StandardCharsets.UTF_8));
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) { respuesta.append(linea); }
        br.close();
        con.disconnect();
        return respuesta.toString().trim();
    }


    // --- MÓDULO JAVA-CON.14: Lectura Síncrona de Cursos Cancelados por Documento ---
    @SuppressWarnings("all")
    public static String obtenerDocCanceladosAPI(String documentoDocente) throws Exception {
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_doc_cancelados.php?id_docente=" + documentoDocente);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) { respuesta.append(linea); }
        br.close(); con.disconnect();
        return respuesta.toString().trim();
    }



    // --- MÓDULO JAVA-CON.15: Envío Síncrono de Nueva Contraseña (RF-06) ---
    @SuppressWarnings("all")
    public static String actualizarClaveBaseDatos(String documento, String nuevaClave) throws Exception {
        // Apuntamos directo a tu subcarpeta real de acciones transaccionales y entidades
        URL url = new URL("http://localhost/Instituto_Api/actualizaciones/usuarios/cambiar_clave_docente.php");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);

        // Empaquetamos los parámetros en formato de texto para el POST de PHP
        String parametros = "documento=" + documento + "&nueva_clave=" + nuevaClave;
        byte[] datos = parametros.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // Despachamos los bytes por la tubería de salida hacia XAMPP
        java.io.OutputStream os = con.getOutputStream();
        os.write(datos); os.flush(); os.close();

        // Capturamos el veredicto del servidor local (EXITO o ERROR)
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) { respuesta.append(linea); }
        br.close(); con.disconnect();
        return respuesta.toString().trim();
    }

    public static String insertarPropuestaDocenteAPI(String docDocente,
                                                     String nombreCurso,
                                                     String descripcion,
                                                     String cupo,
                                                     String correl1,
                                                     String correl2) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/altas/cursos/insert_propuesta.php"
                    + "?doc_docente=" + URLEncoder.encode(docDocente, java.nio.charset.StandardCharsets.UTF_8)
                    + "&nombre=" + URLEncoder.encode(nombreCurso, java.nio.charset.StandardCharsets.UTF_8)
                    + "&descripcion=" + URLEncoder.encode(descripcion, java.nio.charset.StandardCharsets.UTF_8)
                    + "&cupo=" + URLEncoder.encode(cupo, java.nio.charset.StandardCharsets.UTF_8)
                    + "&correlativa1=" + URLEncoder.encode(correl1, java.nio.charset.StandardCharsets.UTF_8)
                    + "&correlativa2=" + URLEncoder.encode(correl2, java.nio.charset.StandardCharsets.UTF_8);

            System.out.println("DEBUG Propuesta - URL llamada: " + urlStr);

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim(); // "EXITO" o "ERROR..."
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.8: Lista de Cursos para Correlativas ---
    public static String obtenerCursosParaCorrelativasAPI() {
        String resultado = "[]";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_cursos_para_correlativas.php");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.13: Lectura Síncrona de Cursos Finalizados por Documento ---
    @SuppressWarnings("all")
    public static String obtenerDocFinalizadosAPI(String documentoDocente) throws Exception {
        URL url = new URL("http://localhost/Instituto_Api/consultas/cursos/get_doc_finalizados.php?id_docente=" + documentoDocente);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder respuesta = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) { respuesta.append(linea); }
        br.close();
        con.disconnect();
        return respuesta.toString().trim();
    }

    // --- MÓDULO JAVA-CON.10: Cierre de Matrícula de Curso por ID --
    public static String cerrarMatriculaAPI(int idCurso) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/actualizaciones/cursos/cerrar_matricula.php"
                    + "?id_curso=" + idCurso;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim(); // "EXITO" o "ERROR: ... / ERROR: NO_HABILITADO"
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.11: Lectura de Actas de Notas para un Curso de Docente ---
    public static String obtenerActasCursoAPI(String docDocente, int idCurso) {
        String resultado = "[]";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/consultas/cursos/get_actas_curso.php"
                    + "?doc_docente=" + URLEncoder.encode(docDocente, StandardCharsets.UTF_8)
                    + "&id_curso=" + idCurso;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.12: Carga de Nota Final de Alumno en un Curso ---
    public static String cargarNotaAPI(String docAlumno, int idCurso, int nota) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/actualizaciones/cursos/cargar_nota.php"
                    + "?doc_alumno=" + URLEncoder.encode(docAlumno, StandardCharsets.UTF_8)
                    + "&id_curso=" + idCurso
                    + "&nota=" + nota;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();  // "EXITO_APROBADO", "EXITO_DESAPROBADO" o "ERROR: ..."
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.13: Finalización de Curso por ID ---
    public static String finalizarCursoAPI(int idCurso) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/actualizaciones/cursos/finalizar_curso.php"
                    + "?id_curso=" + idCurso;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim(); // "EXITO" o "ERROR: ... / ERROR: NO_CERRADO"
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.14: Rehabilitación de Curso por ID ---
    public static String rehabilitarCursoAPI(int idCurso) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/actualizaciones/cursos/rehabilitar_curso.php"
                    + "?id_curso=" + idCurso;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim(); // "EXITO" o "ERROR: ... / ERROR: NO_FINALIZADO"
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.ALU-1: Materias Cursando del Alumno ---
    public static String obtenerAlumnoCursandoAPI(String docAlumno) {
        String resultado = "[]";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/consultas/cursos/get_cursando.php"
                    + "?doc_alumno=" + URLEncoder.encode(docAlumno, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.ALU-2: Materias Aprobadas del Alumno ---
    public static String obtenerAlumnoAprobadasAPI(String docAlumno) {
        String resultado = "[]";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/consultas/cursos/get_aprobadas.php"
                    + "?doc_alumno=" + URLEncoder.encode(docAlumno, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.ALU-3: Oferta de Cursos para el Alumno ---
    public static String obtenerOfertaAlumnoAPI(String docAlumno) {
        String resultado = "[]";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/consultas/cursos/get_oferta.php"
                    + "?doc_alumno=" + URLEncoder.encode(docAlumno, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

    // --- MÓDULO JAVA-CON.ALU-4: Inscripción de Alumno a Curso ---
    public static String inscribirAlumnoAPI(String docAlumno, int idCurso) {
        String resultado = "ERROR";
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            String urlStr = "http://localhost/Instituto_Api/altas/inscripciones/inscribir_alumno.php"
                    + "?doc_alumno=" + URLEncoder.encode(docAlumno, StandardCharsets.UTF_8)
                    + "&id_curso=" + idCurso;

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    sb.append(linea);
                }
                resultado = sb.toString().trim(); // "EXITO" o "ERROR: ... / ERROR: YA_INSCRIPTO"
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return resultado;
    }

}

