package com.example.ProyectoZYNC.controller;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.model.Role;
import com.example.ProyectoZYNC.model.Usuario;
import com.example.ProyectoZYNC.service.PublicacionService;
import com.example.ProyectoZYNC.service.UsuarioService;
import com.example.ProyectoZYNC.service.ExcelService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PublicacionService publicacionService;

    @Autowired
    private ExcelService excelService;

    private boolean isAdmin(HttpSession session) {
        UsuarioDTO usuario = (UsuarioDTO) session.getAttribute("usuario");
        return usuario != null && Role.ADMIN.name().equals(usuario.getRole());
    }

    @GetMapping("")
    public String adminPanel(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        Long totalUsuarios = usuarioService.contarUsuariosActivos();
        Long totalPublicaciones = publicacionService.contarPublicacionesActivas();

        model.addAttribute("totalUsuarios", totalUsuarios);
        model.addAttribute("totalPublicaciones", totalPublicaciones);
        model.addAttribute("titulo", "Panel de Administración");
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("activePage", "admin");

        return "admin/panel";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(@RequestParam(value = "filter", required = false) String filter,
                                HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        List<Usuario> usuarios;
        String titulo = "Gestión de Usuarios";

        if ("inactive".equals(filter)) {
            usuarios = usuarioService.obtenerUsuariosInactivos();
            titulo = "Usuarios Suspendidos";
            model.addAttribute("filterActive", "inactive");
        } else {
            usuarios = usuarioService.obtenerTodosLosUsuarios();
            model.addAttribute("filterActive", "all");
        }

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("titulo", titulo);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("activePage", "admin/usuarios");

        return "admin/usuarios";
    }

    @GetMapping("/usuarios/{id}")
    public String verUsuario(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorId(id);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/admin/usuarios?error=user_not_found";
        }

        Usuario usuario = usuarioOpt.get();
        Long publicacionesCount = publicacionService.contarPublicacionesPorUsuario(id);

        model.addAttribute("usuarioDetalle", usuario);
        model.addAttribute("publicacionesCount", publicacionesCount);
        model.addAttribute("titulo", "Detalles de " + usuario.getUsername());
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("activePage", "admin/usuarios");

        return "admin/usuario-detalle";
    }

    @PostMapping("/usuarios/{id}/toggle-status")
    public String toggleUsuarioStatus(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorId(id);
            if (usuarioOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
                return "redirect:/admin/usuarios";
            }

            Usuario usuario = usuarioOpt.get();

            if (usuario.getRole().equals(Role.ADMIN)) {
                redirectAttributes.addFlashAttribute("error", "No se puede suspender a un administrador.");
                return "redirect:/admin/usuarios";
            }

            usuario.setIsActive(!usuario.getIsActive());
            usuarioService.actualizarUsuario(usuario);

            String accion = usuario.getIsActive() ? "reactivado" : "suspendido";
            redirectAttributes.addFlashAttribute("success", "Usuario " + accion + " correctamente.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cambiar estado del usuario: " + e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/eliminar-permanente")
    public String eliminarUsuarioPermanente(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioService.obtenerUsuarioPorId(id);
            if (usuarioOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
                return "redirect:/admin/usuarios";
            }

            Usuario usuario = usuarioOpt.get();

            if (usuario.getRole().equals(Role.ADMIN)) {
                redirectAttributes.addFlashAttribute("error", "No se puede eliminar a un administrador.");
                return "redirect:/admin/usuarios";
            }

            usuarioService.eliminarUsuarioPermanente(id);
            redirectAttributes.addFlashAttribute("success", "Usuario eliminado permanentemente.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar usuario: " + e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @GetMapping("/reportes")
    public String reportes(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/home?error=access_denied";
        }

        // Estadísticas de usuarios
        model.addAttribute("totalUsuarios", usuarioService.contarUsuariosActivos());
        model.addAttribute("usuariosInactivos", usuarioService.contarUsuariosInactivos());

        LocalDateTime haceUnaSemana = LocalDateTime.now().minusDays(7);
        LocalDateTime hoy = LocalDateTime.now();
        model.addAttribute("nuevosUsuariosSemana", usuarioService.contarUsuariosNuevosPorPeriodo(haceUnaSemana, hoy));

        model.addAttribute("usuariosMasPublicaciones", usuarioService.obtenerUsuariosConMasPublicaciones(5));
        model.addAttribute("usuariosMasSeguidores", usuarioService.obtenerUsuariosConMasSeguidores(5));

        // Estadísticas de publicaciones
        model.addAttribute("totalPublicaciones", publicacionService.contarPublicacionesActivas());
        model.addAttribute("publicacionesInactivas", publicacionService.contarPublicacionesInactivas());
        model.addAttribute("nuevasPublicacionesSemana", publicacionService.contarPublicacionesNuevasPorPeriodo(haceUnaSemana, hoy));
        model.addAttribute("publicacionesMasLikes", publicacionService.obtenerPublicacionesConMasLikes(5));

        model.addAttribute("titulo", "Reportes y Estadísticas");
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("activePage", "admin/reportes");

        return "admin/reportes";
    }

    @GetMapping("/export")
    public void exportarDatos(HttpSession session, HttpServletResponse response) throws java.io.IOException {
        if (!isAdmin(session)) {
            response.sendRedirect("/home?error=access_denied");
            return;
        }

        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = excelService.generarReporteGeneral();

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String filename = "reportes_" + java.time.LocalDate.now().toString() + ".xlsx";
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        java.io.OutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
        workbook.close();
    }

    @GetMapping("/usuarios/{id}/export")
    public void exportarUsuario(@PathVariable Long id, HttpSession session, HttpServletResponse response) throws java.io.IOException {
        if (!isAdmin(session)) {
            response.sendRedirect("/home?error=access_denied");
            return;
        }
        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook;
        try {
            workbook = excelService.generarReporteUsuario(id);
        } catch (RuntimeException e) {
            response.sendRedirect("/admin/usuarios?error=user_not_found");
            return;
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String filename = "usuario_" + id + "_" + java.time.LocalDate.now() + ".xlsx";
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        java.io.OutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
        workbook.close();
    }
}
