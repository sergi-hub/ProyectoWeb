<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="modelos.Asignatura" %>
<%
    // Recoge los datos que nos ha pasado el servlet
    String dni = (String) request.getAttribute("dni");
    String nombreAlumno = (String) request.getAttribute("nombreAlumno");
    List<Asignatura> asignaturas = (List<Asignatura>) request.getAttribute("asignaturas"); //La lista de obj asignatura

    // Variables del hero
    String heroTitulo = "Asignaturas del/la alumn@ " + nombreAlumno;
    String heroSubtitulo = "En esta página se muestran las asignaturas en las que estás matriculad@. Al pulsar en una podrás acceder a tu calificación.";
%>

<%@ include file="/WEB-INF/fragmentos/cabecera.jsp" %>

<%@ include file="/WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">

    <!-- Columna izquierda: lista de asignaturas -->
    <div class="col-md-7">
		<p>
		    <a href="${pageContext.request.contextPath}/alumno/perfil"
		       class="btn btn-outline-primary btn-sm">Ver mi perfil</a>
		</p>
        <% if (asignaturas == null || asignaturas.isEmpty()) { %>

            <p class="text-muted">No estás matriculad@ en ninguna asignatura.</p>

        <% } else { %>

            <ul class="list-unstyled fs-4">
                <% for (Asignatura a : asignaturas) { %>
                    <li class="mb-2">
                        <a href="${pageContext.request.contextPath}/alumno/asignatura?asig=<%= a.getAcronimo() %>">
                            <%= a.getNombre() %>
                        </a>
                    </li>
                <% } %>
            </ul>

        <% } %>

        <p class="mt-4">
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-link">Cerrar sesión</a>
        </p>

    </div>

    <!-- Columna derecha: bloque del grupo -->
    <div class="col-md-5">
        <%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>

</div>

<%@ include file="/WEB-INF/fragmentos/pie.jsp" %>