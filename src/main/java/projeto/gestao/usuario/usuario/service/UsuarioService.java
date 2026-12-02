package projeto.gestao.usuario.usuario.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.HttpClientErrorException;

import projeto.gestao.usuario.client.ClinicaClient;
import projeto.gestao.usuario.usuario.dto.*;
import projeto.gestao.usuario.usuario.entitys.Usuario;
import lombok.RequiredArgsConstructor;
import projeto.gestao.usuario.usuario.repository.UsuarioRepository;

// Requer @EnableMethodSecurity e conversão das claims para ROLE_ADMINISTRADOR.
// Auditoria será integrada ao microsserviço de log posteriormente.
@Service
@RequiredArgsConstructor
public class UsuarioService {

	private final UsuarioRepository repository;
	private final ClinicaClient clinicaClient;

	private final PasswordEncoder passwordEncoder;

	// BUSCAR PELO CPF
	public Usuario buscarViaCPF(String cpf) {

		return repository.findByCpfUsuario(cpf)
				.orElseThrow(() -> new UsernameNotFoundException("USUÁRIO NÃO ENCONTRADO"));
	}

	// CADASTRAR USUÁRIO
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional
	public UsuarioResponse cadastrar(UsuarioRequest dto) {

		String cpf = dto.cpfUsuario().trim();

		if (repository.findByCpfUsuario(cpf).isPresent()) {
			throw new IllegalArgumentException("CPF JÁ CADASTRADO");
		}

		if (repository.existsByEmailUsuarioIgnoreCase(dto.emailUsuario().trim())) {
			throw new IllegalArgumentException("EMAIL JÁ CADASTRADO");
		}

		buscarClinicaAtiva(dto.idClinica());
		buscarSetorDaClinica(dto.idSetor(), dto.idClinica());

		Usuario usuario = new Usuario();
		usuario.setNomeUsuario(dto.nomeUsuario().trim());
		usuario.setCpfUsuario(cpf);
		usuario.setEmailUsuario(dto.emailUsuario().trim());
		usuario.setTelefoneUsuario(dto.telefoneUsuario());
		usuario.setFuncaoUsuario(dto.funcaoUsuario());
		usuario.setIdClinica(dto.idClinica());
		usuario.setIdSetor(dto.idSetor());
		usuario.setDataCadastroUsuario(java.time.LocalDate.now());
		usuario.setStatusUsuario(true);
		usuario.setSenhaArmazenada(passwordEncoder.encode(dto.senha()));

		usuario = repository.save(usuario);

		return UsuarioResponse.from(usuario);
	}

	// LISTAR USUÁRIOS (COM FILTROS OPCIONAIS)
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional(readOnly = true)
	public List<UsuarioResponse> listar(UsuarioFiltro filtro) {

		return repository.findAll(especificacao(filtro), Sort.by("nomeUsuario")).stream().map(UsuarioResponse::from)
				.toList();
	}

	// BUSCAR USUÁRIO POR ID
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional(readOnly = true)
	public UsuarioResponse buscarPorId(Long id) {

		return UsuarioResponse.from(buscarId(id));
	}
	// CONSULTA INTERNA PARA AUTENTICAÇÃO
	@Transactional(readOnly = true)
	public UsuarioAutenticacaoResponse buscarParaAutenticacao(String cpf) {

	    Usuario usuario = repository.findByCpfUsuario(cpf.trim())
	            .orElseThrow(() -> new ResponseStatusException(
	                HttpStatus.NOT_FOUND,
	                "USUÁRIO NÃO ENCONTRADO"
	            ));

	    return new UsuarioAutenticacaoResponse(
	        usuario.getIdUsuario(),
	        usuario.getCpfUsuario(),
	        usuario.getSenhaArmazenada(),
	        Boolean.TRUE.equals(usuario.getStatusUsuario())
	    );
	}
	// ATUALIZAR USUÁRIO
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional
	public UsuarioResponse atualizar(Long id, UsuarioAtualizacaoRequest dto) {

		Usuario usuario = buscarId(id);
		String email = dto.emailUsuario().trim();

		if (repository.existsByEmailUsuarioIgnoreCaseAndIdUsuarioNot(email, id)) {
			throw new IllegalArgumentException("EMAIL JÁ CADASTRADO");
		}

		buscarClinicaAtiva(dto.idClinica());
		buscarSetorDaClinica(dto.idSetor(), dto.idClinica());

		usuario.setNomeUsuario(dto.nomeUsuario().trim());
		usuario.setEmailUsuario(email);
		usuario.setTelefoneUsuario(dto.telefoneUsuario());
		usuario.setFuncaoUsuario(dto.funcaoUsuario());
		usuario.setIdClinica(dto.idClinica());
		usuario.setIdSetor(dto.idSetor());

		usuario = repository.save(usuario);

		return UsuarioResponse.from(usuario);
	}

	// INATIVAR USUÁRIO (EXCLUSÃO LÓGICA) - usuário inativo não consegue fazer login
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional
	public UsuarioResponse inativar(Long id) {

		return alterarStatus(id, false);
	}

	// REATIVAR USUÁRIO
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional
	public UsuarioResponse reativar(Long id) {

		return alterarStatus(id, true);
	}

	// REDEFINIR SENHA DE OUTRO USUÁRIO
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Transactional
	public void redefinirSenha(Long id, RedefinirSenhaRequest dto) {

		Usuario usuario = buscarId(id);

		usuario.setSenhaArmazenada(passwordEncoder.encode(dto.novaSenha()));
		repository.save(usuario);

	}

	public Usuario buscarId(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USUÁRIO NÃO ENCONTRADO"));

	}

	// ALTERAR STATUS
	private UsuarioResponse alterarStatus(Long id, boolean ativo) {

		Usuario usuario = buscarId(id);

		if (Boolean.valueOf(ativo).equals(usuario.getStatusUsuario())) {
			throw new IllegalArgumentException(ativo ? "USUÁRIO JÁ ESTÁ ATIVO" : "USUÁRIO JÁ ESTÁ INATIVO");
		}

		if (!ativo && ehUsuarioLogado(usuario)) {
			throw new IllegalArgumentException("VOCÊ NÃO PODE INATIVAR O PRÓPRIO USUÁRIO");
		}

		usuario.setStatusUsuario(ativo);
		usuario = repository.save(usuario);

		return UsuarioResponse.from(usuario);
	}

	// O JWT deve utilizar o CPF como subject (principal).
	private boolean ehUsuarioLogado(Usuario usuario) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| !authentication.getName().matches("\\d{11}")) {
			throw new AccessDeniedException("IDENTIDADE DO USUÁRIO NÃO DISPONÍVEL");
		}
		return usuario.getCpfUsuario().equals(authentication.getName());
	}

	private void buscarClinicaAtiva(Long idClinica) {
		ClinicaResponse clinica;
		try {
			clinica = clinicaClient.buscarClinica(idClinica);
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CLÍNICA NÃO ENCONTRADA", e);
		}
		if (clinica == null || !Boolean.TRUE.equals(clinica.statusClinica())) {
			throw new IllegalArgumentException("CLÍNICA INEXISTENTE OU INATIVA");
		}
	}

	private void buscarSetorDaClinica(Long idSetor, Long idClinica) {
		if (idSetor == null)
			return;
		SetorResponse setor;
		try {
			setor = clinicaClient.buscarSetor(idSetor);
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SETOR NÃO ENCONTRADO", e);
		}
		if (setor == null || !Boolean.TRUE.equals(setor.statusSetor())) {
			throw new IllegalArgumentException("SETOR INEXISTENTE OU INATIVO");
		}
		if (!idClinica.equals(setor.idClinica())) {
			throw new IllegalArgumentException("SETOR NÃO PERTENCE À CLÍNICA");
		}
	}

	private Specification<Usuario> especificacao(UsuarioFiltro filtro) {

		return (root, query, cb) -> {
			List<Predicate> condicoes = new ArrayList<>();

			if (filtro.ativo() != null) {
				condicoes.add(cb.equal(root.get("statusUsuario"), filtro.ativo()));
			}
			if (filtro.idClinica() != null) {
				condicoes.add(cb.equal(root.get("idClinica"), filtro.idClinica()));
			}
			if (filtro.idSetor() != null) {
				condicoes.add(cb.equal(root.get("idSetor"), filtro.idSetor()));
			}
			if (filtro.busca() != null && !filtro.busca().isBlank()) {
				String termo = "%" + filtro.busca().trim().toLowerCase() + "%";
				condicoes.add(cb.or(cb.like(cb.lower(root.get("nomeUsuario")), termo),
						cb.like(root.get("cpfUsuario"), termo)));
			}

			return cb.and(condicoes.toArray(new Predicate[0]));
		};
	}
}
