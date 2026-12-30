package servlets;

import java.io.IOException;
import java.util.List;

import cliente.CentroEducativoClient;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Alumno;
import modelos.Asignatura;
import modelos.NotaAsignatura;

/**
 * Servlet que muestra el detalle de una asignatura concreta de un alumno: 
 * nombre completo, créditos, cuatrimestre, curso y la nota obtenida (si la hay). 
 * Se ejecuta al pedir /alumno/asignatura?asig=XXX. Además de las comprobaciones básicas, 
 * incluye una capa de seguridad programática que verifica que el alumno está realmente 
 * matriculado en la asignatura solicitada, devolviendo 403 Forbidden si intenta acceder 
 * a una asignatura ajena (defensa frente a ataques IDOR
 */
public class DetalleAsignaturaAlumnoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dni = (String) sesion.getAttribute("dni");

        // 2. Leer el parámetro de URL (?asig=DEW)
        String acronimo = req.getParameter("asig");

        if (acronimo == null || acronimo.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/alumno/asignaturas");
            return;
        }

        // 3. Llamar a la API
        Alumno alumno;
        Asignatura asignatura;
        String notaTexto = null;

        try {
            alumno = client.getAlumno(dni, key); //Obtenemos el alumno
            
            List<NotaAsignatura> notas = client.getNotasDeAlumno(dni, key);

            // Buscar si el acrónimo pedido está entre ellas (para evitar problemas de seguridad)
            boolean matriculado = false;
            if (notas != null) {
                for (NotaAsignatura n : notas) {
                    if (n.getAsignatura().equals(acronimo)) {
                        matriculado = true;
                        notaTexto = n.getNota();
                        break;
                    }
                }
            }

            // Si NO está matriculado → acceso denegado
            if (!matriculado) {
                System.err.println("[Seguridad] El alumno " + dni
                        + " intentó acceder a " + acronimo + " sin estar matriculado.");
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No estás matriculado en esa asignatura.");
                return;
            }
            
            //Obtenemos la asignatura con toda la información
            asignatura = client.getAsignatura(acronimo, key);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        // 5. Si la asignatura no existe, volver a la lista
        if (asignatura == null) {
            resp.sendRedirect(req.getContextPath() + "/alumno/asignaturas");
            return;
        }

        // 6. Convertir la nota a Double (si está vacía o es null, se queda null)
        Double nota = null;
        if (notaTexto != null && !notaTexto.isBlank()) {
            try {
                nota = Double.parseDouble(notaTexto);
            } catch (NumberFormatException e) {
                // Si la API devuelve algo raro, lo dejamos como sin nota
                nota = null;
            }
        }

        // 7. Pasar datos al JSP
        req.setAttribute("dni", dni);
        req.setAttribute("nombreAlumno",
                alumno != null ? alumno.getNombreCompleto() : "(desconocido)");
        req.setAttribute("asignatura", asignatura);
        req.setAttribute("nota", nota);

        // 8. Forward al JSP
        req.getRequestDispatcher("/WEB-INF/jsps/detalleAsignatura.jsp")
           .forward(req, resp);
    }
}