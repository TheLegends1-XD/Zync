// JavaScript para manejar likes y comentarios de publicaciones
let publicacionActualId = null;

// Esperar a que el script principal se cargue primero
setTimeout(function() {
    // Inicializar event listeners para publicaciones
    initializeLikeButtons();
    initializeCommentButtons();
    initializeCommentForm();
    initializeDeleteButtons();
}, 100);

// Inicializar botones de like
function initializeLikeButtons() {
    document.querySelectorAll('.like-btn').forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const publicacionId = this.getAttribute('data-publicacion-id');
            toggleLike(publicacionId, this);
        });
    });
}

// Inicializar botones de comentarios
function initializeCommentButtons() {
    document.querySelectorAll('.comment-btn').forEach(button => {
        button.addEventListener('click', function(e) {
            const publicacionId = this.getAttribute('data-publicacion-id');
            publicacionActualId = publicacionId;
            loadComments(publicacionId);
        });
    });
}

// Inicializar formulario de comentarios
function initializeCommentForm() {
    const form = document.getElementById('formNuevoComentario');
    if (form) {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            if (publicacionActualId) {
                addComment(publicacionActualId);
            }
        });
    }
}

// Función para dar/quitar like
async function toggleLike(publicacionId, button) {
    try {
        const response = await fetch(`/api/publicaciones/${publicacionId}/like`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            }
        });

        if (response.status === 401) {
            showLoginModal();
            return;
        }

        const data = await safeJson(response);

        if (data && data.success) {
            // Actualizar el botón
            const icon = button.querySelector('i');
            const countSpan = button.querySelector('.like-count');
            
            if (data.liked) {
                // Usuario dio like
                button.classList.remove('btn-outline-danger');
                button.classList.add('btn-danger');
                icon.classList.remove('bi-heart');
                icon.classList.add('bi-heart-fill');
            } else {
                // Usuario quitó like
                button.classList.remove('btn-danger');
                button.classList.add('btn-outline-danger');
                icon.classList.remove('bi-heart-fill');
                icon.classList.add('bi-heart');
            }
            
            // Actualizar contador
            countSpan.textContent = data.totalLikes;
            
        } else {
            showAlert('Error al procesar like', 'danger');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error de conexión', 'danger');
    }
}

// Función para cargar comentarios
async function loadComments(publicacionId) {
    try {
        const response = await fetch(`/api/publicaciones/${publicacionId}/comentarios`);
        const data = await safeJson(response);

        if (data && data.success) {
            const listaComentarios = document.getElementById('listaComentarios');
            listaComentarios.innerHTML = '';

            if (data.comentarios.length === 0) {
                listaComentarios.innerHTML = '<p class="text-muted text-center">No hay comentarios aún. ¡Sé el primero en comentar!</p>';
            } else {
                data.comentarios.forEach(comentario => {
                    const comentarioElement = createCommentElement(comentario);
                    listaComentarios.appendChild(comentarioElement);
                });
            }
        } else {
            showAlert('Error al cargar comentarios', 'danger');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error de conexión', 'danger');
    }
}

// Función para agregar comentario
async function addComment(publicacionId) {
    const textarea = document.getElementById('nuevoComentario');
    const texto = textarea.value.trim();

    if (!texto) {
        showAlert('El comentario no puede estar vacío', 'warning');
        return;
    }

    try {
        const response = await fetch(`/api/publicaciones/${publicacionId}/comentarios`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ texto: texto })
        });

        if (response.status === 401) {
            showLoginModal();
            return;
        }

        const data = await safeJson(response);

        if (data && data.success) {
            // Limpiar textarea
            textarea.value = '';
            
            // Agregar comentario a la lista
            const listaComentarios = document.getElementById('listaComentarios');
            
            // Si no había comentarios, limpiar el mensaje
            if (listaComentarios.innerHTML.includes('No hay comentarios aún')) {
                listaComentarios.innerHTML = '';
            }
            
            const comentarioElement = createCommentElement(data.comentario);
            listaComentarios.appendChild(comentarioElement);
            
            // Actualizar contador en el botón
            updateCommentCount(publicacionId);
            
            showAlert('Comentario agregado correctamente', 'success');
        } else {
            showAlert('Error al agregar comentario', 'danger');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error de conexión', 'danger');
    }
}

// Función para crear elemento de comentario
function createCommentElement(comentario) {
    const div = document.createElement('div');
    div.className = 'comment-item mb-3 p-3 border rounded';
    
    const fechaFormateada = formatDate(comentario.fechaCreacion);
    
    div.innerHTML = `
        <div class="d-flex">
            <img src="${comentario.avatar || '/img/valorantlogo.png'}" class="rounded-circle me-3" alt="Avatar" style="width: 40px; height: 40px;">
            <div class="flex-grow-1">
                <div class="d-flex justify-content-between align-items-start">
                    <h6 class="mb-1">${comentario.usuario}</h6>
                    <small class="text-muted">${fechaFormateada}</small>
                </div>
                <p class="mb-0">${comentario.texto}</p>
            </div>
        </div>
    `;
    
    return div;
}

// Función para actualizar contador de comentarios
function updateCommentCount(publicacionId) {
    const commentBtn = document.querySelector(`[data-publicacion-id="${publicacionId}"].comment-btn`);
    if (commentBtn) {
        const countSpan = commentBtn.querySelector('.comment-count');
        const currentCount = parseInt(countSpan.textContent) || 0;
        countSpan.textContent = currentCount + 1;
    }
}

// Función para mostrar modal de login
function showLoginModal() {
    const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
    loginModal.show();
}

// Función para mostrar alertas
function showAlert(message, type = 'info') {
    // Crear alerta temporal
    const alert = document.createElement('div');
    alert.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alert.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alert.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    
    document.body.appendChild(alert);
    
    // Auto-remover después de 5 segundos
    setTimeout(() => {
        if (alert.parentNode) {
            alert.remove();
        }
    }, 5000);
}

// Función para formatear fecha
function formatDate(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const diffInMinutes = Math.floor((now - date) / (1000 * 60));
    
    if (diffInMinutes < 1) return 'Ahora';
    if (diffInMinutes < 60) return `Hace ${diffInMinutes} min`;
    
    const diffInHours = Math.floor(diffInMinutes / 60);
    if (diffInHours < 24) return `Hace ${diffInHours}h`;
    
    const diffInDays = Math.floor(diffInHours / 24);
    if (diffInDays < 7) return `Hace ${diffInDays}d`;
    
    return date.toLocaleDateString();
}

// Inicializar botones de eliminar
function initializeDeleteButtons() {
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const publicacionId = this.getAttribute('data-publicacion-id');
            confirmDeletePublication(publicacionId, this);
        });
    });
}

// Función para confirmar eliminación de publicación
function confirmDeletePublication(publicacionId, button) {
    // Crear modal de confirmación
    const confirmModal = document.createElement('div');
    confirmModal.className = 'modal fade';
    confirmModal.id = 'deleteConfirmModal';
    confirmModal.innerHTML = `
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Confirmar eliminación</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p>¿Estás seguro de que quieres eliminar esta publicación?</p>
                    <p class="text-muted small">Esta acción no se puede deshacer.</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="button" class="btn btn-danger" id="confirmDeleteBtn">Eliminar</button>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(confirmModal);
    
    const modal = new bootstrap.Modal(confirmModal);
    modal.show();
    
    // Manejar confirmación
    document.getElementById('confirmDeleteBtn').addEventListener('click', function() {
        modal.hide();
        deletePublication(publicacionId, button);
    });
    
    // Limpiar modal cuando se cierre
    confirmModal.addEventListener('hidden.bs.modal', function() {
        confirmModal.remove();
    });
}

// Función para eliminar publicación
async function deletePublication(publicacionId, button) {
    try {
        // Mostrar loading en el botón
        const originalContent = button.innerHTML;
        button.innerHTML = '<i class="bi bi-hourglass-split"></i>';
        button.disabled = true;
        
        const response = await fetch(`/api/publicaciones/${publicacionId}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
            }
        });

        if (response.status === 401) {
            showLoginModal();
            button.innerHTML = originalContent;
            button.disabled = false;
            return;
        }

        const data = await safeJson(response);

        if (data && data.success) {
            // Encontrar y eliminar la tarjeta de publicación
            const publicacionCard = button.closest('.col-md-6');
            if (publicacionCard) {
                // Animación de desvanecimiento
                publicacionCard.style.transition = 'opacity 0.3s ease';
                publicacionCard.style.opacity = '0';
                
                setTimeout(() => {
                    publicacionCard.remove();
                    showAlert('Publicación eliminada correctamente', 'success');
                }, 300);
            }
        } else if (response.status === 403) {
            // Sin permisos
            showAlert('No tienes permisos para eliminar esta publicación', 'danger');
            button.innerHTML = originalContent;
            button.disabled = false;
        } else {
            showAlert('Error al eliminar publicación', 'danger');
            button.innerHTML = originalContent;
            button.disabled = false;
        }
    } catch (error) {
        console.error('Error:', error);
        showAlert('Error de conexión', 'danger');
        button.innerHTML = originalContent;
        button.disabled = false;
    }
}

async function safeJson(response) {
    const ct = response.headers.get('content-type') || '';
    if (ct.includes('application/json')) {
        try {
            return await response.json();
        } catch (e) {
            return null;
        }
    }
    return null;
}
