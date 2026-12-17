package com.banco.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente hereda de Persona (estrategia JOINED): la tabla cliente comparte la PK de persona
 * y agrega su propia clave de negocio unica (clienteId).
 */
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "persona_id")
@Getter
@Setter
@NoArgsConstructor
public class Cliente extends Persona {

    @Column(name = "cliente_id", nullable = false, unique = true, length = 50)
    private String clienteId;

    @Column(nullable = false, length = 100)
    private String contrasena;

    @Column(nullable = false)
    private Boolean estado = Boolean.TRUE;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.REMOVE)
    private List<Cuenta> cuentas = new ArrayList<>();

    public boolean estaActivo() {
        return Boolean.TRUE.equals(estado);
    }

    public void activar() {
        this.estado = Boolean.TRUE;
    }

    public void desactivar() {
        this.estado = Boolean.FALSE;
    }
}
