package modelos;

/**
 * Clase modelo (POJO) que representa la relación entre una asignatura
 * y un alumno matriculado en ella, junto con su nota. Mapea cada
 * elemento del JSON devuelto por el endpoint
 * /asignaturas/{acronimo}/alumnos. Solo aporta el DNI del alumno y la
 * nota (vacía si aún no se ha calificado); para obtener nombre y
 * apellidos hay que hacer una llamada adicional a /alumnos/{dni}.
 *
 * Es el equivalente "espejo" de NotaAsignatura: mismas dos columnas
 * pero el campo se llama "alumno" en lugar de "asignatura".
 */
public class NotaAlumno {

    private String alumno;   // DNI del alumno
    private String nota;     // calificación como texto, vacía si sin calificar

    public NotaAlumno() {}

    public String getAlumno() { return alumno; }
    public String getNota() { return nota; }

    public void setAlumno(String alumno) { this.alumno = alumno; }
    public void setNota(String nota) { this.nota = nota; }
}