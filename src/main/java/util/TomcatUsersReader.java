package util;

import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Utilidad para leer credenciales del archivo tomcat-users.xml
 * que Tomcat utiliza en tiempo de ejecución.
 *
 * Evita duplicar las credenciales en el código de la aplicación:
 * en lugar de mantener un mapa estático de usuarios, el AuthFilter
 * consulta directamente el mismo archivo que Tomcat usa para
 * autenticar.
 */
public class TomcatUsersReader {

    /**
     * Devuelve la contraseña asociada al login indicado en
     * tomcat-users.xml, o null si no se encuentra el usuario o
     * el archivo no puede leerse.
     */
    public static String getPassword(String login) {
        try {
            // Tomcat siempre define catalina.base apuntando a la carpeta
            // de configuración activa. El tomcat-users.xml vive en conf/.
            String catalinaBase = System.getProperty("catalina.base");
            File archivo = new File(catalinaBase, "conf/tomcat-users.xml");

            if (!archivo.exists()) {
                System.err.println("[TomcatUsersReader] No se encuentra: "
                        + archivo.getAbsolutePath());
                return null;
            }

            // Parsear el XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(archivo);

            // Buscar el <user username="login" password="..." .../>
            NodeList usuarios = doc.getElementsByTagName("user");
            for (int i = 0; i < usuarios.getLength(); i++) {
                Element user = (Element) usuarios.item(i);
                if (login.equals(user.getAttribute("username"))) {
                    return user.getAttribute("password");
                }
            }
            return null;

        } catch (Exception e) {
            System.err.println("[TomcatUsersReader] Error leyendo tomcat-users.xml: "
                    + e.getMessage());
            return null;
        }
    }
}