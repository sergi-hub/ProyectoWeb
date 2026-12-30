<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="modelos.Asignatura" %>
<%
    // Recoge los datos pasados por el servlet
    String dni = (String) request.getAttribute("dni");
    String nombreAlumno = (String) request.getAttribute("nombreAlumno");
    Asignatura asignatura = (Asignatura) request.getAttribute("asignatura");
    Double nota = (Double) request.getAttribute("nota");

    // Variables del hero
    String heroTitulo = asignatura.getNombre();
    String heroSubtitulo = "Calificación de " + nombreAlumno + " (" + dni + ")";
%>

<%@ include file="/WEB-INF/fragmentos/cabecera.jsp" %>

<%@ include file="/WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">

    <!-- Columna izquierda: ficha de la asignatura y nota -->
    <div class="col-md-7">

        <h3>Datos de la asignatura</h3>
        <ul class="list-unstyled">
            <li><strong>Acrónimo:</strong> <%= asignatura.getAcronimo() %></li>
            <li><strong>Curso:</strong> <%= asignatura.getCurso() %>º</li>
            <li><strong>Cuatrimestre:</strong> <%= asignatura.getCuatrimestre() %></li>
            <li><strong>Créditos:</strong> <%= asignatura.getCreditos() %></li>
        </ul>

        <h3 class="mt-4">Calificación</h3>
        <% if (nota == null) { %>
            <p class="text-muted fs-4">Sin calificar</p>
        <% } else { %>
            <p class="display-3 fw-bold text-primary"><%= nota %></p>
        <% } %>

        <p class="text-muted mt-4">
            Lorem ipsum dolor sit amet, consectetur adipiscing elit.
            Aenean commodo ligula eget dolor. Aenean massa.
            Cum sociis natoque penatibus et magnis dis parturient montes,
            nascetur ridiculus muss.
        </p>

        <p class="mt-4">
            <a href="${pageContext.request.contextPath}/alumno/asignaturas" class="btn btn-secondary">
                ← Volver a mis asignaturas
            </a>
        </p>

    </div>

    <!-- Columna derecha: bloque del grupo -->
    <div class="col-md-5">
        <%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>

</div>

<%@ include file="/WEB-INF/fragmentos/pie.jsp" %>