package filtros;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Filtro que registra en un fichero persistente todos los accesos a la
 * aplicación. Se aplica a todas las rutas (/*) y por cada petición escribe una
 * línea con fecha, usuario, IP, URI y método HTTP. Es activable/desactivable
 * desde el web.xml mediante el parámetro activo, y la ruta del fichero también
 * se configura ahí.
 */
public class LogsFilter implements Filter {

	private String rutaFichero;
	private boolean activo;

	@Override
	public void init(FilterConfig config) throws ServletException {
		//Se obtienen las rutas especificadas para el fichero log
		String nombreFichero = config.getInitParameter("fichero");
		String subcarpeta = config.getInitParameter("carpetaLogs");
		activo = Boolean.parseBoolean(config.getInitParameter("activo"));

		// Construir la ruta combinando la carpeta base de recursos
		// (definida como context-param) con la subcarpeta de logs.
		String carpetaBase = config.getServletContext().getInitParameter("carpetaBase");
		Path carpetaLogs = Paths.get(carpetaBase, subcarpeta);

		try {
			// Crear /tmp/app/logs/ si no existe. No falla si ya existía.
			Files.createDirectories(carpetaLogs);
		} catch (IOException e) {
			throw new ServletException("No se pudo crear la carpeta de logs: " + carpetaLogs, e);
		}

		rutaFichero = carpetaLogs.resolve(nombreFichero).toString();

		System.out.println("[LogsFilter] Inicializado. Activo: " + activo + ", Fichero: " + rutaFichero);
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
			throws IOException, ServletException {

		// Si el filtro está desactivado, dejar pasar sin hacer nada
		if (!activo) {
			chain.doFilter(req, resp);
			return;
		}

		// Casteamos a HttpServletRequest para acceder a métodos HTTP
		HttpServletRequest httpReq = (HttpServletRequest) req;

		// Construir la línea de log
		String linea = construirLinea(httpReq);

		// Escribir en el fichero (append: añadir al final)
		escribirEnFichero(linea);

		// Dejar pasar la petición al siguiente eslabón (filtro o servlet)
		chain.doFilter(req, resp);
	}

	@Override
	public void destroy() {
		System.out.println("[LogsFilter] Destruido.");
	}

	// ----------------------------------------------------------
	// Métodos auxiliares
	// ----------------------------------------------------------

	private String construirLinea(HttpServletRequest req) {
		// Formato: 2020-06-09T19:38:14.278 prof1 158.11.11.11 Acceso GET
		String timestamp = LocalDateTime.now().toString();
		String usuario = req.getRemoteUser(); // null si no hay sesión
		String ip = req.getRemoteAddr();
		String uri = req.getRequestURI();// No incluye params
		String metodo = req.getMethod();

		if (usuario == null) {
			usuario = "-"; // marca de "sin usuario" para no romper el formato
		}

		return timestamp + " " + usuario + " " + ip + " " + uri + " " + metodo;
	}

	private synchronized void escribirEnFichero(String linea) {
		// 'synchronized' evita que dos peticiones escriban a la vez y se mezclen
		try (PrintWriter writer = new PrintWriter(new FileWriter(rutaFichero, true))) {
			writer.println(linea);
		} catch (IOException e) {
			System.err.println("[LogsFilter] Error al escribir log: " + e.getMessage());
		}
	}
}
