package com.eva3.backend.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eva3.backend.model.Categoria;
import com.eva3.backend.model.Producto;
import com.eva3.backend.model.Rol;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.service.CategoriaService;
import com.eva3.backend.service.ProductoService;
import com.eva3.backend.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final ProductoService productoService;

    // Umbral de alerta de stock crítico para los productos semilla.
    private static final int STOCK_CRITICO_INICIAL = 5;

    @Value("${app.admin-password:admin123}")
    private String adminPassword;
    private static final String PASSWORD_VENDEDOR_DEMO = "vendedor123";
    private static final String PASSWORD_CLIENTE_DEMO = "cliente123";

    private record Semilla(String codigo, String titulo, String autor, String categoria, int precio, int stock) {
    }

    @Override
    public void run(String... args) {
        sembrarAdmin();
        sembrarUsuariosDemo();
        sembrarCategorias();
        sembrarProductos();
    }

    private void sembrarAdmin() {
        if (usuarioService.listar().isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setApellidos("Siames");
            admin.setEmail("admin@duoc.cl");
            admin.setPassword(adminPassword);
            admin.setRol(Rol.ADMIN);
            usuarioService.crear(admin);
        }
    }

    private void sembrarUsuariosDemo() {
        sembrarUsuario("vendedor@duoc.cl", "Vendedor", "Demo", PASSWORD_VENDEDOR_DEMO, Rol.VENDEDOR);
        sembrarUsuario("cliente@duoc.cl", "Cliente", "Demo", PASSWORD_CLIENTE_DEMO, Rol.CLIENTE);
    }

    private void sembrarUsuario(String email, String nombre, String apellidos, String password, Rol rol) {
        boolean existe = usuarioService.listar().stream()
                .anyMatch(u -> email.equalsIgnoreCase(u.getEmail()));
        if (existe) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);
        usuario.setPassword(password);
        usuario.setRol(rol);
        usuarioService.crear(usuario);
    }

    private void sembrarCategorias() {
        if (!categoriaService.listar().isEmpty()) {
            return;
        }
        List.of("Novela", "Fantasía", "Infantiles", "Ciencia", "Filosófico", "Gastronomía",
                "Cuentos", "Académico", "Autoayuda", "Chilenos", "Juegos de Mesa")
                .forEach(nombre -> categoriaService.crear(new Categoria(null, nombre)));
    }

    private void sembrarProductos() {
        if (!productoService.listar().isEmpty()) {
            return;
        }
        Map<String, Categoria> porNombre = new HashMap<>();
        categoriaService.listar().forEach(c -> porNombre.put(c.getNombre(), c));

        List<Semilla> catalogo = List.of(
                new Semilla("LIB-001", "El Principito", "Antoine de Saint-Exupéry", "Infantiles", 12000, 50),
                new Semilla("LIB-002", "La Casa de los Espíritus", "Isabel Allende", "Novela", 18000, 12),
                new Semilla("LIB-003", "Fundamentos de Programación", "Luis Miguel López", "Académico", 35000, 5),
                new Semilla("LIB-004", "Hábitos Atómicos", "James Clear", "Autoayuda", 22000, 37),
                new Semilla("LIB-005", "El Hobbit", "J.R.R. Tolkien", "Fantasía", 16000, 23),
                new Semilla("LIB-006", "La Ciencia de la Cocina", "Harold McGee", "Gastronomía", 28000, 19),
                new Semilla("LIB-007", "La Vuelta Al Mundo En 80 Dias", "Julio Verne", "Infantiles", 10000, 27),
                new Semilla("LIB-008", "El arte de la guerra", "Sun Tzu", "Filosófico", 28000, 42),
                new Semilla("LIB-009", "1984", "George Orwell", "Novela", 8900, 15),
                new Semilla("LIB-010", "Sub-Terra", "Baldomero Lillo", "Cuentos", 12750, 33),
                new Semilla("LIB-011", "Abejas - Una Guía Para Curiosos", "Susan E. Clark", "Ciencia", 9000, 8),
                new Semilla("LIB-012", "Nepal - Panda Rojo", "Concepción Cortés", "Infantiles", 7000, 4),
                new Semilla("JUE-001", "Root: El Juego de Rol", "Magpie Games", "Juegos de Mesa", 39990, 14),
                new Semilla("JUE-002", "Catan: El Juego", "Devir", "Juegos de Mesa", 35000, 20),
                new Semilla("JUE-003", "Uno", "Mattel", "Juegos de Mesa", 4000, 50));

        for (Semilla s : catalogo) {
            Categoria categoria = porNombre.get(s.categoria());
            if (categoria == null) {
                continue; // la categoría no existe en la BD: se omite el producto
            }
            // Orden: id, codigo, titulo, autor, descripcion, precio, stock, stockCritico,
            // imagen, categoria
            productoService.crear(new Producto(
                    null, s.codigo(), s.titulo(), s.autor(), null,
                    s.precio(), s.stock(), STOCK_CRITICO_INICIAL, null, categoria));
        }
    }
}