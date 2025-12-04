// Datos de usuario (simulados) - Mantener si se usan en otras partes del JS que no sean publicaciones
    let currentUser = null;
    const users = [
        {
            username: 'gamer1',
            email: 'gamer1@example.com',
            password: 'password123',
            bio: 'Fanático de los RPG y shooters. Jugando actualmente: Cyberpunk 2077',
            avatar: 'https://i.pinimg.com/736x/a1/eb/dd/a1ebddf10229841bac9922edfd65dd96.jpg',
            followers: 350,
            following: 120,
            posts: 45,
            juegoFavorito: 'Cyberpunk 2077',
            twitch: 'gamer1_stream',
            followingUsers: ['gamer2', 'gamer3', 'streamer_pro']
        },
        {
            username: 'gamer2',
            email: 'gamer2@example.com',
            password: 'password123',
            bio: 'Jugador casual de varios juegos, especialmente shooters',
            avatar: 'https://files.kick.com/images/user/6425882/profile_image/conversion/a6de4041-b5ad-4d82-8da3-c0a3eecabc95-fullsize.webp',
            followers: 120,
            following: 85,
            posts: 32,
            juegoFavorito: 'Valorant',
            twitch: 'gamer2_stream',
            followingUsers: ['gamer1']
        }
    ];

    // Variable global para el ID de la publicación actual en el modal de comentarios (se mantiene por si publicaciones.js lo necesita)
    let idPublicacionActual = null;

    // Función para guardar el estado de sesión en localStorage
    function saveSessionState() {
        if (currentUser) {
            localStorage.setItem('zyncCurrentUser', JSON.stringify(currentUser));
            localStorage.setItem('zyncIsLoggedIn', 'true');
        } else {
            localStorage.removeItem('zyncCurrentUser');
            localStorage.setItem('zyncIsLoggedIn', 'false');
        }
    }

    // Función para cargar el estado de sesión desde localStorage
    function loadSessionState() {
        const isLoggedIn = localStorage.getItem('zyncIsLoggedIn') === 'true';
        if (isLoggedIn) {
            const savedUser = localStorage.getItem('zyncCurrentUser');
            if (savedUser) {
                currentUser = JSON.parse(savedUser);
                setLoggedInState(true);
                updateUserUI(currentUser);
            }
        }
    }

    // Función para cambiar el estado de la sesión
    function setLoggedInState(isLoggedIn) {
        if (isLoggedIn) {
            document.body.classList.remove('logged-out');
            document.body.classList.add('logged-in');
        } else {
            document.body.classList.remove('logged-in');
            document.body.classList.add('logged-out');
            currentUser = null;
        }
        saveSessionState();
    }

    // Función para cambiar entre secciones (mantener si se usa para navegación)
    window.showSection = function(sectionId) {
        console.log('showSection llamada con:', sectionId);

        const sections = document.querySelectorAll('main > section[id$="-section"]');
        sections.forEach(section => {
            section.style.display = section.id === sectionId ? 'block' : 'none';
        });

        // Actualizar navegación activa
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.remove('active');
        });

        const activeNavLink = document.querySelector(`.nav-link[data-section="${sectionId.replace('-section', '')}"]`);
        if (activeNavLink) {
            activeNavLink.classList.add('active');
        }
    }

    // Función para actualizar la UI con los datos del usuario (mantener si se usa para el perfil o navbar)
    function updateUserUI(user) {
        // Actualizar navbar
        const navbarAvatar = document.getElementById('navbar-avatar');
        if (navbarAvatar) navbarAvatar.src = user.avatar;
        const navbarUsername = document.getElementById('navbar-username');
        if (navbarUsername) navbarUsername.textContent = user.username;

        // Actualizar sidebar profile
        const profileAvatar = document.getElementById('profile-avatar');
        if (profileAvatar) profileAvatar.src = user.avatar;
        const profileUsername = document.getElementById('profile-username');
        if (profileUsername) profileUsername.textContent = user.username;
        const profileBio = document.getElementById('profile-bio');
        if (profileBio) profileBio.textContent = user.bio;
        const profileFollowers = document.getElementById('profile-followers');
        if (profileFollowers) profileFollowers.textContent = user.followers;
        const profileFollowing = document.getElementById('profile-following');
        if (profileFollowing) profileFollowing.textContent = user.following;
        const profilePosts = document.getElementById('profile-posts');
        if (profilePosts) profilePosts.textContent = user.posts;

        // Actualizar perfil en la sección de perfil
        const profileBigAvatar = document.getElementById('profile-big-avatar');
        if (profileBigAvatar) profileBigAvatar.src = user.avatar;
        const profileBigUsername = document.getElementById('profile-big-username');
        if (profileBigUsername) profileBigUsername.textContent = `Usuario: ${user.username}`;
        const profileBigBio = document.getElementById('profile-big-bio');
        if (profileBigBio) profileBigBio.textContent = `Bio: ${user.bio}`;
        const profileBigFollowers = document.getElementById('profile-big-followers');
        if (profileBigFollowers) profileBigFollowers.textContent = user.followers;
        const profileBigFollowing = document.getElementById('profile-big-following');
        if (profileBigFollowing) profileBigFollowing.textContent = user.following;
        const profileBigPosts = document.getElementById('profile-big-posts');
        if (profileBigPosts) profileBigPosts.textContent = user.posts;

        // Actualizar formulario de edición de perfil
        const editUsername = document.getElementById('editUsername');
        if (editUsername) editUsername.value = user.username;
        const editBio = document.getElementById('editBio');
        if (editBio) editBio.value = user.bio;
        const editJuegoFavorito = document.getElementById('editJuegoFavorito');
        if (editJuegoFavorito) editJuegoFavorito.value = user.juegoFavorito ? user.juegoFavorito.toLowerCase() : '';
        const editTwitch = document.getElementById('editTwitch');
        if (editTwitch) editTwitch.value = user.twitch;
        const editProfileAvatar = document.getElementById('edit-profile-avatar');
        if (editProfileAvatar) editProfileAvatar.src = user.avatar;

        // Eliminar renderizarPublicacionesPerfil() de aquí
    }

    // Función para abrir la ventana flotante de edición de perfil
    function openEditProfile() {
        const overlay = document.getElementById('edit-profile-overlay');
        if (overlay) overlay.style.display = 'block';
        const window = document.getElementById('edit-profile-window');
        if (window) window.style.display = 'block';
    }

    // Función para cerrar la ventana flotante de edición de perfil
    function closeEditProfile() {
        const overlay = document.getElementById('edit-profile-overlay');
        if (overlay) overlay.style.display = 'none';
        const window = document.getElementById('edit-profile-window');
        if (window) window.style.display = 'none';
    }

    // Función para manejar la edición del perfil
    function handleEditProfile(e) {
        e.preventDefault();
        const usernameInput = document.getElementById('editUsername');
        const bioInput = document.getElementById('editBio');
        const juegoFavoritoInput = document.getElementById('editJuegoFavorito');
        const twitchInput = document.getElementById('editTwitch');

        const username = usernameInput ? usernameInput.value : '';
        const bio = bioInput ? bioInput.value : '';
        const juegoFavorito = juegoFavoritoInput ? juegoFavoritoInput.value : '';
        const twitch = twitchInput ? twitchInput.value : '';

        if (!username.trim()) {
            alert('El nombre de usuario no puede estar vacío.');
            return;
        }

        // Actualizar datos del usuario
        if (currentUser) {
            currentUser.username = username;
            currentUser.bio = bio;
            currentUser.juegoFavorito = juegoFavorito;
            currentUser.twitch = twitch;

            // Actualizar UI
            updateUserUI(currentUser);

            // Cerrar ventana flotante
            closeEditProfile();

            // Guardar cambios en localStorage
            saveSessionState();

            // Mostrar mensaje de éxito
            alert('¡Perfil actualizado con éxito!');
        }
    }

    // Función para cambiar el avatar
    function changeAvatar() {
        const input = document.getElementById('avatarUpload');
        if (!input) {
            console.error("Elemento 'avatarUpload' no encontrado.");
            return;
        }
        input.click();

        input.addEventListener('change', function() {
            if (this.files && this.files[0]) {
                const reader = new FileReader();

                reader.onload = function(e) {
                    if (currentUser) {
                        currentUser.avatar = e.target.result;
                        updateUserUI(currentUser);
                        saveSessionState();
                        alert('Avatar actualizado correctamente.');
                    }
                }

                reader.readAsDataURL(this.files[0]);
            }
        });
    }

    // Función para dejar de seguir a un usuario
    function unfollowUser(username) {
        if (currentUser && currentUser.followingUsers) {
            const index = currentUser.followingUsers.indexOf(username);
            if (index !== -1) {
                currentUser.followingUsers.splice(index, 1);
                currentUser.following--;

                // Actualizar UI
                const profileFollowing = document.getElementById('profile-following');
                if (profileFollowing) profileFollowing.textContent = currentUser.following;
                const profileBigFollowing = document.getElementById('profile-big-following');
                if (profileBigFollowing) profileBigFollowing.textContent = currentUser.following;

                // Eliminar de la tabla
                const rows = document.querySelectorAll('#following-table-body tr');
                rows.forEach(row => {
                    if (row.querySelector('td') && row.querySelector('td').textContent.includes(username)) {
                        row.remove();
                    }
                });

                // Guardar cambios
                saveSessionState();

                alert(`Has dejado de seguir a ${username}`);
            }
        }
    }

    // Función para cerrar sesión
    function handleLogout() {
        setLoggedInState(false);
        alert('Has cerrado sesión correctamente.');
    }

    // Función para toggle del modo oscuro/claro
    function toggleDarkMode() {
        document.body.classList.toggle('light-mode');
        localStorage.setItem('zyncDarkMode', document.body.classList.contains('light-mode') ? 'false' : 'true');
    }

    // Función para validar email
    function isValidEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }

    // Función para cargar preferencias de tema
    function loadThemePreference() {
        const darkMode = localStorage.getItem('zyncDarkMode') !== 'false';
        if (!darkMode) {
            document.body.classList.add('light-mode');
            const darkModeSwitch = document.getElementById('darkModeSwitch');
            if (darkModeSwitch) darkModeSwitch.checked = false;
        } else {
            const darkModeSwitch = document.getElementById('darkModeSwitch');
            if (darkModeSwitch) darkModeSwitch.checked = true;
        }
    }

    // Función para guardar configuraciones
    window.saveSettings = function() {
        const configDarkModeSwitch = document.getElementById('configDarkModeSwitch');
        const notificationsSwitch = document.getElementById('notificationsSwitch');
        const publicProfileSwitch = document.getElementById('publicProfileSwitch');
        const soundsSwitch = document.getElementById('soundsSwitch');
        const languageSelect = document.querySelector('#config-section select');

        const settings = {
            darkMode: configDarkModeSwitch ? configDarkModeSwitch.checked : false,
            notifications: notificationsSwitch ? notificationsSwitch.checked : false,
            publicProfile: publicProfileSwitch ? publicProfileSwitch.checked : false,
            sounds: soundsSwitch ? soundsSwitch.checked : false,
            language: languageSelect ? languageSelect.value : 'es'
        };

        // Guardar en localStorage
        localStorage.setItem('zyncSettings', JSON.stringify(settings));
        localStorage.setItem('zyncDarkMode', settings.darkMode ? 'true' : 'false');

        // Aplicar tema
        if (settings.darkMode) {
            document.body.classList.remove('light-mode');
        } else {
            document.body.classList.add('light-mode');
        }

        alert('Configuración guardada correctamente');
        showSection('feed-section');
    }

    // Función para restablecer configuraciones
    window.resetSettings = function() {
        if (confirm('¿Estás seguro de que quieres restablecer todas las configuraciones?')) {
            // Valores por defecto
            const defaultSettings = {
                darkMode: true,
                notifications: true,
                publicProfile: true,
                sounds: true,
                language: 'es'
            };

            // Aplicar valores por defecto
            const darkModeSwitch = document.getElementById('configDarkModeSwitch');
            const notificationsSwitch = document.getElementById('notificationsSwitch');
            const publicProfileSwitch = document.getElementById('publicProfileSwitch');
            const soundsSwitch = document.getElementById('soundsSwitch');
            const languageSelect = document.querySelector('#config-section select');

            if (darkModeSwitch) darkModeSwitch.checked = defaultSettings.darkMode;
            if (notificationsSwitch) notificationsSwitch.checked = defaultSettings.notifications;
            if (publicProfileSwitch) publicProfileSwitch.checked = defaultSettings.publicProfile;
            if (soundsSwitch) soundsSwitch.checked = defaultSettings.sounds;
            if (languageSelect) languageSelect.value = defaultSettings.language;

            alert('Configuración restablecida a valores por defecto');
        }
    }

    // Función para cargar configuraciones guardadas
    function loadSettings() {
        const savedSettings = localStorage.getItem('zyncSettings');
        if (savedSettings) {
            const settings = JSON.parse(savedSettings);
            
            const darkModeSwitch = document.getElementById('configDarkModeSwitch');
            const notificationsSwitch = document.getElementById('notificationsSwitch');
            const publicProfileSwitch = document.getElementById('publicProfileSwitch');
            const soundsSwitch = document.getElementById('soundsSwitch');
            const languageSelect = document.querySelector('#config-section select');

            if (darkModeSwitch) darkModeSwitch.checked = settings.darkMode;
            if (notificationsSwitch) notificationsSwitch.checked = settings.notifications;
            if (publicProfileSwitch) publicProfileSwitch.checked = settings.publicProfile;
            if (soundsSwitch) soundsSwitch.checked = settings.sounds;
            if (languageSelect) languageSelect.value = settings.language;
        }
    }

    // Inicializar la página
    document.addEventListener('DOMContentLoaded', function() {
        // Cargar estado de sesión al iniciar
        loadSessionState();

        // Cargar preferencias de tema
        loadThemePreference();

        // Cargar configuraciones guardadas
        loadSettings();

        // Eliminar llamadas a renderizarPublicaciones() y renderizarPublicacionesPerfil()
        // renderizarPublicaciones();
        // renderizarPublicacionesPerfil();

        // Mostrar sección por defecto
        showSection('feed-section');
        
        // Verificar que la sección de configuración existe
        const configSection = document.getElementById('config-section');
        console.log('Sección de configuración encontrada:', configSection ? 'SÍ' : 'NO');
        
        // Verificar que el botón de configuración existe
        const configButton = document.querySelector('a[data-section="config"]');
        console.log('Botón de configuración encontrado:', configButton ? 'SÍ' : 'NO');
        
        // Función global para probar configuración (puedes llamarla desde la consola)
        window.testConfig = function() {
            console.log('Probando configuración...');
            showSection('config-section');
        };
        
        // Función para forzar mostrar configuración
        window.forceShowConfig = function() {
            // Ocultar todo
            document.querySelectorAll('section').forEach(s => s.style.display = 'none');
            // Mostrar solo config
            const config = document.getElementById('config-section');
            if (config) {
                config.style.display = 'block';
                console.log('Configuración forzada a mostrar');
            } else {
                console.log('ERROR: No se encontró config-section');
            }
        };

        // Agregar event listeners a los formularios
        // document.getElementById('formLogin').addEventListener('submit', handleLogin); // DESHABILITADO - usar backend real
        // document.getElementById('formRegistro').addEventListener('submit', handleRegister); // DESHABILITADO - usar registro.js
        // Eliminar event listener para formNuevaPublicacion, ya que el backend lo maneja
        // const formNuevaPublicacion = document.getElementById('formNuevaPublicacion');
        // if (formNuevaPublicacion) formNuevaPublicacion.addEventListener('submit', handleNewPost);
        // Eliminar event listener para formComentario, ya que publicaciones.js lo maneja
        // const formComentario = document.getElementById('formComentario');
        // if (formComentario) formComentario.addEventListener('submit', handleNewComment);
        const formEditarPerfil = document.getElementById('formEditarPerfil');
        if (formEditarPerfil) formEditarPerfil.addEventListener('submit', handleEditProfile);

        // Event listeners para la ventana flotante de edición de perfil
        const editProfileBtn = document.getElementById('edit-profile-btn');
        if (editProfileBtn) editProfileBtn.addEventListener('click', function(e) {
            e.preventDefault();
            openEditProfile();
        });

        const editProfileBtn2 = document.getElementById('edit-profile-btn-2');
        if (editProfileBtn2) editProfileBtn2.addEventListener('click', function(e) {
            e.preventDefault();
            openEditProfile();
        });

        const closeEditProfileBtn = document.getElementById('close-edit-profile');
        if (closeEditProfileBtn) closeEditProfileBtn.addEventListener('click', closeEditProfile);
        const cancelEditProfileBtn = document.getElementById('cancel-edit-profile');
        if (cancelEditProfileBtn) cancelEditProfileBtn.addEventListener('click', closeEditProfile);
        const editProfileOverlay = document.getElementById('edit-profile-overlay');
        if (editProfileOverlay) editProfileOverlay.addEventListener('click', closeEditProfile);

        // Event listener para cambiar avatar
        const changeAvatarBtn = document.getElementById('change-avatar-btn');
        if (changeAvatarBtn) changeAvatarBtn.addEventListener('click', changeAvatar);

        // Event listener para cerrar sesión
        const logoutBtn = document.getElementById('logout-btn');
        if (logoutBtn) logoutBtn.addEventListener('click', function(e) {
            e.preventDefault();
            handleLogout();
        });

        // Event listeners para navegación
        document.querySelectorAll('.nav-link[data-section], .user-dropdown a[data-section], .dropdown-item[data-section]').forEach(link => {
            link.addEventListener('click', function(e) {
                e.preventDefault();
                const section = this.getAttribute('data-section');
                showSection(`${section}-section`);
                
                // Cerrar el dropdown después de hacer clic
                const dropdownMenu = this.closest('.dropdown-menu');
                if (dropdownMenu) {
                    dropdownMenu.classList.remove('show');
                }
            });
        });

        // Event listener simple y directo para configuración
        document.body.addEventListener('click', function(e) {
            if (e.target.closest('a[data-section="config"]')) {
                e.preventDefault();
                console.log('¡Configuración clickeada!');
                showSection('config-section');
                
                // Cerrar dropdown
                const dropdown = document.querySelector('.dropdown-menu.show');
                if (dropdown) {
                    dropdown.classList.remove('show');
                }
            }
        });

        // Event listener para botones de dejar de seguir
        document.addEventListener('click', function(e) {
            if (e.target.classList.contains('unfollow-btn')) {
                const username = e.target.getAttribute('data-user');
                unfollowUser(username);
            }
        });

        // Event listener para el modal de video
        const videoModal = document.getElementById('videoModal');
        if (videoModal) videoModal.addEventListener('show.bs.modal', function(event) {
            const button = event.relatedTarget;
            const videoUrl = button.getAttribute('data-video');
            const iframe = document.getElementById('videoFrame');
            if (iframe) iframe.src = videoUrl;
        });

        // Event listener para cerrar el modal de video
        const videoModalHidden = document.getElementById('videoModal');
        if (videoModalHidden) videoModalHidden.addEventListener('hidden.bs.modal', function() {
            const iframe = document.getElementById('videoFrame');
            if (iframe) iframe.src = '';
        });

        // Event listener para el switch de modo oscuro
        const darkModeSwitch = document.getElementById('darkModeSwitch');
        if (darkModeSwitch) {
            darkModeSwitch.addEventListener('change', toggleDarkMode);
        }

        // Event listener para el newsletter del footer
        const newsletterForms = document.querySelectorAll('.newsletter-form');
        newsletterForms.forEach(form => {
            form.addEventListener('submit', function(e) {
                e.preventDefault();
                const emailInput = this.querySelector('input[type="email"]');
                const email = emailInput ? emailInput.value.trim() : '';
                
                if (email && isValidEmail(email)) {
                    // Simular suscripción exitosa
                    alert('¡Gracias por suscribirte! Recibirás las últimas noticias gaming en tu email.');
                    if (emailInput) emailInput.value = '';
                } else {
                    alert('Por favor, ingresa un email válido.');
                }
            });
        });

        // Inicializar tooltips de Bootstrap
        const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        tooltipTriggerList.map(function (tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });

        // Asegurar que el dropdown funcione correctamente en móvil
        const navbarToggler = document.querySelector('.navbar-toggler');
        const navbarCollapse = document.querySelector('.navbar-collapse');
        
        if (navbarToggler && navbarCollapse) {
            navbarToggler.addEventListener('click', function() {
                // Pequeño delay para asegurar que el collapse se abra antes de mostrar el dropdown
                setTimeout(function() {
                    const dropdowns = navbarCollapse.querySelectorAll('.dropdown-menu');
                    dropdowns.forEach(function(dropdown) {
                        dropdown.style.position = 'static';
                        dropdown.style.transform = 'none';
                    });
                }, 100);
            });
        }
    });
