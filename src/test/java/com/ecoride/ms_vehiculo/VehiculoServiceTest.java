package com.ecoride.ms_vehiculo;

import com.ecoride.ms_vehiculo.dto.VehiculoRequestDTO;
import com.ecoride.ms_vehiculo.dto.VehiculoResponseDTO;
import com.ecoride.ms_vehiculo.model.Vehiculo;
import com.ecoride.ms_vehiculo.repository.VehiculoRepository;
import com.ecoride.ms_vehiculo.service.VehiculoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - VehiculoService")
class VehiculoServiceTest {

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private VehiculoService vehiculoService;

    private Vehiculo vehiculoMock;
    private VehiculoRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        vehiculoMock = new Vehiculo();
        vehiculoMock.setId(1L);
        vehiculoMock.setPlaca("ABC-123");
        vehiculoMock.setTipo("AUTO");
        vehiculoMock.setModelo("Sedan Electric");
        vehiculoMock.setEstado("DISPONIBLE");
        vehiculoMock.setNivelBateria(100.0);

        requestDTO = new VehiculoRequestDTO();
        requestDTO.setPlaca("ABC-123");
        requestDTO.setTipo("AUTO");
        requestDTO.setModelo("Sedan Electric");
    }

    @Test
    @DisplayName("Debe registrar un vehículo y retornar el DTO con estado DISPONIBLE")
    void registrar_exitoso() {
        // GIVEN
        when(vehiculoRepository.save(any(Vehiculo.class))).thenReturn(vehiculoMock);

        // WHEN
        VehiculoResponseDTO resultado = vehiculoService.registrar(requestDTO);

        // THEN
        assertNotNull(resultado);
        assertEquals("ABC-123", resultado.getPlaca());
        assertEquals("AUTO", resultado.getTipo());
        assertEquals("DISPONIBLE", resultado.getEstado());
        verify(vehiculoRepository, times(1)).save(any(Vehiculo.class));
    }

    @Test
    @DisplayName("Debe listar solo los vehículos con estado DISPONIBLE")
    void listarDisponibles_retornaVehiculosDisponibles() {
        // GIVEN
        when(vehiculoRepository.findByEstado("DISPONIBLE")).thenReturn(List.of(vehiculoMock));

        // WHEN
        List<VehiculoResponseDTO> resultado = vehiculoService.listarDisponibles();

        // THEN
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("DISPONIBLE", resultado.get(0).getEstado());
        verify(vehiculoRepository, times(1)).findByEstado("DISPONIBLE");
    }

    @Test
    @DisplayName("Debe retornar todos los vehículos sin filtrar por estado")
    void listarTodos_retornaListaCompleta() {
        // GIVEN
        Vehiculo segundo = new Vehiculo();
        segundo.setId(2L);
        segundo.setPlaca("DEF-456");
        segundo.setTipo("MOTO");
        segundo.setModelo("Sport Electric");
        segundo.setEstado("NO_DISPONIBLE");
        segundo.setNivelBateria(50.0);

        when(vehiculoRepository.findAll()).thenReturn(Arrays.asList(vehiculoMock, segundo));

        // WHEN
        List<VehiculoResponseDTO> resultado = vehiculoService.listarTodos();

        // THEN
        assertEquals(2, resultado.size());
        verify(vehiculoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe retornar el vehículo correcto cuando el ID existe")
    void obtenerPorId_idExistente_retornaVehiculo() {
        // GIVEN
        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculoMock));

        // WHEN
        VehiculoResponseDTO resultado = vehiculoService.obtenerPorId(1L);

        // THEN
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("ABC-123", resultado.getPlaca());
        verify(vehiculoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el ID no existe")
    void obtenerPorId_idInexistente_lanzaExcepcion() {
        // GIVEN
        when(vehiculoRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN / THEN
        assertThrows(ResponseStatusException.class,
                () -> vehiculoService.obtenerPorId(99L));
        verify(vehiculoRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Debe actualizar placa, tipo y modelo del vehículo")
    void actualizar_vehiculoExistente_actualizaDatos() {
        // GIVEN
        VehiculoRequestDTO updateDTO = new VehiculoRequestDTO();
        updateDTO.setPlaca("XYZ-999");
        updateDTO.setTipo("MOTO");
        updateDTO.setModelo("Sport Pro");

        Vehiculo actualizado = new Vehiculo();
        actualizado.setId(1L);
        actualizado.setPlaca("XYZ-999");
        actualizado.setTipo("MOTO");
        actualizado.setModelo("Sport Pro");
        actualizado.setEstado("DISPONIBLE");
        actualizado.setNivelBateria(100.0);

        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculoMock));
        when(vehiculoRepository.save(any(Vehiculo.class))).thenReturn(actualizado);

        // WHEN
        VehiculoResponseDTO resultado = vehiculoService.actualizar(1L, updateDTO);

        // THEN
        assertNotNull(resultado);
        assertEquals("XYZ-999", resultado.getPlaca());
        assertEquals("MOTO", resultado.getTipo());
        verify(vehiculoRepository, times(1)).findById(1L);
        verify(vehiculoRepository, times(1)).save(any(Vehiculo.class));
    }

    @Test
    @DisplayName("Debe eliminar el vehículo cuando el ID existe")
    void eliminar_idExistente_eliminaCorrectamente() {
        // GIVEN
        when(vehiculoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehiculoRepository).deleteById(1L);

        // WHEN
        assertDoesNotThrow(() -> vehiculoService.eliminar(1L));

        // THEN
        verify(vehiculoRepository, times(1)).existsById(1L);
        verify(vehiculoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debe lanzar excepción al intentar eliminar ID que no existe")
    void eliminar_idInexistente_lanzaExcepcion() {
        // GIVEN
        when(vehiculoRepository.existsById(99L)).thenReturn(false);

        // WHEN / THEN
        assertThrows(ResponseStatusException.class,
                () -> vehiculoService.eliminar(99L));
        verify(vehiculoRepository, never()).deleteById(anyLong());
    }
}
