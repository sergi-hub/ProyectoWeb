package cliente;

import java.io.IOException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.lang.reflect.Type;
import java.util.List;
import java.net.CookieManager;
import java.net.CookiePolicy;

import com.google.gson.reflect.TypeToken;

import modelos.Alumno;
import modelos.Asignatura;
import modelos.NotaAsignatura;
import modelos.NotaAlumno;
import modelos.Profesor;
import com.google.gson.Gson;

/**
 * Cliente HTTP para comunicarse con la API REST de CentroEducativo. Encapsula
 * todas las peticiones a la API: login, obtención de alumnos, asignaturas y
 * notas. Usa HttpClient (nativo de Java) para las peticiones y Gson para
 * convertir entre JSON y objetos Java. Gestiona automáticamente la cookie de
 * sesión JSESSIONID mediante un CookieManager. Cada instancia mantiene su
 * propia sesión con CentroEducativo, por lo que se crea una por usuario y se
 * guarda en su HttpSession
 */
public class CentroEducativoClient {

	// URL base de la API de CentroEducativooo
	private static final String BASE_URL = "http://localhost:9090/CentroEducativo";

	// Cliente HTTP reutilizable y conversor JSON
	private final HttpClient http;
	private final Gson gson;

	public CentroEducativoClient() {
		// Guarda y reenvía las cookies automáticamente.
		// Así cuando se hace login, te quedas con la JSESSIONID, y en las peticiones
		// siguientes se manda sola.
		CookieManager cookieManager = new CookieManager();
		cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

		// Este cliente lo usaremos para realizar todas las peticiones
		this.http = HttpClient.newBuilder().cookieHandler(cookieManager).build();

		// Conversor de JSON->Java
		this.gson = new Gson();
	}

	// ----------------------------------------------------------
	// LOGIN
	// ----------------------------------------------------------

	/**
	 * Hace login contra CentroEducativo y devuelve la 'key' de sesión. Devuelve
	 * null si las credenciales son inválidas.
	 */
	public String login(String dni, String password) throws IOException, InterruptedException {

		// Se convierte a json el dni y password
		String bodyJson = gson.toJson(new LoginRequest(dni, password));

		// Se crea la petición a /login y en el cuerpo se manda dni y password por POST
		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/login"))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(bodyJson)).build();

		// Se realiza la petición y se almacena la respuesta
		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			return null;
		}

		// Esto es porque si no estamos autorizados o ha salido mal devuelve -1
		String body = response.body().trim();
		if (body.equals("-1") || body.isEmpty()) {
			return null;
		}
		return body;
	}

	// ----------------------------------------------------------
	// Clase interna para serializar el body del login
	// ----------------------------------------------------------

	private static class LoginRequest {
		@SuppressWarnings("unused") // Gson lee los campos por reflexión
		String dni;
		@SuppressWarnings("unused")
		String password;

		LoginRequest(String dni, String password) {
			this.dni = dni;
			this.password = password;
		}
	}

	// ----------------------------------------------------------
//  GET asignaturas de un alumno
// ----------------------------------------------------------

	/**
	 * Devuelve la lista de asignaturas en las que está matriculado el alumno.
	 * Devuelve null si hay error (key inválida, alumno no existe, etc.).
	 */
	public List<NotaAsignatura> getNotasDeAlumno(String dni, String key) throws IOException, InterruptedException {

		// La ruta es /alumnos/{dni}/asignaturas
		String url = BASE_URL + "/alumnos/" + dni + "/asignaturas?key=" + key;

		// Se hace un GET que devuelve un JSON
		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		// Se envia y almacena respuesta
		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1")) {
			return null;
		}

		/*
		 * TypeToken se usa porque Java borra la información de los genéricos en tiempo
		 * de ejecución (type erasure). Para convertir un JSON array a
		 * List<NotaAsignatura>, Gson necesita saber que la lista es de NotaAsignatura,
		 * y TypeToken conserva ese tipo.
		 */
		Type tipoLista = new TypeToken<List<NotaAsignatura>>() {
		}.getType();
		return gson.fromJson(body, tipoLista);
	}

	// ----------------------------------------------------------
	// GET alumno por DNI
	// ----------------------------------------------------------

	/**
	 * Devuelve los datos de un alumno por su DNI. Devuelve null si no existe o hay
	 * error.
	 */
	public Alumno getAlumno(String dni, String key) throws IOException, InterruptedException {

		// La url es /alumnos/{dni}
		String url = BASE_URL + "/alumnos/" + dni + "?key=" + key;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			System.err.println("[CentroEducativoClient] getAlumno: HTTP " + response.statusCode());
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1") || body.isEmpty()) {
			return null;
		}

		// Devuelve los datos en forma de objeto de la classe Alumno
		return gson.fromJson(body, Alumno.class);
	}

	// ----------------------------------------------------------
	// GET asignatura por acrónimo
	// ----------------------------------------------------------

	/**
	 * Devuelve los datos de una asignatura por su acrónimo. Devuelve null si no
	 * existe o hay error.
	 */
	public Asignatura getAsignatura(String acronimo, String key) throws IOException, InterruptedException {

		// La url es /asignaturas/{acronimo}
		String url = BASE_URL + "/asignaturas/" + acronimo + "?key=" + key;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			System.err.println("[CentroEducativoClient] getAsignatura: HTTP " + response.statusCode());
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1") || body.isEmpty()) {
			return null;
		}

		// Devuelve los datos en forma de objeto de la classe Asignatura
		return gson.fromJson(body, Asignatura.class);
	}

	// ----------------------------------------------------------
//  GET profesor por DNI
// ----------------------------------------------------------

	/**
	 * Devuelve los datos de un profesor por su DNI. Devuelve null si no existe o
	 * hay error.
	 */
	public Profesor getProfesor(String dni, String key) throws IOException, InterruptedException {

		String url = BASE_URL + "/profesores/" + dni + "?key=" + key;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			System.err.println("[CentroEducativoClient] getProfesor: HTTP " + response.statusCode());
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1") || body.isEmpty()) {
			return null;
		}

		return gson.fromJson(body, Profesor.class);
	}

// ----------------------------------------------------------
//  GET asignaturas que imparte un profesor
// ----------------------------------------------------------

	/**
	 * Devuelve las asignaturas impartidas por un profesor. A diferencia de
	 * getNotasDeAlumno, este endpoint sí devuelve los datos completos de cada
	 * asignatura (acrónimo, nombre, curso, cuatrimestre y créditos), por lo que no
	 * hace falta una llamada extra por cada una.
	 */
	public List<Asignatura> getAsignaturasDeProfesor(String dni, String key) throws IOException, InterruptedException {

		String url = BASE_URL + "/profesores/" + dni + "/asignaturas?key=" + key;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			System.err.println("[CentroEducativoClient] getAsignaturasDeProfesor: HTTP " + response.statusCode());
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1")) {
			return null;
		}

		Type tipoLista = new TypeToken<List<Asignatura>>() {
		}.getType();
		return gson.fromJson(body, tipoLista);
	}

// ----------------------------------------------------------
//  GET alumnos matriculados en una asignatura, con sus notas
// ----------------------------------------------------------

	/**
	 * Devuelve la lista de alumnos matriculados en la asignatura indicada con sus
	 * calificaciones. El JSON solo trae el DNI del alumno y la nota; para obtener
	 * nombre y apellidos hay que hacer una llamada adicional a /alumnos/{dni} por
	 * cada uno.
	 */
	public List<NotaAlumno> getAlumnosDeAsignatura(String acronimo, String key)
			throws IOException, InterruptedException {

		String url = BASE_URL + "/asignaturas/" + acronimo + "/alumnos?key=" + key;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Accept", "application/json").GET()
				.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			System.err.println("[CentroEducativoClient] getAlumnosDeAsignatura: HTTP " + response.statusCode());
			return null;
		}

		String body = response.body().trim();
		if (body.equals("-1")) {
			return null;
		}

		Type tipoLista = new TypeToken<List<NotaAlumno>>() {
		}.getType();
		return gson.fromJson(body, tipoLista);
	}

// ----------------------------------------------------------
//  PUT actualizar la nota de un alumno en una asignatura
// ----------------------------------------------------------

	/**
	 * Modifica la nota de un alumno en una asignatura. CentroEducativo solo permite
	 * esta operación si el usuario logueado es profesor de esa asignatura; de lo
	 * contrario devuelve un error. Devuelve true si la operación tuvo éxito.
	 */
	public boolean actualizarNota(String dniAlumno, String acronimo, double nota, String key)
			throws IOException, InterruptedException {

		String url = BASE_URL + "/alumnos/" + dniAlumno + "/asignaturas/" + acronimo + "?key=" + key;

		// El body del PUT es el número directamente, no un objeto JSON
		String bodyJson = String.valueOf(nota);

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type", "application/json")
				.PUT(HttpRequest.BodyPublishers.ofString(bodyJson)).build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200 && response.statusCode() != 201) {
			System.err.println("[CentroEducativoClient] actualizarNota: HTTP " + response.statusCode() + " body='"
					+ response.body() + "'");
			return false;
		}

		String body = response.body().trim();
		if (body.equals("-1")) {
			return false;
		}

		return true;
	}

}