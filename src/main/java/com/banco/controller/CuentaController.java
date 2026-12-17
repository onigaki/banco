package com.banco.controller;

import com.banco.dto.CuentaPatchRequest;
import com.banco.dto.CuentaRequest;
import com.banco.dto.CuentaResponse;
import com.banco.dto.CuentaUpdateRequest;
import com.banco.service.CuentaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de {@code /cuentas}, identificadas por su numero de cuenta.
 * <p>
 * El saldo no se edita desde aqui: solo cambia mediante movimientos, para conservar la trazabilidad.
 */
@Tag(name = "Cuentas")
@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {
        CuentaResponse creada = cuentaService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{numeroCuenta}").buildAndExpand(creada.numeroCuenta()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping
    public List<CuentaResponse> listar(@RequestParam(required = false) String clienteId) {
        return cuentaService.listar(clienteId);
    }

    @GetMapping("/{numeroCuenta}")
    public CuentaResponse obtener(@PathVariable String numeroCuenta) {
        return cuentaService.obtener(numeroCuenta);
    }

    @PutMapping("/{numeroCuenta}")
    public CuentaResponse actualizar(@PathVariable String numeroCuenta,
                                     @Valid @RequestBody CuentaUpdateRequest request) {
        return cuentaService.actualizar(numeroCuenta, request);
    }

    @PatchMapping("/{numeroCuenta}")
    public CuentaResponse actualizarParcial(@PathVariable String numeroCuenta,
                                            @RequestBody CuentaPatchRequest request) {
        return cuentaService.actualizarParcial(numeroCuenta, request);
    }

    @DeleteMapping("/{numeroCuenta}")
    public ResponseEntity<Void> eliminar(@PathVariable String numeroCuenta) {
        cuentaService.eliminar(numeroCuenta);
        return ResponseEntity.noContent().build();
    }
}
