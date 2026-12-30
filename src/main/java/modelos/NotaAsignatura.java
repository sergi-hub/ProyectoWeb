package modelos;

public class NotaAsignatura {
	/**
	 * Representa la relación entre un alumno y una asignatura en la que está matriculado, 
	 * junto con su calificación. Mapea cada elemento del JSON devuelto por el 
	 * endpoint /alumnos/{dni}/asignaturas, que solo aporta el acrónimo de la asignatura y la nota 
	 * (vacía si aún no está calificada). Es una clase distinta de Asignatura porque ese endpoint 
	 * no devuelve los datos completos de la asignatura.
	 * >>>>>>>Su uso principal es para obtener las calificaciones y verificar si esta matriculado en X asignaturas.
	 */
	
    private String asignatura;   
    private String nota;
    
    
	public String getAsignatura() {
		return asignatura;
	}
	public void setAsignatura(String asignatura) {
		this.asignatura = asignatura;
	}
	public String getNota() {
		return nota;
	}
	public void setNota(String nota) {
		this.nota = nota;
	}         
    
}