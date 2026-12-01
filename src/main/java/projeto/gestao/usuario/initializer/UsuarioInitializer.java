package projeto.gestao.usuario.initializer;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import projeto.gestao.usuario.usuario.entitys.Usuario;
import projeto.gestao.usuario.usuario.repository.UsuarioRepository;

@Component
@RequiredArgsConstructor
public class UsuarioInitializer implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.inicial.cpf}")
    private String cpf;

    @Value("${admin.inicial.email}")
    private String email;

    @Value("${admin.inicial.senha}")
    private String senha;

    @Override
    public void run(String... args) {

        if (repository.findByCpfUsuario(cpf).isPresent()) {
            return;
        }

        Usuario usuario = Usuario.builder()
                .nomeUsuario("Administrador")
                .cpfUsuario(cpf)
                .emailUsuario(email)
                .telefoneUsuario("71999999999")
                .funcaoUsuario("Administrador")
                .dataCadastroUsuario(LocalDate.now())
                .statusUsuario(true)
                .senhaArmazenada(passwordEncoder.encode(senha))
                .idClinica(1L)
                .idSetor(null)
                .build();

        repository.save(usuario);

        System.out.println("USUÁRIO INICIAL CADASTRADO!");
    }
}
