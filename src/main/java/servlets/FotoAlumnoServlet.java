package servlets;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet que sirve la fotografía de un alumno. 
 * Atiende las peticiones a /alumno/foto?dni=XXX. 
 * Lee el archivo de imagen correspondiente desde una carpeta del 
 * disco situada fuera del espacio web (cuya ruta se define en web.xml), 
 * y lo devuelve al navegador como contenido binario (no hace el dispatcher/forward tipico a un JSP
 * ya que la peticion es un <img src="alumno/foto....>). 
 * Si el alumno no tiene foto propia, devuelve una imagen por defecto. Incluye una 
 * comprobación de seguridad para que un alumno solo pueda acceder a su propia fotografía.
 */
public class FotoAlumnoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // DNI del usuario logueado (lo dejó el AuthFilter en sesión)
        HttpSession sesion = req.getSession();
        String dniSesion = (String) sesion.getAttribute("dni");

        // DNI solicitado en la URL (?dni=XXX)
        String dniPedido = req.getParameter("dni");

        // Seguridad: un alumno solo puede pedir SU propia foto, por eso se verificará que sea su DNI guardado en sesion
        if (dniPedido == null || !dniPedido.equals(dniSesion)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No puedes acceder a esta foto.");
            return;
        }

     // Componer la ruta absoluta de la foto: carpetaBase + carpetaFotos + dni.jpg
        String carpetaBase = getServletContext().getInitParameter("carpetaBase");
        String subcarpeta = getServletContext().getInitParameter("carpetaFotos");
        Path carpeta = Paths.get(carpetaBase, subcarpeta);

        Path rutaFoto = carpeta.resolve(dniPedido + ".jpg");

        if (!Files.exists(rutaFoto)) {
            rutaFoto = carpeta.resolve("default.jpg");
        }

        // Si tampoco hay foto por defecto, devolver 404
        if (!Files.exists(rutaFoto)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No hay foto disponible.");
            return;
        }

        // Leer los bytes del archivo y escribirlos en la respuesta
        resp.setContentType("image/jpeg");
        byte[] imagen = Files.readAllBytes(rutaFoto);
        try (OutputStream out = resp.getOutputStream()) {
            out.write(imagen);
        }
    }
}