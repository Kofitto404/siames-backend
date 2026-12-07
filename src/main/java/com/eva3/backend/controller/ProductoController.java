package com.eva3.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.eva3.backend.model.Producto;
import com.eva3.backend.service.ProductoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de libros. La lectura es pública; crear, editar y eliminar requiere rol ADMIN.")
public class ProductoController {

    private final ProductoService productoService;

    // GET /api/v1/productos?titulo=cien | ?categoriaId=2 | sin filtros
    @Operation(summary = "Listar productos", description = "Devuelve todo el catálogo. Con `titulo` filtra por coincidencia parcial; con `categoriaId` filtra por categoría. "
            + "Si se envían ambos, tiene prioridad `titulo`. Público.")
    @ApiResponse(responseCode = "200", description = "Lista de productos (vacía si no hay coincidencias)")
    @GetMapping
    public List<Producto> listar(
            @Parameter(description = "Texto a buscar dentro del título", example = "hobbit") @RequestParam(required = false) String titulo,
            @Parameter(description = "Id de la categoría", example = "2") @RequestParam(required = false) Long categoriaId) {
        if (titulo != null && !titulo.isBlank()) {
            return productoService.buscarPorTitulo(titulo);
        }
        if (categoriaId != null) {
            return productoService.listarPorCategoria(categoriaId);
        }
        return productoService.listar();
    }

    @Operation(summary = "Obtener un producto por id", description = "Público.")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id", content = @Content)
    @GetMapping("/{id}")
    public Producto obtener(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
        return productoService.obtener(id);
    }

    @Operation(summary = "Crear un producto", description = "Solo ADMIN. Código, título y autor son obligatorios, el precio debe ser mayor o igual a 0, el stock no puede ser negativo "
            + "y se debe indicar la categoría (por su id).")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto producto) {
        return productoService.crear(producto);
    }

    @Operation(summary = "Actualizar un producto", description = "Solo ADMIN. Aplica las mismas validaciones que la creación.")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id", content = @Content)
    @PutMapping("/{id}")
    public Producto actualizar(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id,
            @Valid @RequestBody Producto producto) {
        return productoService.actualizar(id, producto);
    }

    @Operation(summary = "Eliminar un producto", description = "Solo ADMIN. No se puede eliminar un producto que ya aparece en alguna boleta.")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id", content = @Content)
    @ApiResponse(responseCode = "409", description = "El producto está asociado a boletas", content = @Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
        productoService.eliminar(id);
    }
}