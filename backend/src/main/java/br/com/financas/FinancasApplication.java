package br.com.financas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.Contact;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "API de Gestao Financeira Pessoal",
                version = "1.0.0",
                description = "Backend para gerenciar contas recorrentes, cartoes de credito, faturas, alertas e gastos excepcionais",
                contact = @Contact(name = "Financas API")
        )
)
public class FinancasApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinancasApplication.class, args);
    }
}
