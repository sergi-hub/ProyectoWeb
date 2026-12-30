package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import cliente.CentroEducativoClient;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Alumno;
import modelos.Asignatura;
import modelos.NotaAlumno;

/**
 * Servlet AJAX que devuelve los datos de un alumno concreto en una
 * asignatura concreta, en formato JSON. Atiende /profesor/ficha
 * con dos parámetros: ?dni=...&acronimo=...
 *
 * Incluye la fotografía del alumno codificada en base64 dentro del
 * propio JSON, de modo que el cliente recibe datos y foto en una
 * única petición HTTP, sin necesidad de una segunda petición al
 * servlet de fotos.
 *
 * Incluye comprobaciones de seguridad: el profesor solo puede
 * consultar datos de alumnos matriculados en asignaturas que imparte.
 */
public class FichaAlumnoJsonServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dniProfesor = (String) sesion.getAttribute("dni");

        // 2. Leer parámetros
        String dniAlumno = req.getParameter("dni");
        String acronimo = req.getParameter("acronimo");

        if (dniAlumno == null || acronimo == null
                || dniAlumno.isBlank() || acronimo.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Faltan parámetros dni o acronimo.");
            return;
        }

        try {
            // 3. Seguridad: el profesor debe impartir esta asignatura
            if (!profesorImparteAsignatura(client, dniProfesor, acronimo, key)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No impartes esa asignatura.");
                return;
            }

            // 4. Seguridad: el alumno debe estar matriculado en esa asignatura
            List<NotaAlumno> alumnos = client.getAlumnosDeAsignatura(acronimo, key);
            NotaAlumno notaAlumno = null;
            if (alumnos != null) {
                for (NotaAlumno na : alumnos) {
                    if (na.getAlumno().equals(dniAlumno)) {
                        notaAlumno = na;
                        break;
                    }
                }
            }
            if (notaAlumno == null) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Ese alumno no pertenece a la asignatura.");
                return;
            }

            // 5. Datos del alumno (nombre y apellidos)
            Alumno alumno = client.getAlumno(dniAlumno, key);
            String nombreCompleto = alumno != null
                    ? alumno.getNombreCompleto()
                    : "(desconocido)";

            // 6. Leer la foto y codificarla en base64
            // La foto viaja en el mismo JSON, evitando una segunda petición HTTP
            String fotoBase64 = leerFotoBase64(dniAlumno);

            // 7. Construir respuesta JSON
            FichaResponse ficha = new FichaResponse(
                    dniAlumno,
                    nombreCompleto,
                    notaAlumno.getNota(),
                    fotoBase64
            );

            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.print(gson.toJson(ficha));
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }
    }

    /**
     * Lee la foto del alumno del disco y la codifica en base64 con el
     * prefijo data URI, lista para usarse directamente como src de un
     * elemento img. Si no existe foto propia, usa la imagen por defecto.
     * Devuelve null si no hay ninguna foto disponible.
     */
    private String leerFotoBase64(String dni) {
        String carpetaBase = getServletContext().getInitParameter("carpetaBase");
        String subcarpeta = getServletContext().getInitParameter("carpetaFotos");
        Path carpeta = Paths.get(carpetaBase, subcarpeta);

        Path rutaFoto = carpeta.resolve(dni + ".jpg");
        if (!Files.exists(rutaFoto)) {
            rutaFoto = carpeta.resolve("default.jpg");
        }
        if (!Files.exists(rutaFoto)) {
            return null;
        }

        try {
            byte[] bytes = Files.readAllBytes(rutaFoto);
            return "data:image/jpeg;base64,"
                    + java.util.Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            System.err.println("[FichaAlumnoJsonServlet] No se pudo leer la foto: "
                    + e.getMessage());
            return null;
        }
    }

    /**
     * Comprueba si el profesor imparte la asignatura indicada.
     */
    private boolean profesorImparteAsignatura(CentroEducativoClient client,
                                              String dniProfesor,
                                              String acronimo,
                                              String key)
            throws IOException, InterruptedException {

        List<Asignatura> impartidas = client.getAsignaturasDeProfesor(dniProfesor, key);
        if (impartidas == null) return false;
        for (Asignatura a : impartidas) {
            if (a.getAcronimo().equals(acronimo)) return true;
        }
        return false;
    }

    /**
     * Estructura de respuesta JSON. Incluye la foto en base64 para
     * que el cliente no necesite hacer una segunda petición al servlet
     * de fotos al cambiar de alumno.
     */
    private static class FichaResponse {
        @SuppressWarnings("unused") String dni;
        @SuppressWarnings("unused") String nombre;
        @SuppressWarnings("unused") String nota;
        @SuppressWarnings("unused") String foto;

        FichaResponse(String dni, String nombre, String nota, String foto) {
            this.dni = dni;
            this.nombre = nombre;
            this.nota = nota;
            this.foto = foto;
        }
    }
}