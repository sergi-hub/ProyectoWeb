// foto.js
/**
 * Cuando carga la pagina del perfil el listener se dispara y busca el elemento
 * con ID "fotoAlumno". Ese elemento es un <img> con un atributo llamado data-dni,
 * al cual el .jsp le ponia el DNI del usuario logeado. Esto se hace porque la petición
 * para obtener la foto es /alumno/foto?dni={dni}. Desde aqui se realiza la petición, la
 * cual activara el servlet y nos la proporcionará en caso de coincidir el dni de session
 * con el que le hemos pasado (aunque eso ya es cosa del servlet). 
 */
document.addEventListener("DOMContentLoaded", function () {
    const img = document.getElementById("fotoAlumno");
    const dni = img.getAttribute("data-dni");          // lee el DNI del atributo
    const contextPath = img.getAttribute("data-context");

    fetch(contextPath + "/alumno/foto?dni=" + dni)
        .then(resp => resp.blob())
        .then(blob => {
            img.src = URL.createObjectURL(blob);
        })
        .catch(err => console.error("Error al cargar la foto:", err));
});