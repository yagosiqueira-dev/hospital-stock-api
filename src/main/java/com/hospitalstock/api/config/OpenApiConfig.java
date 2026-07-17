package com.hospitalstock.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração customizada do Swagger/OpenAPI.
 * <p>
 * A anotação {@code @Configuration} indica que esta classe declara "beans"
 * (objetos gerenciados pelo Spring) através de métodos anotados com {@code @Bean}.
 * <p>
 * Sem esta classe, o Swagger já funcionaria (o springdoc gera tudo
 * automaticamente a partir das anotações @Tag/@Operation dos Controllers),
 * mas com informações genéricas. Aqui customizamos o título, descrição,
 * versão e contato exibidos no topo da página do Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hospitalStockOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hospital Stock API")
                        .description(
                                "API REST para gerenciamento de estoque de medicamentos e materiais " +
                                "cirúrgicos de um hospital. Permite controle de entrada/saída de produtos, " +
                                "alertas de estoque mínimo, monitoramento de validade e relatórios gerenciais."
                        )
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Yago")
                                .email("seu-email@exemplo.com") // TODO: trocar pelo seu e-mail/LinkedIn/GitHub
                        )
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")
                        )
                );
    }

}
