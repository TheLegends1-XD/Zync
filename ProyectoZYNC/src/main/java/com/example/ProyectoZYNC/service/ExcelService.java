package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.Publicacion;
import com.example.ProyectoZYNC.model.Usuario;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ExcelService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PublicacionService publicacionService;

    public XSSFWorkbook generarReporteGeneral() {
        XSSFWorkbook workbook = new XSSFWorkbook();

        Sheet usuariosSheet = workbook.createSheet("Usuarios");
        Row header = usuariosSheet.createRow(0);
        header.createCell(0).setCellValue("Username");
        header.createCell(1).setCellValue("Email");
        header.createCell(2).setCellValue("Estado");
        header.createCell(3).setCellValue("Posts");
        header.createCell(4).setCellValue("Followers");
        header.createCell(5).setCellValue("Registro");

        List<Usuario> usuarios = usuarioService.obtenerTodosLosUsuarios();
        int rowIdx = 1;
        for (Usuario u : usuarios) {
            Row row = usuariosSheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(u.getUsername());
            row.createCell(1).setCellValue(u.getEmail());
            row.createCell(2).setCellValue(Boolean.TRUE.equals(u.getIsActive()) ? "Activo" : "Inactivo");
            row.createCell(3).setCellValue(u.getPosts() != null ? u.getPosts() : 0);
            row.createCell(4).setCellValue(u.getFollowers() != null ? u.getFollowers() : 0);
            LocalDateTime created = u.getCreatedAt();
            row.createCell(5).setCellValue(created != null ? created.toString() : "");
        }

        Sheet reportesSheet = workbook.createSheet("Reportes");
        int r = 0;
        reportesSheet.createRow(r++).createCell(0).setCellValue("Estadísticas de Usuarios");
        reportesSheet.createRow(r).createCell(0).setCellValue("Activos");
        reportesSheet.getRow(r++).createCell(1).setCellValue(usuarioService.contarUsuariosActivos());
        reportesSheet.createRow(r).createCell(0).setCellValue("Inactivos");
        reportesSheet.getRow(r++).createCell(1).setCellValue(usuarioService.contarUsuariosInactivos());

        LocalDateTime haceUnaSemana = LocalDateTime.now().minusDays(7);
        LocalDateTime hoy = LocalDateTime.now();
        reportesSheet.createRow(r).createCell(0).setCellValue("Nuevos (última semana)");
        reportesSheet.getRow(r++).createCell(1).setCellValue(usuarioService.contarUsuariosNuevosPorPeriodo(haceUnaSemana, hoy));

        reportesSheet.createRow(r++).createCell(0).setCellValue("Estadísticas de Publicaciones");
        reportesSheet.createRow(r).createCell(0).setCellValue("Publicaciones Activas");
        reportesSheet.getRow(r++).createCell(1).setCellValue(publicacionService.contarPublicacionesActivas());
        reportesSheet.createRow(r).createCell(0).setCellValue("Publicaciones Inactivas");
        reportesSheet.getRow(r++).createCell(1).setCellValue(publicacionService.contarPublicacionesInactivas());
        reportesSheet.createRow(r).createCell(0).setCellValue("Nuevas (última semana)");
        reportesSheet.getRow(r++).createCell(1).setCellValue(publicacionService.contarPublicacionesNuevasPorPeriodo(haceUnaSemana, hoy));

        List<Usuario> topPosts = usuarioService.obtenerUsuariosConMasPublicaciones(5);
        reportesSheet.createRow(r++).createCell(0).setCellValue("Top 5 Usuarios por Publicaciones");
        for (Usuario u : topPosts) {
            Row row = reportesSheet.createRow(r++);
            row.createCell(0).setCellValue(u.getUsername());
            row.createCell(1).setCellValue(u.getPosts() != null ? u.getPosts() : 0);
        }

        List<Usuario> topFollowers = usuarioService.obtenerUsuariosConMasSeguidores(5);
        reportesSheet.createRow(r++).createCell(0).setCellValue("Top 5 Usuarios por Seguidores");
        for (Usuario u : topFollowers) {
            Row row = reportesSheet.createRow(r++);
            row.createCell(0).setCellValue(u.getUsername());
            row.createCell(1).setCellValue(u.getFollowers() != null ? u.getFollowers() : 0);
        }

        List<Publicacion> topLikes = publicacionService.obtenerPublicacionesConMasLikes(5);
        reportesSheet.createRow(r++).createCell(0).setCellValue("Top 5 Publicaciones por Likes");
        for (Publicacion p : topLikes) {
            Row row = reportesSheet.createRow(r++);
            row.createCell(0).setCellValue(p.getUsuario() != null ? p.getUsuario().getUsername() : "-");
            row.createCell(1).setCellValue(p.getLikes() != null ? p.getLikes() : 0);
            row.createCell(2).setCellValue(p.getTexto() != null ? (p.getTexto().length() > 100 ? p.getTexto().substring(0, 100) : p.getTexto()) : "");
        }

        return workbook;
    }

    public XSSFWorkbook generarReporteUsuario(Long id) {
        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorId(id);
        if (usuarioOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }

        Usuario u = usuarioOpt.get();
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Usuario");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Campo");
        header.createCell(1).setCellValue("Valor");

        int r = 1;
        Row row;
        row = sheet.createRow(r++); row.createCell(0).setCellValue("ID"); row.createCell(1).setCellValue(String.valueOf(u.getId()));
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Username"); row.createCell(1).setCellValue(u.getUsername());
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Email"); row.createCell(1).setCellValue(u.getEmail());
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Estado"); row.createCell(1).setCellValue(Boolean.TRUE.equals(u.getIsActive()) ? "Activo" : "Inactivo");
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Posts"); row.createCell(1).setCellValue(String.valueOf(u.getPosts() != null ? u.getPosts() : 0));
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Followers"); row.createCell(1).setCellValue(String.valueOf(u.getFollowers() != null ? u.getFollowers() : 0));
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Following"); row.createCell(1).setCellValue(String.valueOf(u.getFollowing() != null ? u.getFollowing() : 0));
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Registro"); row.createCell(1).setCellValue(u.getCreatedAt() != null ? u.getCreatedAt().toString() : "");
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Última Actualización"); row.createCell(1).setCellValue(u.getUpdatedAt() != null ? u.getUpdatedAt().toString() : "");
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Juego Favorito"); row.createCell(1).setCellValue(u.getJuegoFavorito() != null ? u.getJuegoFavorito() : "");
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Twitch"); row.createCell(1).setCellValue(u.getTwitch() != null ? u.getTwitch() : "");

        Long publicacionesCount = publicacionService.contarPublicacionesPorUsuario(u.getId());
        row = sheet.createRow(r++); row.createCell(0).setCellValue("Publicaciones Totales"); row.createCell(1).setCellValue(String.valueOf(publicacionesCount));

        return workbook;
    }
}
