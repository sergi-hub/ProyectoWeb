<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Variables que consume el fragmento hero.jsp
    String heroTitulo = "Bienvenid@ a Notas OnLine";
    String heroSubtitulo = "Una aplicación que cuesta más de lo que parece para conseguir menos de lo que creías... ¿¡Qué más se puede pedir!?";
%>

<%@ include file="WEB-INF/fragmentos/cabecera.jsp" %>

<%@ include file="WEB-INF/fragmentos/hero.jsp" %>

<div class="row g-5">

    <!-- Columna izquierda: contenido propio de la bienvenida -->
    <div class="col-md-7">
        <h3>Si eres alumn@...</h3>
        <p>
            Podrás <a href="${pageContext.request.contextPath}/alumno/asignaturas">consultar</a> tus calificaciones...
            Debes contar con tus datos identificativos para acceder.
        </p>

        <h3 class="mt-4">Si eres profesor@...</h3>
        <p>
            Podrás <a href="${pageContext.request.contextPath}/profesor/asignaturas">consultar o modificar</a>
            las calificaciones en tus asignaturas... Debes contar con tus
            datos identificativos para acceder.
        </p>
    </div>

    <!-- Columna derecha: bloque del grupo (fragmento reutilizable) -->
    <div class="col-md-5">
        <%@ include file="WEB-INF/fragmentos/bloqueGrupo.jsp" %>
    </div>

</div>

<%@ include file="WEB-INF/fragmentos/pie.jsp" %>
