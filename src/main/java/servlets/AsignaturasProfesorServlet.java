package servlets;

import java.io.IOException;
import java.util.List;

import cliente.CentroEducativoClient;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Asignatura;
import modelos.Profesor;

/**
 * Servlet que muestra la lista de asignaturas que imparte el profesor logueado.
 * Atiende /profesor/asignaturas. Recupera de la sesión el cliente y la key
 * preparados por el AuthFilter, consulta CentroEducativo para obtener los
 * datos del profesor y sus asignaturas, y hace forward al JSP correspondiente.
 *
 * A diferencia del flujo de alumno, el endpoint de profesor devuelve las
 * asignaturas completas (nombre, curso, créditos), por lo que basta con una
 * única llamada a la API.
 */
public class AsignaturasProfesorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dni = (String) sesion.getAttribute("dni");

        // 2. Llamar a la API: datos del profesor y sus asignaturas
        Profesor profesor;
        List<Asignatura> asignaturas;

        try {
            profesor = client.getProfesor(dni, key);
            asignaturas = client.getAsignaturasDeProfesor(dni, key);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        // 3. Pasar datos al JSP
        req.setAttribute("dni", dni);
        req.setAttribute("nombreProfesor",
                profesor != null ? profesor.getNombreCompleto() : "(desconocido)");
        req.setAttribute("asignaturas", asignaturas);

        // 4. Forward al JSP
        req.getRequestDispatcher("/WEB-INF/jsps/asignaturasProfesor.jsp")
           .forward(req, resp);
    }
}