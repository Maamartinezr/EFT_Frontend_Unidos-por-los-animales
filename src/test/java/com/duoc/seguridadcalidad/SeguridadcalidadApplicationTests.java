package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SeguridadcalidadApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        // Verifica que el contexto de Spring se cargue correctamente
        assertNotNull(context);
    }

    @Test
    void main() {
        // Ejecuta el método main para aumentar el coverage
        SeguridadcalidadApplication.main(new String[] {});
    }

    @Test
    void contextContainsBeans() {
        // Verifica que existan beans registrados en el contexto
        assertTrue(context.getBeanDefinitionCount() > 0);
    }
}
