package servlets;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import cliente.CentroEducativoClient;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Asignatura;
import modelos.NotaAlumno;

/**
 * Servlet que sirve la fotografía de un alumno desde el rol profesor. Atiende
 * /profesor/foto?dni=XXX. Lee el archivo de imagen desde la carpeta del disco
 * indicada en web.xml y lo devuelve como contenido binario. Si el alumno no
 * tiene fotografía propia, devuelve la imagen por defecto.
 *
 * Comprobación de seguridad programática (IDOR): un profesor solo puede acceder
 * a la foto de un alumno si ese alumno está matriculado en alguna asignatura
 * que el profesor imparte.
 */
public class FotoAlumnoProfesorServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		// Recuperar de sesión lo que dejó el AuthFilter
		HttpSession sesion = req.getSession();
		CentroEducativoClient client = (CentroEducativoClient) sesion.getAttribute("client");
		String key = (String) sesion.getAttribute("key");
		String dniProfesor = (String) sesion.getAttribute("dni");

		// DNI del alumno solicitado
		String dniAlumno = req.getParameter("dni");

		if (dniAlumno == null || dniAlumno.isBlank()) {
			resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta el parámetro dni.");
			return;
		}

		// Comprobación de seguridad: el alumno tiene que estar en
		// alguna de las asignaturas del profesor.
		try {
			if (!alumnoEsDelProfesor(client, dniProfesor, dniAlumno, key)) {
				System.err.println("[Seguridad] El profesor " + dniProfesor + " intentó ver la foto de " + dniAlumno
						+ " sin tenerlo.");
				resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Ese alumno no pertenece a tus asignaturas.");
				return;
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ServletException("Petición interrumpida", e);
		}

		// Componer la ruta absoluta de la foto: carpetaBase + carpetaFotos + dni.jpg
		String carpetaBase = getServletContext().getInitParameter("carpetaBase");
		String subcarpeta = getServletContext().getInitParameter("carpetaFotos");
		Path carpeta = Paths.get(carpetaBase, subcarpeta);

		Path rutaFoto = carpeta.resolve(dniAlumno + ".jpg");

		if (!Files.exists(rutaFoto)) {
			rutaFoto = carpeta.resolve("default.jpg");
		}
		if (!Files.exists(rutaFoto)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No hay foto disponible.");
			return;
		}

		// 6. Leer los bytes del archivo y escribirlos en la respuesta
		resp.setContentType("image/jpeg");
		byte[] imagen = Files.readAllBytes(rutaFoto);
		try (OutputStream out = resp.getOutputStream()) {
			out.write(imagen);
		}
	}

	/**
	 * Comprueba si el alumno indicado está matriculado en al menos una de las
	 * asignaturas que imparte el profesor. Recorre las asignaturas del profesor y,
	 * en cada una, pide su lista de alumnos.
	 */
	private boolean alumnoEsDelProfesor(CentroEducativoClient client, String dniProfesor, String dniAlumno, String key)
			throws IOException, InterruptedException {

		List<Asignatura> impartidas = client.getAsignaturasDeProfesor(dniProfesor, key);
		if (impartidas == null)
			return false;

		for (Asignatura a : impartidas) {
			List<NotaAlumno> alumnos = client.getAlumnosDeAsignatura(a.getAcronimo(), key);
			if (alumnos != null) {
				for (NotaAlumno na : alumnos) {
					if (na.getAlumno().equals(dniAlumno)) {
						return true;
					}
				}
			}
		}
		return false;
	}
}