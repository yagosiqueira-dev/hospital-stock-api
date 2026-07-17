package com.hospitalstock.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação.
 * <p>
 * A anotação {@code @SpringBootApplication} é uma "anotação composta" que reúne:
 * <ul>
 *     <li>{@code @Configuration}       - permite definir beans nesta classe, se necessário</li>
 *     <li>{@code @EnableAutoConfiguration} - deixa o Spring Boot configurar automaticamente
 *         tudo que estiver no classpath (ex: DataSource do MySQL, Jackson para JSON, etc.)</li>
 *     <li>{@code @ComponentScan}       - varre o pacote atual (com.hospitalstock.api) e subpacotes
 *         em busca de {@code @Component}, {@code @Service}, {@code @Repository}, {@code @Controller}</li>
 * </ul>
 * <p>
 * É por causa do {@code @ComponentScan} que TODAS as classes do projeto devem estar
 * dentro de (ou abaixo de) com.hospitalstock.api — caso contrário o Spring não as encontra.
 */
@SpringBootApplication
public class HospitalStockApiApplication {

    public static void main(String[] args) {
        // Sobe o contexto do Spring (injeção de dependência), o servidor Tomcat embutido
        // e todas as auto-configurations (JPA, MVC, Validation, etc.)
        SpringApplication.run(HospitalStockApiApplication.class, args);
    }

}
