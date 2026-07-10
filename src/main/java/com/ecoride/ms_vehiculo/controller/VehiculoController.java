package com.ecoride.ms_vehiculo.controller;

import com.ecoride.ms_vehiculo.assembler.VehiculoModelAssembler;
import com.ecoride.ms_vehiculo.dto.VehiculoRequestDTO;
import com.ecoride.ms_vehiculo.dto.VehiculoResponseDTO;
import com.ecoride.ms_vehiculo.service.VehiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Vehículos", description = "Gestión de vehículos de la plataforma EcoRide")
@RestController
@RequestMapping("/api/v1/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final VehiculoModelAssembler assembler;

    @Operation(summary = "Listar todos los vehículos")
    @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente")
    @GetMapping
    public ResponseEntity<CollectionModel<VehiculoResponseDTO>> listarTodos() {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.listarTodos().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(vehiculos));
    }

    @Operation(summary = "Listar vehículos disponibles")
    @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente")
    @GetMapping("/disponibles")
    public ResponseEntity<CollectionModel<VehiculoResponseDTO>> obtenerDisponibles() {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.listarDisponibles().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(vehiculos));
    }

    @Operation(summary = "Obtener vehículo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo encontrado"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VehiculoResponseDTO> buscarPorId(
            @Parameter(description = "ID del vehículo") @PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(vehiculoService.obtenerPorId(id)));
    }

    @Operation(summary = "Registrar un nuevo vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Vehículo registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping
    public ResponseEntity<VehiculoResponseDTO> guardar(@Valid @RequestBody VehiculoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assembler.toModel(vehiculoService.registrar(request)));
    }

    @Operation(summary = "Actualizar un vehículo existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vehículo actualizado correctamente"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VehiculoResponseDTO> actualizar(
            @Parameter(description = "ID del vehículo") @PathVariable Long id,
            @Valid @RequestBody VehiculoRequestDTO request) {
        return ResponseEntity.ok(assembler.toModel(vehiculoService.actualizar(id, request)));
    }

    @Operation(summary = "Eliminar un vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Vehículo eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Vehículo no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del vehículo") @PathVariable Long id) {
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
