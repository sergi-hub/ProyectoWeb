<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String heroTitulo = "Error interno";
    String heroSubtitulo = "Se ha producido un error inesperado en el servidor.";
%>
<%@ include file="/WEB-INF/fragmentos/cabecera.jsp" %>
<%@ include file="/WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">
    <div class="col-md-7">
        <div class="alert alert-danger">
            <strong>Error 500.</strong>
            Ha ocurrido un problema interno al procesar tu petición.
            Si el problema persiste, contacta con el administrador de la plataforma.
        </div>
        <p>
            <a href="${pageContext.request.contextPath}/" class="btn btn-primary">
                Volver a la bienvenida
            </a>
        </p>
    </div>
    <div class="col-md-5">
        <%@ include file="/WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>
</div>

<%@ include file="/WEB-INF/fragmentos/pie.jsp" %>