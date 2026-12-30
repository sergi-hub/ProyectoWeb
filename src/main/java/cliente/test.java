package cliente;

import java.util.List;
import modelos.Alumno;
import modelos.Asignatura;
import modelos.NotaAsignatura;

public class test {
    public static void main(String[] args) throws Exception {
        CentroEducativoClient client = new CentroEducativoClient();

        String key = client.login("12345678W", System.getenv("DEMO_PASSWORD"));
        System.out.println("Key: " + key);

        if (key == null) return;

        // 1. Obtener datos del alumno
        Alumno alumno = client.getAlumno("12345678W", key);
        System.out.println("\n--- ALUMNO ---");
        if (alumno != null) {
            System.out.println("DNI:      " + alumno.getDni());
            System.out.println("Nombre:   " + alumno.getNombreCompleto());
        }

        // 2. Obtener notas
        List<NotaAsignatura> notas = client.getNotasDeAlumno("12345678W", key);
        System.out.println("\n--- NOTAS ---");
        if (notas != null) {
            for (NotaAsignatura n : notas) {
                System.out.println("  " + n.getAsignatura() + ": "
                    + (n.getNota().isEmpty() ? "(sin calificar)" : n.getNota()));
            }
        }

        // 3. Obtener datos de una asignatura
        Asignatura asig = client.getAsignatura("DEW", key);
        System.out.println("\n--- ASIGNATURA DEW ---");
        if (asig != null) {
            System.out.println("Acrónimo:     " + asig.getAcronimo());
            System.out.println("Nombre:       " + asig.getNombre());
            System.out.println("Curso:        " + asig.getCurso() + "º");
            System.out.println("Cuatrimestre: " + asig.getCuatrimestre());
            System.out.println("Créditos:     " + asig.getCreditos());
        }
    }
}