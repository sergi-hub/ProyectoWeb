<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="modelos.Asignatura"%>
<%@ page import="servlets.AlumnosDeAsignaturaServlet.FichaAlumno"%>
<%
Asignatura asignatura = (Asignatura) request.getAttribute("asignatura");
List<FichaAlumno> fichas = (List<FichaAlumno>) request.getAttribute("fichas");
Double notaMedia = (Double) request.getAttribute("notaMedia");

String heroTitulo = asignatura.getNombre();
String heroSubtitulo = "Alumnado de la asignatura (" + asignatura.getAcronimo() + ")";
%>

<%@ include file="/WEB-INF/fragmentos/cabecera.jsp"%>
<%@ include file="/WEB-INF/fragmentos/hero.jsp"%>

<div class="row g-5">

	<!-- Columna izquierda: lista de alumnos -->
	<div class="col-md-5">

		<h3>Alumnado matriculado</h3>

		<%
		if (fichas == null || fichas.isEmpty()) {
		%>
		<p class="text-muted">No hay alumnos matriculados en esta
			asignatura.</p>
		<%
		} else {
		%>
		<ul id="listaAlumnos" class="list-group mb-3"
			data-context="${pageContext.request.contextPath}"
			data-acronimo="<%= asignatura.getAcronimo() %>"
			style="max-height: 400px; overflow-y: auto;">
			<%
			for (int i = 0; i < fichas.size(); i++) {
				FichaAlumno f = fichas.get(i);
			%>
			<li
				class="list-group-item list-group-item-action alumno-item <%=i == 0 ? "active" : ""%>"
				data-dni="<%=f.getDni()%>" data-indice="<%=i%>"
				style="cursor: pointer;">
				<div class="d-flex justify-content-between align-items-center">
					<div>
						<strong><%=f.getNombre()%></strong> <br> <small><%=f.getDni()%></small>
					</div>
					<span class="badge bg-secondary nota-badge"> <%=f.isCalificado() ? f.getNota() : "—"%>
					</span>
				</div>
			</li>
			<%
			}
			%>
		</ul>

		<!-- Controles de navegación con flechas -->
		<div class="d-flex justify-content-between mb-3">
			<button id="btnAnterior" class="btn btn-outline-secondary">←
				Anterior</button>
			<button id="btnSiguiente" class="btn btn-outline-secondary">Siguiente
				→</button>
		</div>

		<!-- Nota media de la asignatura -->
		<div class="alert alert-info">
			<strong>Nota media:</strong>
			<%
			if (notaMedia == null) {
			%>
			<span id="notaMedia" class="text-muted">sin calificaciones</span>
			<%
			} else {
			%>
			<span id="notaMedia" class="fw-bold"><%=String.format("%.2f", notaMedia)%></span>
			<%
			}
			%>
		</div>
		<%
		}
		%>

		<p>
			<a href="${pageContext.request.contextPath}/profesor/asignaturas"
				class="btn btn-secondary">← Volver a mis asignaturas</a>
		</p>

	</div>

	<!-- Columna derecha: ficha del alumno seleccionado -->
	<div class="col-md-7">

		<div id="fichaAlumno" class="card">
			<%
			if (fichas != null && !fichas.isEmpty()) {
				FichaAlumno primera = fichas.get(0);
			%>
			<div class="row g-0">
				<div class="col-4">
					<img id="fotoAlumno"
						src="${pageContext.request.contextPath}/profesor/foto?dni=<%= primera.getDni() %>"
						class="img-fluid rounded-start" alt="Foto del alumno">
				</div>
				<div class="col-8">
					<div class="card-body">
						<h4 class="card-title" id="nombreAlumno"><%=primera.getNombre()%></h4>
						<p class="text-muted mb-2">
							DNI: <span id="dniAlumno"><%=primera.getDni()%></span>
						</p>
						<div class="mb-2">
							<label for="campoNota" class="form-label">Nota:</label> <input
								type="number" step="0.1" min="0" max="10" class="form-control"
								id="campoNota"
								value="<%=primera.isCalificado() ? primera.getNota() : ""%>"
								placeholder="Sin calificar">
							<div id="estadoNota" class="form-text"></div>
						</div>
					</div>
				</div>
			</div>
			<%
			} else {
			%>
			<div class="card-body">
				<p class="text-muted">No hay ningún alumno que mostrar.</p>
			</div>
			<%
			}
			%>
		</div>

	</div>

</div>

<!-- Script externo que gestiona la navegación y la edición vía AJAX -->
<script src="${pageContext.request.contextPath}/js/alumnos.js"></script>

<%@ include file="/WEB-INF/fragmentos/pie.jsp"%>