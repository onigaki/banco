package com.banco.integration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifica que BaseDatos.sql sea coherente con las entidades JPA: ejecuta el script
 * (H2 en modo PostgreSQL) y arranca Hibernate con ddl-auto=validate.
 * Si una columna o tipo no coincide, el contexto no levanta y la prueba falla.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:schema-check;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:BaseDatos.sql",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@ActiveProfiles("test")
class BaseDatosScriptTest {

    @Test
    void elScriptCoincideConLasEntidades() {
        // El contexto levanto: Hibernate valido el esquema creado por BaseDatos.sql
    }
}
