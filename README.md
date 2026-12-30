# Notas OnLine

Aplicación web para consultar y gestionar calificaciones académicas. El alumnado ve sus asignaturas, su perfil y un certificado de notas imprimible; el profesorado consulta a quién tiene matriculado y modifica las notas sin recargar la página.

Trabajo en grupo de seis personas para la asignatura **Desarrollo Web** (curso 2025-2026).

## Qué hace

**Alumnado**
- Lista de asignaturas matriculadas y detalle de cada una con su nota.
- Perfil con foto, asignaturas y nota media.
- Certificado de notas preparado para imprimir o guardar como PDF.

**Profesorado**
- Lista de las asignaturas que imparte.
- Alumnado de cada asignatura, con su ficha, foto y navegación anterior/siguiente mediante AJAX.
- Edición de notas (de 0 a 10) con guardado automático y nota media actualizada al momento.

## Tecnologías

- Java, Jakarta Servlets y JSP sobre Apache Tomcat 10.1
- JavaScript (Fetch API) y Bootstrap 5
- Gson para el JSON y `HttpClient` de Java para consumir la API REST
- Proyecto de Eclipse, sin Maven ni Gradle

## Cómo funciona

```
Navegador ──> Tomcat (Notas OnLine) ──> CentroEducativo (API REST, puerto 9090)
```

La aplicación no tiene base de datos propia: todos los datos vienen de **CentroEducativo**, un servicio REST externo que no está incluido en este repositorio.

1. El usuario inicia sesión con el formulario de Tomcat, que le asigna el rol `rolalu` o `rolpro`.
2. `AuthFilter` inicia sesión en CentroEducativo con ese mismo usuario y guarda la clave en la sesión web.
3. Los servlets consultan la API y pasan los datos a las páginas JSP, o responden en JSON a las peticiones AJAX.

`LogsFilter` registra cada acceso (fecha, usuario, IP, ruta y método) en un fichero.

### Control de acceso

- Las rutas `/alumno/*` y `/profesor/*` están restringidas por rol en `web.xml`.
- Un alumno solo puede ver su propia foto.
- Un profesor solo puede ver y calificar a alumnado matriculado en las asignaturas que imparte. Se comprueba en el servidor en cada petición, para evitar accesos indebidos cambiando los parámetros de la URL (IDOR).

## Estructura

```
src/main/java/
  cliente/    Cliente de la API de CentroEducativo
  filtros/    Autenticación y registro de accesos
  modelos/    Alumno, Profesor, Asignatura y notas
  servlets/   Un servlet por funcionalidad
  util/       Lectura de tomcat-users.xml
src/main/webapp/   JSP, CSS, JavaScript, imágenes y web.xml
script/            Scripts que cargan datos de ejemplo
tomcat-config/     Usuarios y roles de Tomcat (plantilla)
fotos/             Imagen de perfil por defecto
```

## Puesta en marcha

Hace falta un JDK, Tomcat 10.1, Eclipse con soporte web y CentroEducativo funcionando en `http://localhost:9090`. El proyecto de Eclipse está configurado para Java 25; el código también compila con Java 21 si se cambia esa versión.

1. **Importa el proyecto** en Eclipse y asócialo a un servidor Tomcat 10.1.
2. **Configura los usuarios.** Copia `tomcat-config/tomcat-users.xml` a la carpeta `conf` de Tomcat (en Eclipse, al proyecto *Servers*) y sustituye `CAMBIAR_PASSWORD`. La contraseña de cada usuario debe ser la misma que tiene en CentroEducativo.
3. **Copia las fotos.** La aplicación las busca en `/tmp/app/fotos`, con el nombre `<DNI>.jpg`, y usa `default.jpg` si no hay ninguna. La ruta se cambia en `web.xml` (`carpetaBase`).
   ```bash
   mkdir -p /tmp/app && cp -r fotos /tmp/app/
   ```
4. **Carga los datos de ejemplo** con CentroEducativo recién arrancado:
   ```bash
   ADMIN_PASSWORD='...' DEMO_PASSWORD='...' bash script/poblarV2.sh
   ```
   `ADMIN_PASSWORD` es la del administrador de CentroEducativo y `DEMO_PASSWORD`, la que tendrán los usuarios de ejemplo.
5. **Arranca Tomcat** y abre `http://localhost:8080/nol2526/`.

## Limitaciones

Es un proyecto académico pensado para ejecutarse en local. Las contraseñas se leen en claro de `tomcat-users.xml` y la comunicación con la API va por HTTP, así que no debería desplegarse en Internet tal cual.

## Sobre esta versión

Las personas, los DNI y las notas de los scripts son datos de prueba. En esta copia se han quitado las contraseñas, las fotos de ejemplo y los nombres de los integrantes del grupo.
