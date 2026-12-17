package com.banco.service.impl;

import com.banco.domain.entity.Cliente;
import com.banco.dto.ClientePatchRequest;
import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;
import com.banco.dto.ClienteUpdateRequest;
import com.banco.exception.DuplicateResourceException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.mapper.ClienteMapper;
import com.banco.repository.ClienteRepository;
import com.banco.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementacion de {@link ClienteService}.
 * <p>
 * Valida la unicidad antes de guardar para responder 409 con un mensaje claro,
 * en lugar de depender del error de la base de datos.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByClienteId(request.clienteId().trim())) {
            throw new DuplicateResourceException("Ya existe un cliente con clienteId " + request.clienteId());
        }
        if (clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new DuplicateResourceException("Ya existe un cliente con identificacion " + request.identificacion());
        }
        Cliente cliente = ClienteMapper.toEntity(request);
        cliente.setContrasena(passwordEncoder.encode(request.contrasena()));
        return ClienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(ClienteMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(String clienteId) {
        return ClienteMapper.toResponse(buscar(clienteId));
    }

    @Override
    public ClienteResponse actualizar(String clienteId, ClienteUpdateRequest request) {
        Cliente cliente = buscar(clienteId);
        if (!cliente.getIdentificacion().equals(request.identificacion())
                && clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new DuplicateResourceException("Ya existe un cliente con identificacion " + request.identificacion());
        }
        cliente.setNombre(request.nombre());
        cliente.setGenero(request.genero());
        cliente.setEdad(request.edad());
        cliente.setIdentificacion(request.identificacion());
        cliente.setDireccion(request.direccion());
        cliente.setTelefono(request.telefono());
        cliente.setEstado(request.estado());
        if (request.contrasena() != null) {
            cliente.setContrasena(passwordEncoder.encode(request.contrasena()));
        }
        return ClienteMapper.toResponse(cliente);
    }

    @Override
    public ClienteResponse actualizarParcial(String clienteId, ClientePatchRequest request) {
        Cliente cliente = buscar(clienteId);
        if (request.nombre() != null) {
            cliente.setNombre(request.nombre());
        }
        if (request.genero() != null) {
            cliente.setGenero(request.genero());
        }
        if (request.edad() != null) {
            cliente.setEdad(request.edad());
        }
        if (request.direccion() != null) {
            cliente.setDireccion(request.direccion());
        }
        if (request.telefono() != null) {
            cliente.setTelefono(request.telefono());
        }
        if (request.contrasena() != null) {
            cliente.setContrasena(passwordEncoder.encode(request.contrasena()));
        }
        if (request.estado() != null) {
            cliente.setEstado(request.estado());
        }
        return ClienteMapper.toResponse(cliente);
    }

    @Override
    public void eliminar(String clienteId) {
        clienteRepository.delete(buscar(clienteId));
    }

    private Cliente buscar(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", clienteId));
    }
}
