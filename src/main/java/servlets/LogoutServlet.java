package servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


/**
 * Servlet que atiende a la ruta /logout
 * Se encarga de eliminar la sessión activa del usuario
 * y redirigirlo a la página de bienvenida
 */
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Recuperar la sesión sin crear una nueva si no existe
        HttpSession sesion = req.getSession(false);

        if (sesion != null) {
            // Invalidar la sesión: borra client, key, dni y todo lo demás
            sesion.invalidate();
        }

        // Redirigir a la bienvenida
        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }
}