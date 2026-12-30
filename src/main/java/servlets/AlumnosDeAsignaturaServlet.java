package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cliente.CentroEducativoClient;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Alumno;
import modelos.Asignatura;
import modelos.NotaAlumno;

/**
 * Servlet de carga inicial de la página de alumnos de una asignatura.
 * Atiende /profesor/asignatura?acronimo=XXX. Recupera de la sesión el
 * cliente y la key preparados por el AuthFilter, consulta CentroEducativo
 * para obtener los datos de la asignatura y la lista de alumnos
 * matriculados con sus nombres y notas, y hace forward al JSP
 * alumnosAsignatura.jsp. La navegación entre alumnos y la modificación
 * de notas posterior se hacen mediante AJAX (sin recargar la página),
 * usando otros servlets dedicados.
 *
 * Incluye comprobación de seguridad programática: el profesor solo puede
 * ver asignaturas que imparte (defensa frente a IDOR).
 */
public class AlumnosDeAsignaturaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dni = (String) sesion.getAttribute("dni");

        // 2. Leer el parámetro de URL (?acronimo=DEW)
        String acronimo = req.getParameter("acronimo");
        if (acronimo == null || acronimo.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/profesor/asignaturas");
            return;
        }

        Asignatura asignatura;
        List<FichaAlumno> fichas = new ArrayList<>();
        Double notaMedia = null;

        try {
            // 3. Seguridad programática: comprobar que el profesor imparte esta asignatura
            List<Asignatura> impartidas = client.getAsignaturasDeProfesor(dni, key);
            boolean imparte = false;
            if (impartidas != null) {
                for (Asignatura a : impartidas) {
                    if (a.getAcronimo().equals(acronimo)) {
                        imparte = true;
                        break;
                    }
                }
            }
            if (!imparte) {
                System.err.println("[Seguridad] El profesor " + dni
                        + " intentó acceder a " + acronimo + " sin impartirla.");
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No impartes esa asignatura.");
                return;
            }

            // 4. Datos de la asignatura (para el hero)
            asignatura = client.getAsignatura(acronimo, key);

            // 5. Lista de alumnos matriculados, con sus notas
            List<NotaAlumno> notas = client.getAlumnosDeAsignatura(acronimo, key);

            // 6. Para cada alumno, obtener su nombre completo
            if (notas != null) {
                double suma = 0;
                int contadorNotas = 0;
                for (NotaAlumno na : notas) {
                    Alumno alu = client.getAlumno(na.getAlumno(), key);
                    String nombreCompleto = alu != null
                            ? alu.getNombreCompleto()
                            : "(desconocido)";
                    fichas.add(new FichaAlumno(na.getAlumno(), nombreCompleto, na.getNota()));

                    // Para la media: contar solo notas numéricas
                    if (na.getNota() != null && !na.getNota().isBlank()) {
                        try {
                            suma += Double.parseDouble(na.getNota());
                            contadorNotas++;
                        } catch (NumberFormatException e) {
                            // ignorar notas no numéricas
                        }
                    }
                }
                if (contadorNotas > 0) {
                    notaMedia = suma / contadorNotas;
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        if (asignatura == null) {
            resp.sendRedirect(req.getContextPath() + "/profesor/asignaturas");
            return;
        }

        // 7. Pasar datos al JSP
        req.setAttribute("asignatura", asignatura);
        req.setAttribute("fichas", fichas);
        req.setAttribute("notaMedia", notaMedia);

        // 8. Forward al JSP
        req.getRequestDispatcher("/WEB-INF/jsps/alumnosAsignatura.jsp")
           .forward(req, resp);
    }

    /**
     * Contenedor interno con la información mínima de cada alumno
     * que necesita el JSP para renderizar la lista y la ficha inicial.
     */
    public static class FichaAlumno {
        private final String dni;
        private final String nombre;
        private final String nota;

        public FichaAlumno(String dni, String nombre, String nota) {
            this.dni = dni;
            this.nombre = nombre;
            this.nota = nota;
        }

        public String getDni() { return dni; }
        public String getNombre() { return nombre; }
        public String getNota() { return nota; }
        public boolean isCalificado() { return nota != null && !nota.isBlank(); }
    }
}