package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import cliente.CentroEducativoClient;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Asignatura;
import modelos.NotaAlumno;

/**
 * Servlet AJAX que modifica la nota de un alumno en una asignatura.
 * Atiende /profesor/nota mediante el verbo PUT, con parámetros
 * ?dni=...&acronimo=... y body con la nota numérica.
 *
 * Se invoca desde el JavaScript de la página cuando el profesor edita
 * el campo de nota y sale del mismo. Devuelve la nueva nota media de
 * la asignatura para que el cliente la actualice sin recargar.
 *
 * Incluye comprobaciones de seguridad: el profesor solo puede modificar
 * notas de alumnos en asignaturas que imparte.
 */
public class ActualizarNotaServlet extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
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

        // 3. Leer el body: la nota como número
        String bodyTexto = req.getReader().lines()
                .reduce("", (acc, linea) -> acc + linea)
                .trim();

        if (bodyTexto.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Falta el body con la nota.");
            return;
        }

        double nota;
        try {
            nota = Double.parseDouble(bodyTexto);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "La nota debe ser un número.");
            return;
        }

        if (nota < 0 || nota > 10) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "La nota debe estar entre 0 y 10.");
            return;
        }

        try {
            // 4. Seguridad: el profesor debe impartir la asignatura
            if (!profesorImparte(client, dniProfesor, acronimo, key)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No impartes esa asignatura.");
                return;
            }

            // 5. Seguridad: el alumno debe estar matriculado
            //    (CentroEducativo lo verificará también, pero validamos aquí
            //     por si acaso)
            List<NotaAlumno> alumnos = client.getAlumnosDeAsignatura(acronimo, key);
            boolean matriculado = false;
            if (alumnos != null) {
                for (NotaAlumno na : alumnos) {
                    if (na.getAlumno().equals(dniAlumno)) {
                        matriculado = true;
                        break;
                    }
                }
            }
            if (!matriculado) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Ese alumno no pertenece a la asignatura.");
                return;
            }

            // 6. Llamar a la API para actualizar la nota
            boolean ok = client.actualizarNota(dniAlumno, acronimo, nota, key);
            if (!ok) {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Error al actualizar la nota.");
                return;
            }

            // 7. Recalcular la nota media de la asignatura
            Double nuevaMedia = calcularMedia(client.getAlumnosDeAsignatura(acronimo, key));

            // 8. Responder en JSON con la nueva media
            RespuestaActualizacion respuesta = new RespuestaActualizacion(nota, nuevaMedia);

            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.print(gson.toJson(respuesta));
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }
    }

    private boolean profesorImparte(CentroEducativoClient client,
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

    private Double calcularMedia(List<NotaAlumno> alumnos) {
        if (alumnos == null) return null;
        double suma = 0;
        int contador = 0;
        for (NotaAlumno na : alumnos) {
            String texto = na.getNota();
            if (texto != null && !texto.isBlank()) {
                try {
                    suma += Double.parseDouble(texto);
                    contador++;
                } catch (NumberFormatException e) {
                    // ignorar
                }
            }
        }
        return contador == 0 ? null : suma / contador;
    }

    /**
     * Estructura JSON que se devuelve al cliente tras una actualización.
     */
    private static class RespuestaActualizacion {
        @SuppressWarnings("unused") double notaGuardada;
        @SuppressWarnings("unused") Double notaMedia;

        RespuestaActualizacion(double notaGuardada, Double notaMedia) {
            this.notaGuardada = notaGuardada;
            this.notaMedia = notaMedia;
        }
    }
}