<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String heroTitulo = "Acceso denegado";
    String heroSubtitulo = "No tienes permisos para acceder a esta página.";
%>
<%@ include file="/WEB-INF/fragmentos/cabecera.jsp" %>
<%@ include file="/WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">
    <div class="col-md-7">
        <div class="alert alert-warning">
            <strong>No tienes permiso para ver esta página.</strong>
            Es posible que hayas iniciado sesión con un tipo de usuario incorrecto
            (por ejemplo, como profesor intentando acceder a la zona de alumnado),
            o que intentes acceder a un recurso que no te pertenece.
        </div>
        <p>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-primary">
                Cerrar sesión e iniciar de nuevo
            </a>
            <a href="${pageContext.request.contextPath}/" class="btn btn-link">
                Volver a la bienvenida
            </a>
        </p>
    </div>
    <div class="col-md-5">
        <%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>
</div>

<%@ include file="/WEB-INF/fragmentos/pie.jsp" %>