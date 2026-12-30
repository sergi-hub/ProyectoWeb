package modelos;

public class Asignatura {

	/**
	 * Clase modelo que representa una asignatura. 
	 * Es un POJO con los cinco campos que devuelve CentroEducativo. 
	 * Sirve para que Gson pueda convertir el JSON de la API en un objeto Java manejable, 
	 * y para que ese objeto circule entre el cliente HTTP, los servlets y los JSPs
	 */
	
    private String acronimo;
    private String nombre;
    private int curso;
    private String cuatrimestre;
    private double creditos;

    // Constructor sin parámetros
    public Asignatura() {
    }

    // Constructor con todos los campos
    public Asignatura(String acronimo, String nombre, int curso,
                      String cuatrimestre, double creditos) {
        this.acronimo = acronimo;
        this.nombre = nombre;
        this.curso = curso;
        this.cuatrimestre = cuatrimestre;
        this.creditos = creditos;
    }

    // Getters
    public String getAcronimo() {
        return acronimo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCurso() {
        return curso;
    }

    public String getCuatrimestre() {
        return cuatrimestre;
    }

    public double getCreditos() {
        return creditos;
    }

    // Setters
    public void setAcronimo(String acronimo) {
        this.acronimo = acronimo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCurso(int curso) {
        this.curso = curso;
    }

    public void setCuatrimestre(String cuatrimestre) {
        this.cuatrimestre = cuatrimestre;
    }

    public void setCreditos(double creditos) {
        this.creditos = creditos;
    }
}