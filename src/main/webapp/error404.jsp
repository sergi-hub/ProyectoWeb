<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String heroTitulo = "Página no encontrada";
    String heroSubtitulo = "La página que buscas no existe.";
%>
<%@ include file="/WEB-INF/fragmentos/cabecera.jsp" %>
<%@ include file="/WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">
    <div class="col-md-7">
        <div class="alert alert-info">
            <strong>Error 404.</strong>
            La dirección que has solicitado no corresponde a ninguna página
            de la aplicación. Comprueba la URL o vuelve al inicio.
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