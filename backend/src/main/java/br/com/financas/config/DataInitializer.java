package br.com.financas.config;

import br.com.financas.domain.entity.Usuario;
import br.com.financas.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Garante que o usuario demo exista (apenas em modo dev).
 * Como o data.sql nao consegue gerar bcrypt dinamicamente, este componente
 * cria o usuario demo programaticamente antes do data.sql ser executado para
 * inserir contas, cartoes etc. com usuario_id = 1.
 *
 * Credenciais: demo@financas.com / 123456
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String EMAIL_DEMO = "demo@financas.com";
    private static final String SENHA_DEMO = "123456";

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByEmail(EMAIL_DEMO).isEmpty()) {
            var usuario = Usuario.builder()
                    .nome("Usuario Demo")
                    .email(EMAIL_DEMO)
                    .senha(passwordEncoder.encode(SENHA_DEMO))
                    .ativo(true)
                    .build();
            usuarioRepository.save(usuario);
            log.info("Usuario demo criado: {} / {}", EMAIL_DEMO, SENHA_DEMO);
        } else {
            log.debug("Usuario demo ja existe");
        }
    }
}
