package projeto.gestao.usuario.usuario.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import projeto.gestao.usuario.usuario.dto.AlterarSenhaRequest;
import projeto.gestao.usuario.usuario.dto.UsuarioResponse;
import projeto.gestao.usuario.usuario.entitys.Usuario;
import projeto.gestao.usuario.usuario.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class UsuarioLogadoService {

	private final UsuarioAutenticadoService usuarioAutenticadoService;
	private final UsuarioRepository repository;
	private final PasswordEncoder passwordEncoder;

	// DADOS DO USUÁRIO LOGADO
	@Transactional(readOnly = true)
	public UsuarioResponse meusDados() {

		Usuario usuario = usuarioAutenticadoService.obterUsuario();

		return UsuarioResponse.from(usuario);
	}

	// ALTERAR A PRÓPRIA SENHA
	@Transactional
	public void alterarSenha(AlterarSenhaRequest dto) {

		Usuario usuario = usuarioAutenticadoService.obterUsuario();

		if (!passwordEncoder.matches(dto.senhaAtual(), usuario.getSenhaArmazenada())) {

			throw new IllegalArgumentException("SENHA ATUAL INCORRETA");
		}

		if (passwordEncoder.matches(dto.novaSenha(), usuario.getSenhaArmazenada())) {

			throw new IllegalArgumentException("A NOVA SENHA DEVE SER DIFERENTE DA ATUAL");
		}

		usuario.setSenhaArmazenada(passwordEncoder.encode(dto.novaSenha()));

		repository.save(usuario);
	}
}