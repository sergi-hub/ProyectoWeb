package modelos;

public class Alumno {

	/**
	 * Mapea el JSON devuelto por CentroEducativo en el endpoint /alumnos/{dni}. 
	 * Circula entre el cliente HTTP, los servlets y los JSPs.
	 */
	
    private String dni;
    private String nombre;
    private String apellidos;
    private String password;  // campo recibido de la API pero no utilizado; presente solo para que Gson mapee el JSON completo sin errores

    public Alumno() {
    }

    // Getters
    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getPassword() { return password; }

    // Setters
    public void setDni(String dni) { this.dni = dni; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setPassword(String password) { this.password = password; }

    // Método auxiliar para mostrar el nombre completo
    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }
}