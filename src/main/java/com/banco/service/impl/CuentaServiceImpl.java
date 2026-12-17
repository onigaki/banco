package com.banco.service.impl;

import com.banco.domain.entity.Cliente;
import com.banco.domain.entity.Cuenta;
import com.banco.dto.CuentaPatchRequest;
import com.banco.dto.CuentaRequest;
import com.banco.dto.CuentaResponse;
import com.banco.dto.CuentaUpdateRequest;
import com.banco.exception.BusinessException;
import com.banco.exception.DuplicateResourceException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.mapper.CuentaMapper;
import com.banco.repository.ClienteRepository;
import com.banco.repository.CuentaRepository;
import com.banco.service.CuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementacion de {@link CuentaService}.
 * <p>
 * Una cuenta nueva empieza con el saldo disponible igual al saldo inicial, y no se crean cuentas
 * para clientes inactivos.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;

    @Override
    public CuentaResponse crear(CuentaRequest request) {
        if (cuentaRepository.existsByNumeroCuenta(request.numeroCuenta())) {
            throw new DuplicateResourceException("Ya existe la cuenta " + request.numeroCuenta());
        }
        Cliente cliente = clienteRepository.findByClienteId(request.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.clienteId()));
        if (!cliente.estaActivo()) {
            throw new BusinessException("El cliente " + cliente.getClienteId() + " esta inactivo");
        }

        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(request.numeroCuenta());
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setSaldoInicial(request.saldoInicial());
        cuenta.setSaldoDisponible(request.saldoInicial());
        cuenta.setEstado(request.estado() == null || request.estado());
        cuenta.setCliente(cliente);
        return CuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listar(String clienteId) {
        List<Cuenta> cuentas = clienteId == null || clienteId.isBlank()
                ? cuentaRepository.findAll()
                : cuentaRepository.findByClienteClienteId(clienteId);
        return cuentas.stream().map(CuentaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse obtener(String numeroCuenta) {
        return CuentaMapper.toResponse(buscar(numeroCuenta));
    }

    @Override
    public CuentaResponse actualizar(String numeroCuenta, CuentaUpdateRequest request) {
        Cuenta cuenta = buscar(numeroCuenta);
        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setEstado(request.estado());
        return CuentaMapper.toResponse(cuenta);
    }

    @Override
    public CuentaResponse actualizarParcial(String numeroCuenta, CuentaPatchRequest request) {
        Cuenta cuenta = buscar(numeroCuenta);
        if (request.tipoCuenta() != null) {
            cuenta.setTipoCuenta(request.tipoCuenta());
        }
        if (request.estado() != null) {
            cuenta.setEstado(request.estado());
        }
        return CuentaMapper.toResponse(cuenta);
    }

    @Override
    public void eliminar(String numeroCuenta) {
        cuentaRepository.delete(buscar(numeroCuenta));
    }

    private Cuenta buscar(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", numeroCuenta));
    }
}
