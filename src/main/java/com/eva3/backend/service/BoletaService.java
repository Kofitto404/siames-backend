package com.eva3.backend.service;

import com.eva3.backend.dto.BoletaRequest;
import com.eva3.backend.dto.ItemCompraRequest;
import com.eva3.backend.model.Boleta;
import com.eva3.backend.model.DetalleBoleta;
import com.eva3.backend.model.Producto;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.repository.BoletaRepository;
import com.eva3.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioService usuarioService;

    public List<Boleta> listar() {
        return boletaRepository.findAll();
    }

    public Boleta obtener(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Boleta no encontrada"));
    }

    public List<Boleta> listarPorUsuario(Long usuarioId) {
        return boletaRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Crea una boleta para el usuario autenticado:
     * valida stock, descuenta stock, guarda el precio vigente y calcula el total.
     * Si algo falla, @Transactional revierte TODO (no se descuenta stock a medias).
     */
    @Transactional
    public Boleta crear(BoletaRequest request, String emailUsuario) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La compra debe tener al menos un producto");
        }

        Usuario usuario = usuarioService.obtenerPorEmail(emailUsuario);

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setFecha(LocalDateTime.now());

        int total = 0;

        for (ItemCompraRequest item : request.getItems()) {
            if (item.getProductoId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cada item debe indicar el producto");
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
            }

            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto no encontrado: " + item.getProductoId()));

            if (producto.getStock() < item.getCantidad()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para '" + producto.getTitulo()
                                + "'. Disponible: " + producto.getStock());
            }

            // descontar stock
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            // crear línea de detalle con el precio de ESTE momento
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            boleta.getDetalles().add(detalle);

            total += producto.getPrecio() * item.getCantidad();
        }

        boleta.setTotal(total);
        return boletaRepository.save(boleta); // cascade guarda los detalles
    }
}