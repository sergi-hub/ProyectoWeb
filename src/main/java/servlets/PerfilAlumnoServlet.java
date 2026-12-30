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
import modelos.NotaAsignatura;

/**
 * Servlet que muestra la ficha de perfil del alumno logueado. 
 * Atiende las peticiones a /alumno/perfil. Recupera de la sesión el cliente 
 * y la key preparados por el AuthFilter, consulta CentroEducativo para obtener 
 * los datos del alumno y sus calificaciones, calcula la nota media de las 
 * asignaturas calificadas, y hace forward al JSP perfilAlumno.jsp para renderizar la ficha.
 */
public class PerfilAlumnoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dni = (String) sesion.getAttribute("dni");

        // Llamadas a la API
        Alumno alumno;
        List<NotaAsignatura> notas;

        try {
            alumno = client.getAlumno(dni, key);
            notas = client.getNotasDeAlumno(dni, key);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        // Calcular la nota media (solo de las asignaturas calificadas)
        Double notaMedia = calcularMedia(notas);

        // Construir la cadena de asignaturas matriculadas (acrónimos)
        StringBuilder acronimos = new StringBuilder();
        if (notas != null) {
            for (NotaAsignatura n : notas) {
                if (acronimos.length() > 0) {
                    acronimos.append(", ");
                }
                acronimos.append(n.getAsignatura());
            }
        }

        // Pasar datos al JSP
        req.setAttribute("dni", dni);
        req.setAttribute("nombreAlumno",
                alumno != null ? alumno.getNombreCompleto() : "(desconocido)");
        req.setAttribute("asignaturasMatriculadas", acronimos.toString());
        req.setAttribute("notaMedia", notaMedia);

        // 6. Forward al JSP
        req.getRequestDispatcher("/WEB-INF/jsps/perfilAlumno.jsp")
           .forward(req, resp);
    }

    // ----------------------------------------------------------
    //  Calcula la media de las notas que tienen valor numérico.
    //  Devuelve null si no hay ninguna nota calificada.
    // ----------------------------------------------------------
    private Double calcularMedia(List<NotaAsignatura> notas) {
        if (notas == null || notas.isEmpty()) {
            return null;
        }
        double suma = 0;
        int contador = 0;
        for (NotaAsignatura n : notas) {
            String texto = n.getNota();
            if (texto != null && !texto.isBlank()) {
                try {
                    suma += Double.parseDouble(texto);
                    contador++;
                } catch (NumberFormatException e) {
                    // nota no numérica: se ignora en la media
                }
            }
        }
        if (contador == 0) {
            return null;
        }
        return suma / contador;
    }
}