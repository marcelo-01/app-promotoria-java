package br.com.promotoria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de partida do sistema. Sobe o servidor web na porta 8080,
 * cria as tabelas no PostgreSQL e serve as telas da pasta "static".
 */
@SpringBootApplication
public class PromotoriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PromotoriaApplication.class, args);
    }
}
