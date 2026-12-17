package com.banco.controller;

import com.banco.dto.ClientePatchRequest;
import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;
import com.banco.dto.ClienteUpdateRequest;
import com.banco.service.ClienteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de {@code /clientes}.
 * <p>
 * Los clientes se identifican por su clave de negocio {@code clienteId} y no por el id interno,
 * para que la URL no dependa de la secuencia de la base de datos.
 */
@Tag(name = "Clientes")
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse creado = clienteService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{clienteId}").buildAndExpand(creado.clienteId()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return clienteService.listar();
    }

    @GetMapping("/{clienteId}")
    public ClienteResponse obtener(@PathVariable String clienteId) {
        return clienteService.obtener(clienteId);
    }

    @PutMapping("/{clienteId}")
    public ClienteResponse actualizar(@PathVariable String clienteId,
                                      @Valid @RequestBody ClienteUpdateRequest request) {
        return clienteService.actualizar(clienteId, request);
    }

    @PatchMapping("/{clienteId}")
    public ClienteResponse actualizarParcial(@PathVariable String clienteId,
                                             @Valid @RequestBody ClientePatchRequest request) {
        return clienteService.actualizarParcial(clienteId, request);
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> eliminar(@PathVariable String clienteId) {
        clienteService.eliminar(clienteId);
        return ResponseEntity.noContent().build();
    }
}
