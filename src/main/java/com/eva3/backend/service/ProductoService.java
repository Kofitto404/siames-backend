package com.eva3.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eva3.backend.model.Categoria;
import com.eva3.backend.model.Producto;
import com.eva3.backend.repository.DetalleBoletaRepository;
import com.eva3.backend.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final DetalleBoletaRepository detalleBoletaRepository;

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public List<Producto> listarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public List<Producto> buscarPorTitulo(String titulo) {
        return productoRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public Producto crear(Producto producto) {
        validar(producto);
        Categoria categoria = categoriaService.obtener(producto.getCategoria().getId());
        producto.setId(null);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        validar(datos);
        Producto existente = obtener(id);
        existente.setTitulo(datos.getTitulo());
        existente.setAutor(datos.getAutor());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        existente.setCategoria(categoriaService.obtener(datos.getCategoria().getId()));
        return productoRepository.save(existente);
    }

    public void eliminar(Long id) {
        obtener(id);
        if (detalleBoletaRepository.existsByProductoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el producto ya figura en boletas");
        }
        productoRepository.deleteById(id);
    }

    private void validar(Producto p) {
        if (p.getTitulo() == null || p.getTitulo().isBlank()
                || p.getAutor() == null || p.getAutor().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El título y el autor son obligatorios");
        }
        if (p.getPrecio() == null || p.getPrecio() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio debe ser mayor a 0");
        }
        if (p.getStock() == null || p.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
        }
        if (p.getCategoria() == null || p.getCategoria().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debe indicar la categoría");
        }
    }
}