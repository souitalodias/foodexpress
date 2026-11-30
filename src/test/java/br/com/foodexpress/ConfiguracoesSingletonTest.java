package br.com.foodexpress;

import br.com.foodexpress.config.ConfiguracoesFoodExpress;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/** Teste do padrão SINGLETON: o container entrega SEMPRE a mesma instância. */
@SpringBootTest
class ConfiguracoesSingletonTest {

    @Autowired
    ApplicationContext contexto;

    @Test
    void containerEntregaSempreAMesmaInstancia() {
        var a = contexto.getBean(ConfiguracoesFoodExpress.class);
        var b = contexto.getBean(ConfiguracoesFoodExpress.class);
        assertThat(a).isSameAs(b);
    }
}
