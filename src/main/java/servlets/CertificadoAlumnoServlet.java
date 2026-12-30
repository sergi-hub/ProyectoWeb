package servlets;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
 * Servlet que genera el certificado de notas del alumno logueado.
 * Atiende /alumno/certificado. Recupera de sesión el cliente y la key
 * preparados por el AuthFilter, consulta CentroEducativo para obtener
 * el alumno, sus asignaturas (con nombres completos) y sus notas,
 * calcula la nota media y hace forward al JSP certificadoAlumno.jsp.
 * El JSP está diseñado para imprimirse en papel con estilos @media print.
 */
public class CertificadoAlumnoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Recuperar de sesión lo que dejó el AuthFilter
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
        String key = (String) sesion.getAttribute("key");
        String dni = (String) sesion.getAttribute("dni");

        // 2. Llamar a la API
        Alumno alumno;
        List<NotaAsignatura> notas;
        // Pareja asignatura completa + nota, para mostrar en la tabla
        List<LineaCertificado> lineas = new ArrayList<>();

        try {
            alumno = client.getAlumno(dni, key);
            notas = client.getNotasDeAlumno(dni, key);

            // 3. Para cada asignatura matriculada, pedir sus datos completos
            //    y combinarla con la nota correspondiente
            if (notas != null) {
                for (NotaAsignatura n : notas) {
                    Asignatura a = client.getAsignatura(n.getAsignatura(), key);
                    if (a != null) {
                        lineas.add(new LineaCertificado(a, n.getNota()));
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        // 4. Calcular la nota media de las asignaturas calificadas
        Double notaMedia = calcularMedia(notas);

        // 5. Fecha actual formateada para el certificado
        String fechaHoy = LocalDate.now().format(
                DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es")));

        // 6. Pasar datos al JSP
        req.setAttribute("dni", dni);
        req.setAttribute("nombreAlumno",
                alumno != null ? alumno.getNombreCompleto() : "(desconocido)");
        req.setAttribute("lineas", lineas);
        req.setAttribute("notaMedia", notaMedia);
        req.setAttribute("fechaHoy", fechaHoy);

        // 7. Forward al JSP del certificado
        req.getRequestDispatcher("/WEB-INF/jsps/certificadoAlumno.jsp")
           .forward(req, resp);
    }

    /**
     * Calcula la media de las notas con valor numérico.
     * Devuelve null si no hay ninguna nota calificada.
     */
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
                    // nota no numérica: se ignora
                }
            }
        }
        return contador == 0 ? null : suma / contador;
    }

    /**
     * Clase contenedora interna para emparejar una asignatura con su nota
     * y enviar la lista resultante al JSP de forma cómoda.
     */
    public static class LineaCertificado {
        private final Asignatura asignatura;
        private final String nota;

        public LineaCertificado(Asignatura asignatura, String nota) {
            this.asignatura = asignatura;
            this.nota = nota;
        }
        public Asignatura getAsignatura() { return asignatura; }
        public String getNota() { return nota; }
        public boolean isCalificada() { return nota != null && !nota.isBlank(); }
    }
}