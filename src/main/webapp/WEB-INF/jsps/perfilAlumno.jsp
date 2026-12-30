<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String dni = (String) request.getAttribute("dni");
String nombreAlumno = (String) request.getAttribute("nombreAlumno");
String asignaturas = (String) request.getAttribute("asignaturasMatriculadas");
Double notaMedia = (Double) request.getAttribute("notaMedia");

String heroTitulo = "Perfil de " + nombreAlumno;
String heroSubtitulo = "Ficha del alumn@ " + nombreAlumno + " (" + dni + ")";
%>

<%@ include file="/WEB-INF/fragmentos/cabecera.jsp"%>

<%@ include file="/WEB-INF/fragmentos/hero.jsp"%>

<div class="row g-5">

	<!-- Columna izquierda: ficha del alumno -->
	<div class="col-md-7">

		<div class="card">
			<div class="row g-0">

				<!-- Foto -->
				<div class="col-4">
					<img class="img-fluid rounded-start" id="fotoAlumno"
						data-dni="<%= dni %>"
						data-context="${pageContext.request.contextPath}"
						class="img-fluid" alt="Foto">
				</div>

				<!-- Datos -->
				<div class="col-8">
					<div class="card-body">
						<h4 class="card-title"><%=nombreAlumno%></h4>
						<p class="text-muted mb-1">
							DNI:
							<%=dni%></p>
						<p class="mb-1">
							<strong>Asignaturas matriculadas:</strong>
							<%=(asignaturas == null || asignaturas.isEmpty()) ? "ninguna" : asignaturas%>
						</p>
						<p class="mb-3">
							<strong>Nota media:</strong>
							<%
							if (notaMedia == null) {
							%>
							<span class="text-muted">sin notas aún</span>
							<%
							} else {
							%>
							<span class="fw-bold text-primary"> <%=String.format("%.2f", notaMedia)%>
							</span>
							<%
							}
							%>
						</p>
						<p class="card-text text-muted" style="font-size: 0.9rem;">
							Lorem ipsum dolor sit amet, consectetur adipiscing elit. Aenean
							commodo ligula eget dolor. Aenean massa. Cum sociis natoque
							penatibus et magnis dis parturient montes, nascetur ridiculus
							mus. Donec quam felis, ultricies nec, pellentesque eu.</p>
					</div>
				</div>

			</div>
		</div>



		<p class="mt-4">
			<a href="${pageContext.request.contextPath}/alumno/asignaturas"
				class="btn btn-secondary">← Volver a mis asignaturas</a> 
			<a href="${pageContext.request.contextPath}/alumno/certificado"
				class="btn btn-primary" target="_blank">Generar certificado</a>
		</p>

	</div>

	<!-- Columna derecha: bloque del grupo -->
	<div class="col-md-5">
		<%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp"%>
	</div>

</div>
<script src="${pageContext.request.contextPath}/js/imagenPerfil.js"></script>
<%@ include file="/WEB-INF/fragmentos/pie.jsp"%>