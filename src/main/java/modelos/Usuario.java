package modelos;

public class Usuario {

	/**
	 * Usuario guarda el DNI y la contraseña de un usuario. 
	 * El AuthFilter la usa para su vector de credenciales: 
	 * cuando alguien se loguea en Tomcat, busca su Usuario en 
	 * el mapa y con esos datos hace login en CentroEducativo. 
	 * Es inmutable porque una credencial no cambia.
	 */
	
    private String dni;
    private String password;

    public Usuario(String dni, String password) {
        this.dni = dni;
        this.password = password;
    }

    public String getDni() { return dni; }
    public String getPassword() { return password; }
}