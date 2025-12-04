package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.model.Clip;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.service.ClipService;
import com.example.ProyectoZYNC.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;

@Controller
public class ClipsController {
    @Autowired private ClipService clipService;
    @Autowired private UsuarioService usuarioService;

    @PostMapping("/clips/upload")
    public String subirClip(@RequestParam String titulo,
                            @RequestParam(required = false) String descripcion,
                            @RequestParam("video") MultipartFile video,
                            @RequestParam(value = "redirect", required = false) String redirect,
                            HttpSession session, Model model) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) return "redirect:/home?error=not_logged_in";

        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            if (usuarioOptional.isEmpty()) return "redirect:/perfil?error=user_not_found";
            Usuario usuario = usuarioOptional.get();

            String uploadsDir = System.getProperty("user.dir") + "/uploads/clips/";
            Files.createDirectories(Paths.get(uploadsDir));
            String fileName = "clip_" + usuario.getId() + "_" + System.currentTimeMillis() + "_" + video.getOriginalFilename();
            Path filePath = Paths.get(uploadsDir + fileName);
            byte[] bytes = video.getBytes();
            Files.write(filePath, bytes);

            String publicUrl = "/uploads/clips/" + fileName;
            clipService.crearClipConBytes(usuario.getId(), titulo, descripcion, publicUrl, bytes, video.getContentType(), video.getOriginalFilename());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if ("home".equalsIgnoreCase(redirect)) {
            return "redirect:/home?uploaded=1#home-clips";
        }
        return "redirect:/perfil#clips";
    }

    @GetMapping("/clips/{id}/stream")
    @ResponseBody
    public ResponseEntity<org.springframework.core.io.Resource> streamClip(@PathVariable Long id) {
        try {
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (clipOpt.isEmpty()) return ResponseEntity.notFound().build();
            Clip clip = clipOpt.get();
            byte[] data = clip.getVideoData();
            if (data == null || data.length == 0) return ResponseEntity.notFound().build();
            org.springframework.core.io.ByteArrayResource resource = new org.springframework.core.io.ByteArrayResource(data);
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            String ct = clip.getVideoContentType() != null ? clip.getVideoContentType() : "video/mp4";
            headers.setContentType(org.springframework.http.MediaType.parseMediaType(ct));
            headers.setContentLength(data.length);
            return new ResponseEntity<>(resource, headers, org.springframework.http.HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/clips/{id}/view")
    @ResponseBody
    public ResponseEntity<?> incrementarVista(@PathVariable Long id) {
        try {
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (clipOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false));
            clipService.incrementarVista(clipOpt.get());
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false));
        }
    }

    @PutMapping("/clips/{id}")
    @ResponseBody
    public ResponseEntity<?> editarClip(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) return ResponseEntity.status(401).body(Map.of("success", false));
        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (usuarioOptional.isEmpty() || clipOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false));
            Clip clip = clipOpt.get();
            if (!clip.getUsuario().getId().equals(usuarioOptional.get().getId())) return ResponseEntity.status(403).body(Map.of("success", false));
            if (body.containsKey("titulo")) clip.setTitulo(body.get("titulo"));
            if (body.containsKey("descripcion")) clip.setDescripcion(body.get("descripcion"));
            clipService.actualizarClip(clip);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) { return ResponseEntity.status(500).body(Map.of("success", false)); }
    }

    @DeleteMapping("/clips/{id}")
    @ResponseBody
    public ResponseEntity<?> eliminarClip(@PathVariable Long id, HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) return ResponseEntity.status(401).body(Map.of("success", false));
        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (usuarioOptional.isEmpty() || clipOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false));
            Clip clip = clipOpt.get();
            if (!clip.getUsuario().getId().equals(usuarioOptional.get().getId())) return ResponseEntity.status(403).body(Map.of("success", false));
            clipService.eliminarClip(clip);
            return ResponseEntity.ok(Map.of("success", true, "message", "Video eliminado correctamente"));
        } catch (Exception e) { return ResponseEntity.status(500).body(Map.of("success", false)); }
    }

    @PostMapping(value = "/clips/{id}/replace", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE, produces = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> reemplazarArchivoClip(@PathVariable Long id,
                                                   @RequestParam("video") MultipartFile video,
                                                   HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) return ResponseEntity.status(401).body(Map.of("success", false));
        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (usuarioOptional.isEmpty() || clipOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false));
            Clip clip = clipOpt.get();
            if (!clip.getUsuario().getId().equals(usuarioOptional.get().getId())) return ResponseEntity.status(403).body(Map.of("success", false));

            if (video == null || video.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Archivo inválido"));
            if (video.getSize() > 100L * 1024 * 1024) return ResponseEntity.status(413).body(Map.of("success", false, "message", "Archivo demasiado grande"));
            if (video.getContentType() == null || !video.getContentType().startsWith("video/")) return ResponseEntity.status(415).body(Map.of("success", false, "message", "Tipo de archivo no soportado"));

            String uploadsDir = System.getProperty("user.dir") + "/uploads/clips/";
            Files.createDirectories(Paths.get(uploadsDir));
            String fileName = "clip_" + clip.getUsuario().getId() + "_" + System.currentTimeMillis() + "_" + video.getOriginalFilename();
            Path filePath = Paths.get(uploadsDir + fileName);
            byte[] bytes = video.getBytes();
            Files.write(filePath, bytes);

            String publicUrl = "/uploads/clips/" + fileName;
            clip.setVideoUrl(publicUrl);
            clip.setVideoData(bytes);
            clip.setVideoContentType(video.getContentType());
            clip.setVideoFilename(video.getOriginalFilename());
            clipService.actualizarClip(clip);
            return ResponseEntity.ok(Map.of("success", true, "message", "Video reemplazado correctamente"));
        } catch (Exception e) { return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error del servidor")); }
    }

    @PostMapping(value = "/clips/{id}/replaceForm")
    public String reemplazarArchivoClipForm(@PathVariable Long id,
                                            @RequestParam("video") MultipartFile video,
                                            HttpSession session) {
        UsuarioDTO usuarioDTO = (UsuarioDTO) session.getAttribute("usuario");
        if (usuarioDTO == null) return "redirect:/login";
        try {
            Optional<Usuario> usuarioOptional = usuarioService.obtenerUsuarioPorUsername(usuarioDTO.getUsername());
            Optional<Clip> clipOpt = clipService.obtenerClipPorId(id);
            if (usuarioOptional.isEmpty() || clipOpt.isEmpty()) return "redirect:/perfil?error=clip";
            Clip clip = clipOpt.get();
            if (!clip.getUsuario().getId().equals(usuarioOptional.get().getId())) return "redirect:/perfil?error=forbidden";

            if (video == null || video.isEmpty()) return "redirect:/perfil?error=file";
            if (video.getSize() > 100L * 1024 * 1024) return "redirect:/perfil?error=too_large";
            if (video.getContentType() == null || !video.getContentType().startsWith("video/")) return "redirect:/perfil?error=type";

            String uploadsDir = System.getProperty("user.dir") + "/uploads/clips/";
            Files.createDirectories(Paths.get(uploadsDir));
            String fileName = "clip_" + clip.getUsuario().getId() + "_" + System.currentTimeMillis() + "_" + video.getOriginalFilename();
            Path filePath = Paths.get(uploadsDir + fileName);
            byte[] bytes = video.getBytes();
            Files.write(filePath, bytes);

            String publicUrl = "/uploads/clips/" + fileName;
            clip.setVideoUrl(publicUrl);
            clip.setVideoData(bytes);
            clip.setVideoContentType(video.getContentType());
            clip.setVideoFilename(video.getOriginalFilename());
            clipService.actualizarClip(clip);
            return "redirect:/perfil?replaced=1#clips";
        } catch (Exception e) { return "redirect:/perfil?error=server"; }
    }
}
