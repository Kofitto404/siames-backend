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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.eva3.backend.model.Categoria;
import com.eva3.backend.service.CategoriaService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Categorías de los libros. La lectura es pública; crear, editar y eliminar requiere rol ADMIN.")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Operation(summary = "Listar categorías", description = "Público.")
    @ApiResponse(responseCode = "200", description = "Lista de categorías")
    @GetMapping
    public List<Categoria> listar() {
        return categoriaService.listar();
    }

    @Operation(summary = "Obtener una categoría por id", description = "Público.")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada")
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @Content)
    @GetMapping("/{id}")
    public Categoria obtener(@Parameter(description = "Id de la categoría", example = "1") @PathVariable Long id) {
        return categoriaService.obtener(id);
    }

    @Operation(summary = "Crear una categoría", description = "Solo ADMIN. El nombre es obligatorio (máximo 100 caracteres) y no puede repetirse.")
    @ApiResponse(responseCode = "201", description = "Categoría creada")
    @ApiResponse(responseCode = "400", description = "Nombre vacío o demasiado largo", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria crear(@Valid @RequestBody Categoria categoria) {
        return categoriaService.crear(categoria);
    }

    @Operation(summary = "Actualizar una categoría", description = "Solo ADMIN.")
    @ApiResponse(responseCode = "200", description = "Categoría actualizada")
    @ApiResponse(responseCode = "400", description = "Nombre vacío o demasiado largo", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @Content)
    @PutMapping("/{id}")
    public Categoria actualizar(@Parameter(description = "Id de la categoría", example = "1") @PathVariable Long id,
            @Valid @RequestBody Categoria categoria) {
        return categoriaService.actualizar(id, categoria);
    }

    @Operation(summary = "Eliminar una categoría", description = "Solo ADMIN. No se puede eliminar una categoría que tiene productos asociados.")
    @ApiResponse(responseCode = "204", description = "Categoría eliminada")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id", content = @Content)
    @ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados", content = @Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@Parameter(description = "Id de la categoría", example = "1") @PathVariable Long id) {
        categoriaService.eliminar(id);
    }
}