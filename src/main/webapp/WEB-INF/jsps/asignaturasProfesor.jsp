<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="modelos.Asignatura"%>
<%
String dni = (String) request.getAttribute("dni");
String nombreProfesor = (String) request.getAttribute("nombreProfesor");
List<Asignatura> asignaturas = (List<Asignatura>) request.getAttribute("asignaturas");

String heroTitulo = "Asignaturas de " + nombreProfesor;
String heroSubtitulo = "Grupos que imparte el profesor/a (" + dni + ")";
%>

<%@ include file="/WEB-INF/fragmentos/cabecera.jsp"%>
<%@ include file="/WEB-INF/fragmentos/hero.jsp"%>

<div class="row g-5">

	<!-- Columna izquierda: lista de asignaturas -->
	<div class="col-md-7">

		<h3>Tus asignaturas</h3>

		<%
		if (asignaturas == null || asignaturas.isEmpty()) {
		%>
		<p class="text-muted">No tienes asignaturas asignadas.</p>
		<%
		} else {
		%>
		<ul class="list-group mb-4">
			<%
			for (Asignatura a : asignaturas) {
			%>
			<li
				class="list-group-item d-flex justify-content-between align-items-center">
				<div>
					<a
						href="${pageContext.request.contextPath}/profesor/asignatura?acronimo=<%= a.getAcronimo() %>"
						class="text-decoration-none fw-bold"><%=a.getNombre()%></a> <br>
					<small class="text-muted"> <%=a.getAcronimo()%> &middot;
						Curso <%=a.getCurso()%>º &middot; Cuatrimestre <%=a.getCuatrimestre()%>
						&middot; <%=a.getCreditos()%> ECTS
					</small>
				</div> <a
				href="${pageContext.request.contextPath}/profesor/asignatura?acronimo=<%= a.getAcronimo() %>"
				class="btn btn-primary rounded-pill px-4 fw-bold"> Ver alumnos </a>
			</li>
			<%
			}
			%>
		</ul>
		<%
		}
		%>

		<p>
			<a href="${pageContext.request.contextPath}/logout"
				class="btn btn-outline-secondary">Cerrar sesión</a>
		</p>

	</div>

	<!-- Columna derecha: bloque del grupo -->
	<div class="col-md-5">
		<%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp"%>
	</div>

</div>

<%@ include file="/WEB-INF/fragmentos/pie.jsp"%>