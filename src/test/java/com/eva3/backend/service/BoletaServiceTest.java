package com.eva3.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.eva3.backend.dto.BoletaRequest;
import com.eva3.backend.dto.ItemCompraRequest;
import com.eva3.backend.model.Boleta;
import com.eva3.backend.model.Producto;
import com.eva3.backend.model.TipoEntrega;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.repository.BoletaRepository;
import com.eva3.backend.repository.ProductoRepository;

/**
 * Pruebas unitarias de la lógica de negocio de las compras.
 * Usan Mockito: no necesitan Oracle ni levantar Spring.
 */
@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    private static final String EMAIL = "cliente@siames.cl";

    @Mock
    private BoletaRepository boletaRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private BoletaService boletaService;

    @BeforeEach
    void setUp() {
        Usuario cliente = new Usuario();
        cliente.setEmail(EMAIL);
        lenient().when(usuarioService.obtenerPorEmail(EMAIL)).thenReturn(cliente);
    }

    private Producto producto(Long id, int precio, int stock) {
        Producto p = new Producto();
        p.setId(id);
        p.setTitulo("Libro " + id);
        p.setAutor("Autor");
        p.setPrecio(precio);
        p.setStock(stock);
        return p;
    }

    private ItemCompraRequest item(Long productoId, Integer cantidad) {
        ItemCompraRequest i = new ItemCompraRequest();
        i.setProductoId(productoId);
        i.setCantidad(cantidad);
        return i;
    }

    private BoletaRequest request(ItemCompraRequest... items) {
        BoletaRequest r = new BoletaRequest();
        r.setItems(List.of(items));
        return r;
    }

    private BoletaRequest requestConEnvio(String direccion, ItemCompraRequest... items) {
        BoletaRequest r = request(items);
        r.setTipoEntrega(TipoEntrega.ENVIO);
        r.setDireccionEnvio(direccion);
        return r;
    }

    private int status(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void crear_calculaTotal_descuentaStock_yGuardaPrecioUnitario() {
        Producto p = producto(1L, 10000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta b = boletaService.crear(request(item(1L, 2)), EMAIL);

        assertEquals(20000, b.getTotal());
        assertEquals(3, p.getStock());
        assertEquals(1, b.getDetalles().size());
        assertEquals(10000, b.getDetalles().get(0).getPrecioUnitario());
        assertEquals(2, b.getDetalles().get(0).getCantidad());
        assertEquals(EMAIL, b.getUsuario().getEmail());
        verify(productoRepository).save(p);
    }

    @Test
    void crear_conVariosProductos_sumaTodasLasLineas() {
        Producto p1 = producto(1L, 10000, 5);
        Producto p2 = producto(2L, 5000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p1));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(p2));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta b = boletaService.crear(request(item(1L, 2), item(2L, 1)), EMAIL);

        assertEquals(25000, b.getTotal()); // 2 x 10000 + 1 x 5000
        assertEquals(2, b.getDetalles().size());
    }

    @Test
    void crear_stockInsuficiente_lanza409_yNoGuardaNada() {
        Producto p = producto(1L, 10000, 1);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(request(item(1L, 3)), EMAIL));

        assertEquals(409, status(e));
        assertEquals(1, p.getStock()); // el stock no se tocó
        verify(productoRepository, never()).save(any());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void crear_cantidadCero_lanza400() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(request(item(1L, 0)), EMAIL));

        assertEquals(400, status(e));
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void crear_productoInexistente_lanza404() {
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(request(item(999L, 1)), EMAIL));

        assertEquals(404, status(e));
    }

    @Test
    void crear_sinProductoIndicado_lanza400() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(request(item(null, 1)), EMAIL));

        assertEquals(400, status(e));
    }

    @Test
    void crear_sinItems_lanza400() {
        BoletaRequest vacia = new BoletaRequest();
        vacia.setItems(List.of());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(vacia, EMAIL));

        assertEquals(400, status(e));
    }

    @Test
    void crear_sinTipoEntrega_esRetiro_sinCostoDeEnvio() {
        Producto p = producto(1L, 10000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta b = boletaService.crear(request(item(1L, 1)), EMAIL);

        assertEquals(TipoEntrega.RETIRO, b.getTipoEntrega());
        assertEquals(0, b.getCostoEnvio());
        assertNull(b.getDireccionEnvio());
        assertEquals(10000, b.getTotal());
    }

    @Test
    void crear_envioBajoElUmbral_sumaElEnvio_yGuardaLaDireccion() {
        Producto p = producto(1L, 10000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta b = boletaService.crear(requestConEnvio("  Av. Siempre Viva 742  ", item(1L, 1)), EMAIL);

        assertEquals(TipoEntrega.ENVIO, b.getTipoEntrega());
        assertEquals(2000, b.getCostoEnvio());
        assertEquals(12000, b.getTotal()); // 10000 de productos + 2000 de envío
        assertEquals("Av. Siempre Viva 742", b.getDireccionEnvio()); // sin espacios sobrantes
        assertEquals(10000, b.getDetalles().get(0).getPrecioUnitario()); // las líneas solo suman productos
    }

    @Test
    void crear_envioDesdeElUmbral_esGratis() {
        Producto p = producto(1L, 10000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta b = boletaService.crear(requestConEnvio("Av. Siempre Viva 742", item(1L, 3)), EMAIL);

        assertEquals(0, b.getCostoEnvio());
        assertEquals(30000, b.getTotal()); // 30000 exactos ya califican para envío gratis
    }

    @Test
    void crear_retiro_ignoraLaDireccionRecibida() {
        Producto p = producto(1L, 10000, 5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));
        BoletaRequest r = request(item(1L, 1));
        r.setTipoEntrega(TipoEntrega.RETIRO);
        r.setDireccionEnvio("Calle falsa 123");

        Boleta b = boletaService.crear(r, EMAIL);

        assertNull(b.getDireccionEnvio());
        assertEquals(0, b.getCostoEnvio());
        assertEquals(10000, b.getTotal());
    }

    @Test
    void crear_envioSinDireccion_lanza400_yNoGuardaNada() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(requestConEnvio("   ", item(1L, 1)), EMAIL));

        assertEquals(400, status(e));
        verify(productoRepository, never()).save(any());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void crear_envioConDireccionDeMasDe300Caracteres_lanza400() {
        String larga = "x".repeat(301);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> boletaService.crear(requestConEnvio(larga, item(1L, 1)), EMAIL));

        assertEquals(400, status(e));
        verify(boletaRepository, never()).save(any());
    }
}