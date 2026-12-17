package com.banco.domain;

import com.banco.domain.entity.Cliente;
import com.banco.domain.entity.Persona;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** F5: prueba unitaria de la entidad de dominio Cliente. */
class ClienteTest {

    @Test
    @DisplayName("Cliente hereda los datos de Persona y agrega los suyos")
    void clienteHeredaDePersona() {
        Cliente cliente = new Cliente();
        cliente.setNombre("Jose Lema");
        cliente.setIdentificacion("1712345678");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("098254785");
        cliente.setClienteId("jlema");
        cliente.setContrasena("1234");

        assertThat(cliente).isInstanceOf(Persona.class);
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getClienteId()).isEqualTo("jlema");
    }

    @Test
    @DisplayName("Un cliente nuevo esta activo y puede desactivarse y reactivarse")
    void activarYDesactivarCliente() {
        Cliente cliente = new Cliente();
        assertThat(cliente.estaActivo()).isTrue();

        cliente.desactivar();
        assertThat(cliente.estaActivo()).isFalse();
        assertThat(cliente.getEstado()).isFalse();

        cliente.activar();
        assertThat(cliente.estaActivo()).isTrue();
    }
}
