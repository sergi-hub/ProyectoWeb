<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String heroTitulo = "Acceso denegado";
    String heroSubtitulo = "El DNI o la contraseña no son correctos.";
%>

<%@ include file="WEB-INF/fragmentos/cabecera.jsp" %>

<%@ include file="WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">

    <div class="col-md-7">

        <div class="alert alert-danger" role="alert">
            <strong>No se ha podido iniciar sesión.</strong>
            Comprueba que has introducido correctamente tu DNI y tu contraseña.
        </div>

        <p>
            <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-primary">Volver a intentarlo</a>
            <a href="${pageContext.request.contextPath}/." class="btn btn-link">Volver a la bienvenida</a>
        </p>

    </div>

    <div class="col-md-5">
        <%@ include file="WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>

</div>

<%@ include file="WEB-INF/fragmentos/pie.jsp" %>