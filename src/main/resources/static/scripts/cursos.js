function abrirModal(id) {
    let modal = document.getElementById(id);
    if (modal) {
        modal.style.display = "block";
    }
}

function cerrarModal(id) {
    let modal = document.getElementById(id);
    if (modal) {
        modal.style.display = "none";
    }
}

// Cierra el modal si haces clic fuera del contenido
window.onclick = function(event) {
    if (event.target.classList.contains("modal")) {
        event.target.style.display = "none";
    }
};