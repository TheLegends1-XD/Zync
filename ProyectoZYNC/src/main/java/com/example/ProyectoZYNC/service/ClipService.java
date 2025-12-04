package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.Clip;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.repository.ClipRepository;
import com.example.ProyectoZYNC.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Comparator;
import java.nio.file.*;
import java.io.IOException;
import jakarta.annotation.PostConstruct;

@Service
public class ClipService {
    @Autowired
    private ClipRepository clipRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Clip crearClip(Long usuarioId, String titulo, String descripcion, String videoUrl) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Clip clip = new Clip();
        clip.setUsuario(usuario);
        clip.setTitulo(titulo);
        clip.setDescripcion(descripcion);
        clip.setVideoUrl(videoUrl);
        return clipRepository.save(clip);
    }

    public Clip crearClipConBytes(Long usuarioId, String titulo, String descripcion, String videoUrl, byte[] bytes, String contentType, String originalFilename) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Clip clip = new Clip();
        clip.setUsuario(usuario);
        clip.setTitulo(titulo);
        clip.setDescripcion(descripcion);
        clip.setVideoUrl(videoUrl);
        clip.setVideoData(bytes);
        clip.setVideoContentType(contentType);
        clip.setVideoFilename(originalFilename);
        clip.setIsActive(true);
        clip.setVistas(0L);
        clip.setCreatedAt(java.time.LocalDateTime.now());
        return clipRepository.save(clip);
    }

    public List<Clip> obtenerClipsPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return clipRepository.findByUsuario(usuario);
    }

    public Optional<Clip> obtenerClipPorId(Long id) { return clipRepository.findById(id); }

    public Clip actualizarClip(Clip clip) { return clipRepository.save(clip); }

    public void eliminarClip(Clip clip) { clip.setIsActive(false); clipRepository.save(clip); }

    public void incrementarVista(Clip clip) { clip.setVistas((clip.getVistas() == null ? 0 : clip.getVistas()) + 1); clipRepository.save(clip); }

    public List<Clip> obtenerClipsActivosTop10() {
        return clipRepository.findTop10ByIsActiveTrueOrderByCreatedAtDesc();
    }

    public List<Clip> obtenerClipsActivosTop50() {
        return clipRepository.findTop50ByIsActiveTrueOrderByCreatedAtDesc();
    }

    public List<Clip> obtenerClipsLocalesTop50() {
        List<Clip> result = new ArrayList<>();
        try {
            String uploadsDir = System.getProperty("user.dir") + "/uploads/clips/";
            Path dir = Paths.get(uploadsDir);
            if (!Files.exists(dir) || !Files.isDirectory(dir)) {
                return result;
            }
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                for (Path p : stream) {
                    if (!Files.isRegularFile(p)) continue;
                    String name = p.getFileName().toString().toLowerCase();
                    if (!(name.endsWith(".mp4") || name.endsWith(".webm") || name.endsWith(".ogg") || name.endsWith(".mov") || name.endsWith(".mkv"))) {
                        continue;
                    }
                    Clip clip = new Clip();
                    clip.setTitulo(p.getFileName().toString());
                    clip.setDescripcion(null);
                    clip.setVideoUrl("/uploads/clips/" + p.getFileName().toString());
                    String ct;
                    try { ct = Files.probeContentType(p); } catch (IOException e) { ct = "video/mp4"; }
                    if (ct == null) ct = "video/mp4";
                    clip.setVideoContentType(ct);
                    clip.setIsActive(true);
                    try {
                        java.nio.file.attribute.FileTime ft = Files.getLastModifiedTime(p);
                        clip.setCreatedAt(java.time.LocalDateTime.ofInstant(ft.toInstant(), java.time.ZoneId.systemDefault()));
                    } catch (IOException ignore) {}
                    clip.setVistas(0L);
                    result.add(clip);
                }
            }
            result.sort(Comparator.comparing(Clip::getCreatedAt, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())).reversed());
            if (result.size() > 50) {
                return new ArrayList<>(result.subList(0, 50));
            }
        } catch (Exception ignored) {}
        return result;
    }

    @PostConstruct
    public void normalizeExistingClips() {
        try {
            List<Clip> all = clipRepository.findAll();
            boolean changed = false;
            for (Clip c : all) {
                if (c.getIsActive() == null) { c.setIsActive(true); changed = true; }
                if (c.getVistas() == null) { c.setVistas(0L); changed = true; }
                if (c.getCreatedAt() == null) { c.setCreatedAt(java.time.LocalDateTime.now()); changed = true; }
            }
            if (changed) { clipRepository.saveAll(all); }
        } catch (Exception ignored) {}
    }
}
