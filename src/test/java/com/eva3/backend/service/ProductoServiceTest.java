package com.eva3.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.eva3.backend.model.Categoria;
import com.eva3.backend.model.Producto;
import com.eva3.backend.repository.DetalleBoletaRepository;
import com.eva3.backend.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaService categoriaService;
    @Mock
    private DetalleBoletaRepository detalleBoletaRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto valido() {
        Categoria c = new Categoria();
        c.setId(1L);
        Producto p = new Producto();
        p.setId(7L);
        p.setTitulo("Cien años de soledad");
        p.setAutor("Gabriel García Márquez");
        p.setPrecio(12990);
        p.setStock(10);
        p.setCategoria(c);
        return p;
    }

    private int status(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void crear_datosValidos_guardaConCategoria() {
        Producto p = valido();
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Novela");
        when(categoriaService.obtener(1L)).thenReturn(cat);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.crear(p);

        assertNull(guardado.getId()); // el id lo asigna la BD, nunca el cliente
        assertEquals("Novela", guardado.getCategoria().getNombre());
    }

    @Test
    void crear_precioCero_lanza400() {
        Producto p = valido();
        p.setPrecio(-1);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(p));

        assertEquals(400, status(e));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void crear_stockNegativo_lanza400() {
        Producto p = valido();
        p.setStock(-1);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(p));

        assertEquals(400, status(e));
    }

    @Test
    void crear_tituloVacio_lanza400() {
        Producto p = valido();
        p.setTitulo("  ");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> productoService.crear(p));

        assertEquals(400, status(e));
    }

    @Test
    void obtener_inexistente_lanza404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> productoService.obtener(99L));

        assertEquals(404, status(e));
    }

    @Test
    void eliminar_productoVendido_lanza409_yNoBorra() {
        when(productoRepository.findById(7L)).thenReturn(Optional.of(valido()));
        when(detalleBoletaRepository.existsByProductoId(7L)).thenReturn(true);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> productoService.eliminar(7L));

        assertEquals(409, status(e));
        verify(productoRepository, never()).deleteById(any());
    }

    @Test
    void eliminar_productoSinVentas_loBorra() {
        when(productoRepository.findById(7L)).thenReturn(Optional.of(valido()));
        when(detalleBoletaRepository.existsByProductoId(7L)).thenReturn(false);

        productoService.eliminar(7L);

        verify(productoRepository).deleteById(7L);
    }
}
