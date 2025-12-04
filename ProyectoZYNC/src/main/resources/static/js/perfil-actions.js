document.addEventListener('DOMContentLoaded', function() {
  document.querySelectorAll('.comment-btn').forEach(btn => {
    btn.addEventListener('click', function() {
      const id = this.getAttribute('data-publicacion-id');
      if (!id) return;
      if (typeof loadComments === 'function') {
        loadComments(id);
      }
      const modal = new bootstrap.Modal(document.getElementById('comentariosModal'));
      modal.show();
    });
  });

  document.querySelectorAll('.edit-btn').forEach(btn => {
    btn.addEventListener('click', function() {
      document.getElementById('editPublicacionId').value = this.getAttribute('data-publicacion-id');
      document.getElementById('editTexto').value = this.getAttribute('data-publicacion-texto') || '';
      document.getElementById('editJuego').value = this.getAttribute('data-publicacion-juego') || '';
      document.getElementById('editImagen').value = this.getAttribute('data-publicacion-imagen') || '';
      const modal = new bootstrap.Modal(document.getElementById('editarPublicacionModal'));
      modal.show();
    });
  });

  const guardarBtn = document.getElementById('guardarEdicionBtn');
  if (guardarBtn) {
    guardarBtn.addEventListener('click', async function() {
      const id = document.getElementById('editPublicacionId').value;
      const payload = {
        texto: document.getElementById('editTexto').value,
        juego: document.getElementById('editJuego').value,
        imagen: document.getElementById('editImagen').value
      };
      try {
        const res = await fetch(`/api/publicaciones/${id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
          location.reload();
        } else if (res.status === 401) {
          if (typeof showLoginModal === 'function') showLoginModal();
        } else {
          alert('Error al actualizar: ' + (data.message || ''));
        }
      } catch (e) {
        alert('Error de conexión');
      }
    });
  }

  if (typeof initializeDeleteButtons === 'function') {
    initializeDeleteButtons();
  }

  document.querySelectorAll('.ver-clip-btn').forEach(btn => {
    btn.addEventListener('click', async function() {
      const src = this.getAttribute('data-clip-src');
      const type = this.getAttribute('data-clip-type') || 'video/mp4';
      const player = document.getElementById('clipPlayer');
      const source = document.getElementById('clipPlayerSource');
      if (source) {
        source.setAttribute('src', src);
        source.setAttribute('type', type);
        if (player && player.load) player.load();
      } else if (player) {
        player.setAttribute('src', src);
      }
      const modal = new bootstrap.Modal(document.getElementById('verClipModal'));
      modal.show();
      const clipId = this.getAttribute('data-clip-id');
      try {
        const res = await fetch(`/clips/${clipId}/view`, { method: 'POST' });
        if (res && res.ok) {
          const card = this.closest('.card');
          const countEl = card && card.querySelector('.vistas-count');
          if (countEl) { const current = parseInt(countEl.textContent) || 0; countEl.textContent = String(current + 1); }
        }
      } catch {}
    });
  });

  document.querySelectorAll('.editar-clip-btn').forEach(btn => {
    btn.addEventListener('click', function() {
      const clipId = this.getAttribute('data-clip-id');
      const titulo = this.getAttribute('data-clip-titulo') || '';
      const descripcion = this.getAttribute('data-clip-descripcion') || '';
      document.getElementById('editClipId').value = clipId;
      document.getElementById('editClipTitulo').value = titulo;
      document.getElementById('editClipDescripcion').value = descripcion;
      const modal = new bootstrap.Modal(document.getElementById('editarClipModal'));
      modal.show();
      const form = document.getElementById('formReemplazarClip');
      if (form) { form.setAttribute('action', `/clips/${clipId}/replaceForm`); }
    });
  });

  const guardarClipBtn = document.getElementById('guardarClipBtn');
  if (guardarClipBtn) {
    guardarClipBtn.addEventListener('click', async function(){
      const id = document.getElementById('editClipId').value;
      const titulo = document.getElementById('editClipTitulo').value;
      const descripcion = document.getElementById('editClipDescripcion').value;
      try {
        const res = await fetch(`/clips/${id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ titulo, descripcion })
        });
        const data = await res.json();
        if (data.success) { location.reload(); }
        else if (res.status === 401) { if (typeof showLoginModal === 'function') showLoginModal(); }
        else { alert('Error al editar clip'); }
      } catch { alert('Error de conexión'); }
    });
  }

  const reemplazarClipBtn = document.getElementById('reemplazarClipBtn');
  if (reemplazarClipBtn) {
    reemplazarClipBtn.addEventListener('click', async function(){
      const id = document.getElementById('editClipId').value;
      const fileInput = document.getElementById('editClipFile');
      const file = fileInput && fileInput.files && fileInput.files[0];
      if (!file) { alert('Selecciona un archivo de video'); return; }
      const type = file.type || '';
      if (!type.startsWith('video/')) { alert('Archivo no válido'); return; }
      if (file.size > 100 * 1024 * 1024) { alert('Archivo demasiado grande (máx 100MB)'); return; }
      const form = document.getElementById('formReemplazarClip');
      if (form) { 
        const alertEl = document.getElementById('clipEditAlert');
        const btn = document.getElementById('reemplazarClipBtn');
        if (alertEl) { alertEl.className = 'alert alert-info'; alertEl.textContent = 'Procesando...'; alertEl.classList.remove('d-none'); }
        if (btn) { btn.disabled = true; btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Reemplazando...'; }
        form.submit(); 
      }
    });
  }

  document.querySelectorAll('.eliminar-clip-btn').forEach(btn => {
    btn.addEventListener('click', async function() {
      if (!confirm('¿Eliminar este clip?')) return;
      const clipId = this.getAttribute('data-clip-id');
      try {
        const res = await fetch(`/clips/${clipId}`, { method: 'DELETE' });
        const data = await res.json();
        if (data && data.success) {
          const alertBox = document.getElementById('perfilAlert');
          if (alertBox) { alertBox.className = 'alert alert-success'; alertBox.textContent = data.message || 'Video eliminado correctamente'; alertBox.classList.remove('d-none'); }
          setTimeout(()=>{ location.reload(); }, 800);
        } else { alert('Error al eliminar clip'); }
      } catch { alert('Error de conexión'); }
    });
  });

  const maxLen = 200;
  document.querySelectorAll('.post-text').forEach(p => {
    const full = p.textContent || '';
    if (full.length <= maxLen) return;
    const truncated = full.slice(0, maxLen).trim() + '…';
    p.textContent = truncated;
    const a = document.createElement('a');
    a.href = '#';
    a.className = 'ms-2';
    a.textContent = 'Ver más';
    a.addEventListener('click', function(e){
      e.preventDefault();
      const expanded = p.getAttribute('data-expanded') === 'true';
      if (expanded) {
        p.textContent = truncated;
        p.setAttribute('data-expanded','false');
        a.textContent = 'Ver más';
      } else {
        p.textContent = full;
        p.setAttribute('data-expanded','true');
        a.textContent = 'Ver menos';
      }
      p.appendChild(a);
    });
    p.appendChild(a);
  });

  document.querySelectorAll('.copy-link-btn').forEach(btn => {
    btn.addEventListener('click', async function(e){
      e.preventDefault();
      const id = this.getAttribute('data-publicacion-id');
      if (!id) return;
      const url = `${window.location.origin}/perfil?pub=${id}#posts`;
      try {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          await navigator.clipboard.writeText(url);
        } else {
          const ta = document.createElement('textarea');
          ta.value = url;
          document.body.appendChild(ta);
          ta.select();
          document.execCommand('copy');
          ta.remove();
        }
        if (typeof showAlert === 'function') {
          showAlert('Enlace copiado', 'success');
        }
      } catch {}
    });
  });

  document.querySelectorAll('.follow-btn').forEach(btn => {
    btn.addEventListener('click', async function(){
      const seguidorId = this.getAttribute('data-seguidor-id');
      const seguidoId = this.getAttribute('data-seguido-id');
      const following = this.getAttribute('data-following') === 'true';
      try {
        const res = await fetch(`/api/usuarios/${seguidorId}/seguir/${seguidoId}`, { method: following ? 'DELETE' : 'POST' });
        if (res.status === 401) { if (typeof showLoginModal === 'function') showLoginModal(); return; }
        const ok = res.ok;
        if (ok) {
          const countEl = this.closest('.card-body').querySelector('.seguidos-followers');
          const current = parseInt(countEl.textContent) || 0;
          if (following) { this.setAttribute('data-following','false'); this.textContent = 'Seguir'; countEl.textContent = String(Math.max(0,current-1)); }
          else { this.setAttribute('data-following','true'); this.textContent = 'Siguiendo'; countEl.textContent = String(current+1); }
        }
      } catch {}
    });
  });
});
