/**
 * Gestión interactiva (AJAX) de la página de alumnos de una asignatura.
 *
 * Funciones que cubre:
 * - Click sobre un alumno de la lista → carga su ficha.
 * - Botones "Anterior" / "Siguiente" → navegan por la lista.
 * - Deshabilitar las flechas al llegar al primero o al último.
 *
 * La modificación de notas se añadirá en el siguiente bloque.
 *
 * Datos del contexto (acrónimo de la asignatura, ruta base de la
 * aplicación) se leen de atributos data- del elemento de la lista,
 * para no tener nada del servidor incrustado en este archivo.
 */
document.addEventListener("DOMContentLoaded", function() {

    const lista = document.getElementById("listaAlumnos");
    if (!lista) return; // página sin alumnos: no hay nada que hacer

    // ----------------------------------------------------------
    // Contexto de la página
    // ----------------------------------------------------------
    const contextPath = lista.getAttribute("data-context");
    const acronimo = lista.getAttribute("data-acronimo");

    // Lista de elementos <li> de alumnos
    const items = Array.from(lista.querySelectorAll(".alumno-item"));

    // Referencias a los elementos de la ficha que iremos actualizando
    const elFoto = document.getElementById("fotoAlumno");
    const elNombre = document.getElementById("nombreAlumno");
    const elDni = document.getElementById("dniAlumno");
    const elNota = document.getElementById("campoNota");

    const btnAnterior = document.getElementById("btnAnterior");
    const btnSiguiente = document.getElementById("btnSiguiente");

    // Índice del alumno actualmente seleccionado
    let indiceActual = 0;

    // ----------------------------------------------------------
    // Cargar la ficha del alumno en la posición indicada
    // ----------------------------------------------------------
    function cargarFicha(indice) {
        if (indice < 0 || indice >= items.length) return;

        const item = items[indice];
        const dni = item.getAttribute("data-dni");

        // Pedir los datos del alumno vía AJAX
        const url = contextPath + "/profesor/ficha?dni=" + dni
            + "&acronimo=" + acronimo;

        fetch(url)
            .then(resp => {
                if (!resp.ok) throw new Error("HTTP " + resp.status);
                return resp.json();
            })
            .then(data => {
                // Refrescar la ficha con los datos recibidos
                elNombre.textContent = data.nombre;
                elDni.textContent = data.dni;
                elNota.value = data.nota || "";
               	elFoto.src = data.foto || (contextPath + "/profesor/foto?dni=" + data.dni);

                // Marcar visualmente el alumno seleccionado en la lista
                items.forEach(li => li.classList.remove("active"));
                item.classList.add("active");
				item.scrollIntoView({ block: "nearest", behavior: "smooth" });

                // Actualizar el índice actual y el estado de las flechas
                indiceActual = indice;
                actualizarBotones();
            })
            .catch(err => {
                console.error("Error al cargar la ficha:", err);
            });
    }

    // ----------------------------------------------------------
    // Habilitar/deshabilitar las flechas según el índice actual
    // ----------------------------------------------------------
    function actualizarBotones() {
        btnAnterior.disabled = (indiceActual === 0);
        btnSiguiente.disabled = (indiceActual === items.length - 1);
    }

    // ----------------------------------------------------------
    // Eventos
    // ----------------------------------------------------------

    // Click sobre cualquier alumno de la lista
    items.forEach((li, indice) => {
        li.addEventListener("click", function() {
            cargarFicha(indice);
        });
    });

    // Botón "Anterior"
    btnAnterior.addEventListener("click", function() {
        if (indiceActual > 0) cargarFicha(indiceActual - 1);
    });

    // Botón "Siguiente"
    btnSiguiente.addEventListener("click", function() {
        if (indiceActual < items.length - 1) cargarFicha(indiceActual + 1);
    });

    // Estado inicial de los botones
    actualizarBotones();

    // ----------------------------------------------------------
    // Modificación de la nota
    // ----------------------------------------------------------
    const elMedia = document.getElementById("notaMedia");
    const elEstado = document.getElementById("estadoNota");

    elNota.addEventListener("change", function() {
        const valor = elNota.value.trim();

        // Validación cliente (mínimo, no de seguridad)
        if (valor === "") {
            elEstado.textContent = "(nota vacía, no se guarda)";
            elEstado.className = "form-text text-muted";
            return;
        }
        const num = parseFloat(valor);
        if (isNaN(num) || num < 0 || num > 10) {
            elEstado.textContent = "Nota inválida: debe estar entre 0 y 10.";
            elEstado.className = "form-text text-danger";
            return;
        }

        // Enviar al servidor
        const dni = elDni.textContent;
        const url = contextPath + "/profesor/nota?dni=" + dni
            + "&acronimo=" + acronimo;

        elEstado.textContent = "Guardando…";
        elEstado.className = "form-text text-muted";

        fetch(url, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: String(num)
        })
            .then(resp => {
                if (!resp.ok) throw new Error("HTTP " + resp.status);
                return resp.json();
            })
            .then(data => {
                // Actualizar el badge del alumno seleccionado en la lista
                const item = items[indiceActual];
                const badge = item.querySelector(".nota-badge");
                if (badge) {
                    badge.textContent = data.notaGuardada;
                }

                // Actualizar la nota media de la asignatura
                if (data.notaMedia !== null && data.notaMedia !== undefined) {
                    elMedia.textContent = data.notaMedia.toFixed(2);
                    elMedia.className = "fw-bold";
                } else {
                    elMedia.textContent = "sin calificaciones";
                    elMedia.className = "text-muted";
                }

                elEstado.textContent = "Guardado correctamente.";
                elEstado.className = "form-text text-success";
            })
            .catch(err => {
                console.error("Error al guardar la nota:", err);
                elEstado.textContent = "Error al guardar.";
                elEstado.className = "form-text text-danger";
            });
    });
});