package filtros;

import java.io.IOException;

import cliente.CentroEducativoClient;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import util.TomcatUsersReader;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        System.out.println("[AuthFilter] Inicializado.");
    }

    /**
     * El AuthFilter se ejecuta en cada petición a las rutas protegidas (/alumno/* y /profesor/*).
     * La primera de esas peticiones tras el login de Tomcat es la que detecta que no hay key
     * en sesión: entonces lee la contraseña del usuario directamente del tomcat-users.xml,
     * crea el cliente, hace login en CentroEducativo y guarda client, key y dni en la sesión.
     * El resto de peticiones encuentran la key ya guardada y se saltan ese proceso.
     * Esta información durará lo que dure la session (por defecto 30 mins en tomcat).
     * Se asume que la key de CentroEducativo es válida durante toda la sesión web.
     */
    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        // Recupera la sesion (la crea si no existía)
        HttpServletRequest httpReq = (HttpServletRequest) req;
        HttpSession sesion = httpReq.getSession();

        // ¿Ya hicimos login en CentroEducativo en esta sesión?
        String key = (String) sesion.getAttribute("key");

        // Cuando la sesión ya tenga la key guardada, nunca entrará aquí
        if (key == null) {
            // No hay key → primera petición tras login de Tomcat → hacer login en CE

            // Devuelve el usuario con el que se identificó en Tomcat (j_security_check).
            // En este proyecto, login de Tomcat = DNI.
            String dni = httpReq.getRemoteUser();

            // Si llegamos aquí sin usuario logueado en Tomcat es un error
            if (dni == null) {
                System.err.println("[AuthFilter] No hay usuario en Tomcat. Algo va mal.");
                chain.doFilter(req, resp);
                return;
            }

            // Leer la contraseña directamente del tomcat-users.xml.
            // Evita duplicar las credenciales en el código de la aplicación.
            String password = TomcatUsersReader.getPassword(dni);

            if (password == null) {
                System.err.println("[AuthFilter] No se encontró contraseña para " + dni
                        + " en tomcat-users.xml.");
                chain.doFilter(req, resp);
                return;
            }

            // Crear cliente y hacer login en CentroEducativo
            CentroEducativoClient client = new CentroEducativoClient();
            try {
                // Se logea en CentroEducativo con los mismos datos y guarda la key
                String nuevaKey = client.login(dni, password);

                if (nuevaKey == null) {
                    System.err.println("[AuthFilter] Login en CentroEducativo fallido para " + dni);
                    chain.doFilter(req, resp);
                    return;
                }

                // Guardar en sesión: cliente + key + dni
                sesion.setAttribute("client", client);
                sesion.setAttribute("key", nuevaKey);
                sesion.setAttribute("dni", dni);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ServletException("Login interrumpido", e);
            }
        }

        // Dejar pasar al siguiente eslabón (en este caso suele ser un servlet)
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
        System.out.println("[AuthFilter] Destruido.");
    }
}