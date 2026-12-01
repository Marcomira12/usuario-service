package projeto.gestao.usuario.usuario.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import projeto.gestao.usuario.usuario.entitys.Usuario;
import projeto.gestao.usuario.usuario.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class UsuarioAutenticadoService {

	private final UsuarioRepository repository;

	public String obterCpf() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()
				|| !authentication.getName().matches("\\d{11}")) {

			throw new AccessDeniedException("USUÁRIO NÃO AUTENTICADO");
		}

		return authentication.getName();
	}

	public Usuario obterUsuario() {

		String cpf = obterCpf();

		Usuario usuario = repository.findByCpfUsuario(cpf)
				.orElseThrow(() -> new AccessDeniedException("USUÁRIO NÃO ENCONTRADO"));

		if (!Boolean.TRUE.equals(usuario.getStatusUsuario())) {

			throw new AccessDeniedException("USUÁRIO INATIVO");
		}

		return usuario;
	}

	public Long obterIdUsuario() {

		return obterUsuario().getIdUsuario();
	}
}