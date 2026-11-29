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

    // En producción define ADMIN_PASSWORD; el valor por defecto es solo para
    // desarrollo.
    @Value("${app.admin-password:admin123}")
    private String adminPassword;

    private record Semilla(String titulo, String autor, String categoria, int precio, int stock) {
    }

    @Override
    public void run(String... args) {
        sembrarAdmin();
        sembrarCategorias();
        sembrarProductos();
    }

    private void sembrarAdmin() {
        if (usuarioService.listar().isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setEmail("admin@siames.cl");
            admin.setPassword(adminPassword);
            admin.setRol(Rol.ADMIN);
            usuarioService.crear(admin);
        }
    }

    // Solo se siembra si la tabla está vacía: no pisa lo que ya exista en la BD.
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
                new Semilla("El Principito", "Antoine de Saint-Exupéry", "Infantiles", 12000, 50),
                new Semilla("La Casa de los Espíritus", "Isabel Allende", "Novela", 18000, 12),
                new Semilla("Fundamentos de Programación", "Luis Miguel López", "Académico", 35000, 5),
                new Semilla("Hábitos Atómicos", "James Clear", "Autoayuda", 22000, 37),
                new Semilla("El Hobbit", "J.R.R. Tolkien", "Fantasía", 16000, 23),
                new Semilla("La Ciencia de la Cocina", "Harold McGee", "Gastronomía", 28000, 19),
                new Semilla("La Vuelta Al Mundo En 80 Dias", "Julio Verne", "Infantiles", 10000, 27),
                new Semilla("El arte de la guerra", "Sun Tzu", "Filosófico", 28000, 42),
                new Semilla("1984", "George Orwell", "Novela", 8900, 15),
                new Semilla("Sub-Terra", "Baldomero Lillo", "Cuentos", 12750, 33),
                new Semilla("Abejas - Una Guía Para Curiosos", "Susan E. Clark", "Ciencia", 9000, 8),
                new Semilla("Nepal - Panda Rojo", "Concepción Cortés", "Infantiles", 7000, 4),
                new Semilla("Root: El Juego de Rol", "Magpie Games", "Juegos de Mesa", 39990, 14),
                new Semilla("Catan: El Juego", "Devir", "Juegos de Mesa", 35000, 20),
                new Semilla("Uno", "Mattel", "Juegos de Mesa", 4000, 50));

        for (Semilla s : catalogo) {
            Categoria categoria = porNombre.get(s.categoria());
            if (categoria == null) {
                continue; // la categoría no existe en la BD: se omite el producto
            }
            productoService.crear(
                    new Producto(null, s.titulo(), s.autor(), s.precio(), s.stock(), categoria));
        }
    }
}