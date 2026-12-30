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
import modelos.NotaAsignatura;


/**
 * Servlet que muestra la lista de asignaturas en las que está matriculado el alumno logueado. 
 * Se ejecuta al pedir /alumno/asignaturas. Recupera de la sesión el cliente y la key que dejó el 
 * AuthFilter, llama a CentroEducativo para obtener el alumno, sus asignaturas matriculadas y 
 * los datos completos de cada una, y pasa todo al JSP asignaturas.jsp para renderizar la vista.
 */
public class AsignaturasAlumnoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
    	
        // 1. Recuperar de sesión los atributos que guardo AuthFilter (client, key, dni)
        HttpSession sesion = req.getSession();
        CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");//el propio cliente con el que ya estamos 				
        String key = (String) sesion.getAttribute("key");									 //logeados y mantiene nuetras sesion
        String dni = (String) sesion.getAttribute("dni");

        // 2. Llamar a la API: datos del alumno
        Alumno alumno;
        List<NotaAsignatura> notas;
        List<Asignatura> asignaturas = new ArrayList<>();

        try {
            alumno = client.getAlumno(dni, key);//obtenemos el alumno
            notas = client.getNotasDeAlumno(dni, key);//obtenemos las notas, aunque esto es nota y acronimo

            // 3. Para cada asignatura matriculada, pedir sus datos completos (evita problemas de seguridad)
            if (notas != null) {
                for (NotaAsignatura n : notas) {
                    Asignatura a = client.getAsignatura(n.getAsignatura(), key);//Le pasamos el acronimo y la key
                    if (a != null) {
                        asignaturas.add(a);
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException("Petición interrumpida", e);
        }

        // 4. Pasar datos al JSP
        req.setAttribute("dni", dni);
        req.setAttribute("nombreAlumno",
                alumno != null ? alumno.getNombreCompleto() : "(desconocido)");
        req.setAttribute("asignaturas", asignaturas);

        // 5. Forward al JSP
        req.getRequestDispatcher("/WEB-INF/jsps/asignaturas.jsp")
           .forward(req, resp);
    }
}