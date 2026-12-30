<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servlets.CertificadoAlumnoServlet.LineaCertificado" %>
<%
    String dni = (String) request.getAttribute("dni");
    String nombreAlumno = (String) request.getAttribute("nombreAlumno");
    List<LineaCertificado> lineas =
        (List<LineaCertificado>) request.getAttribute("lineas");
    Double notaMedia = (Double) request.getAttribute("notaMedia");
    String fechaHoy = (String) request.getAttribute("fechaHoy");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Certificado de notas - <%= nombreAlumno %></title>
    <link href="${pageContext.request.contextPath}/CSS/certificadoStyle.css" rel="stylesheet"></link>
</head>
<body>

    <div class="marco">

        <h1>Certificado de notas</h1>
        <p class="subtitulo">Notas OnLine — Expediente académico</p>

        <div class="cabecera-alumno">
            <img class="foto"
                 src="${pageContext.request.contextPath}/alumno/foto?dni=<%= dni %>"
                 alt="Foto del alumno">
            <div class="datos-alumno">
                <h2><%= nombreAlumno %></h2>
                <p><strong>DNI:</strong> <%= dni %></p>
                <p><strong>Fecha de emisión:</strong> <%= fechaHoy %></p>
            </div>
        </div>

        <table>
            <thead>
                <tr>
                    <th>Acrónimo</th>
                    <th>Asignatura</th>
                    <th>Curso</th>
                    <th>Créditos</th>
                    <th class="nota">Nota</th>
                </tr>
            </thead>
            <tbody>
                <% if (lineas == null || lineas.isEmpty()) { %>
                    <tr>
                        <td colspan="5" class="sin-calificar">
                            El alumno no está matriculado en ninguna asignatura.
                        </td>
                    </tr>
                <% } else {
                    for (LineaCertificado l : lineas) { %>
                    <tr>
                        <td><%= l.getAsignatura().getAcronimo() %></td>
                        <td><%= l.getAsignatura().getNombre() %></td>
                        <td><%= l.getAsignatura().getCurso() %>º</td>
                        <td><%= l.getAsignatura().getCreditos() %></td>
                        <td class="nota">
                            <% if (l.isCalificada()) { %>
                                <%= l.getNota() %>
                            <% } else { %>
                                <span class="sin-calificar">Sin calificar</span>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                } %>
            </tbody>
        </table>

        <div class="resumen">
            Nota media:
            <% if (notaMedia == null) { %>
                <span class="sin-calificar">Sin notas calificadas</span>
            <% } else { %>
                <strong><%= String.format("%.2f", notaMedia) %></strong>
            <% } %>
        </div>

        <div class="pie">
            Documento generado automáticamente por la plataforma Notas OnLine.<br>
            Este certificado no tiene validez legal sin la firma del centro.
        </div>

    </div>

    <div class="botones">
        <button onclick="window.print()">Imprimir / Guardar como PDF</button>
        <a href="${pageContext.request.contextPath}/alumno/perfil">Volver al perfil</a>
    </div>

</body>
</html>