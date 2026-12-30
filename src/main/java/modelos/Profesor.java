package modelos;

/**
 * Clase modelo (POJO) que representa a un profesor. Mapea el JSON
 * del endpoint /profesores/{dni}. La estructura es idéntica a Alumno
 * (DNI, nombre, apellidos), por lo que se duplica para mayor claridad
 * y desacoplamiento entre los dos tipos de usuario.
 */
public class Profesor {

    private String dni;
    private String nombre;
    private String apellidos;
    private String password;  // recibido de la API pero no utilizado

    public Profesor() {}

    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getPassword() { return password; }

    public void setDni(String dni) { this.dni = dni; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setPassword(String password) { this.password = password; }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }
}