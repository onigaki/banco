package com.banco.service.impl;

import com.banco.domain.entity.Cuenta;
import com.banco.domain.entity.Movimiento;
import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.dto.MovimientoUpdateRequest;
import com.banco.exception.BusinessException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.mapper.MovimientoMapper;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import com.banco.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * F2/F3: registra movimientos actualizando el saldo de la cuenta dentro de una transaccion,
 * con la cuenta bloqueada para evitar condiciones de carrera.
 *
 * Para mantener consistente la cadena de saldos, solo se permite editar o eliminar
 * el ultimo movimiento de cada cuenta (como un reverso).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Override
    public MovimientoResponse registrar(MovimientoRequest request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuentaForUpdate(request.numeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", request.numeroCuenta()));
        Movimiento movimiento = cuenta.registrarMovimiento(request.valor(), request.fecha());
        movimientoRepository.save(movimiento);
        return MovimientoMapper.toResponse(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(String numeroCuenta) {
        List<Movimiento> movimientos = numeroCuenta == null || numeroCuenta.isBlank()
                ? movimientoRepository.findAll()
                : movimientoRepository.findByCuentaNumeroCuentaOrderByFechaDescIdDesc(numeroCuenta);
        return movimientos.stream().map(MovimientoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        return MovimientoMapper.toResponse(buscar(id));
    }

    @Override
    public MovimientoResponse actualizar(Long id, MovimientoUpdateRequest request) {
        Movimiento movimiento = buscar(id);
        Cuenta cuenta = bloquearCuentaYValidarUltimo(movimiento);
        cuenta.corregirMovimiento(movimiento, request.valor(), request.fecha());
        return MovimientoMapper.toResponse(movimiento);
    }

    @Override
    public void eliminar(Long id) {
        Movimiento movimiento = buscar(id);
        Cuenta cuenta = bloquearCuentaYValidarUltimo(movimiento);
        cuenta.revertirMovimiento(movimiento);
        movimientoRepository.delete(movimiento);
    }

    private Cuenta bloquearCuentaYValidarUltimo(Movimiento movimiento) {
        String numeroCuenta = movimiento.getCuenta().getNumeroCuenta();
        Cuenta cuenta = cuentaRepository.findByNumeroCuentaForUpdate(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", numeroCuenta));
        boolean esUltimo = movimientoRepository.findFirstByCuentaIdOrderByFechaDesc(cuenta.getId())
                .map(ultimo -> ultimo.getId().equals(movimiento.getId()))
                .orElse(false);
        if (!esUltimo) {
            throw new BusinessException("Solo se puede modificar o eliminar el ultimo movimiento de la cuenta");
        }
        return cuenta;
    }

    private Movimiento buscar(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", id));
    }
}
