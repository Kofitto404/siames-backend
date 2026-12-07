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
        String codigo = normalizarCodigo(producto.getCodigo());
        if (codigo != null && productoRepository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un producto con el código " + codigo);
        }
        Categoria categoria = categoriaService.obtener(producto.getCategoria().getId());
        producto.setId(null);
        producto.setCodigo(codigo);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        validar(datos);
        Producto existente = obtener(id);

        String codigo = normalizarCodigo(datos.getCodigo());
        if (codigo != null && productoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un producto con el código " + codigo);
        }

        existente.setCodigo(codigo);
        existente.setTitulo(datos.getTitulo());
        existente.setAutor(datos.getAutor());
        existente.setDescripcion(datos.getDescripcion());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        existente.setStockCritico(datos.getStockCritico());
        existente.setImagen(datos.getImagen());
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

    private String normalizarCodigo(String codigo) {
        return codigo == null ? null : codigo.trim().toUpperCase();
    }

    private void validar(Producto p) {
        if (p.getTitulo() == null || p.getTitulo().isBlank()
                || p.getAutor() == null || p.getAutor().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El título y el autor son obligatorios");
        }
        // Mínimo 0: un precio de 0 se considera producto gratuito (FREE).
        if (p.getPrecio() == null || p.getPrecio() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio no puede ser negativo");
        }
        if (p.getStock() == null || p.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
        }
        if (p.getStockCritico() != null && p.getStockCritico() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock crítico no puede ser negativo");
        }
        if (p.getCategoria() == null || p.getCategoria().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debe indicar la categoría");
        }
    }
}