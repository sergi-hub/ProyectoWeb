<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Variables del hero
    String heroTitulo = "Iniciar sesión";
    String heroSubtitulo = "Introduce tus credenciales para acceder a Notas OnLine.";
%>

<%@ include file="WEB-INF/fragmentos/cabecera.jsp" %>

<%@ include file="WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">

    <!-- Columna izquierda: formulario de login -->
    <div class="col-md-7">

        <form method="post" action="${pageContext.request.contextPath}/j_security_check">

            <div class="mb-3">
                <label for="j_username" class="form-label">DNI</label>
                <input type="text"
                       class="form-control"
                       id="j_username"
                       name="j_username"
                       required
                       autofocus>
            </div>

            <div class="mb-3">
                <label for="j_password" class="form-label">Contraseña</label>
                <input type="password"
                       class="form-control"
                       id="j_password"
                       name="j_password"
                       required>
            </div>

            <button type="submit" class="btn btn-primary">Acceder</button>
            <a href="${pageContext.request.contextPath}/." class="btn btn-link">Cancelar</a>

        </form>

    </div>

    <!-- Columna derecha: bloque del grupo -->
    <div class="col-md-5">
        <%@ include file="WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>

</div>

<%@ include file="WEB-INF/fragmentos/pie.jsp" %>