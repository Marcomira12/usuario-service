package projeto.gestao.usuario.usuario.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import projeto.gestao.usuario.usuario.dto.UsuarioRequest;
import projeto.gestao.usuario.usuario.dto.UsuarioResponse;
import projeto.gestao.usuario.usuario.dto.UsuarioFiltro;
import projeto.gestao.usuario.usuario.dto.UsuarioAtualizacaoRequest;
import projeto.gestao.usuario.usuario.dto.RedefinirSenhaRequest;
import projeto.gestao.usuario.usuario.service.UsuarioService;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {

	private final UsuarioService usuarioService;

	// CADASTRAR USUÁRIO
	@PostMapping
	public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody @Valid UsuarioRequest dto) {

		UsuarioResponse usuario = usuarioService.cadastrar(dto);

		return ResponseEntity.created(URI.create("/api/admin/usuarios/" + usuario.idUsuario())).body(usuario);
	}

	// LISTAR USUÁRIOS COM FILTROS
	@GetMapping
	public List<UsuarioResponse> listar(@RequestParam(required = false) Boolean ativo,
			@RequestParam(required = false) Long idClinica, @RequestParam(required = false) Long idSetor,
			@RequestParam(required = false) String busca) {

		return usuarioService.listar(new UsuarioFiltro(ativo, idClinica, idSetor, busca));
	}

	// BUSCAR USUÁRIO POR ID
	@GetMapping("/{id}")
	public UsuarioResponse buscarPorId(@PathVariable Long id) {

		return usuarioService.buscarPorId(id);
	}

	// ATUALIZAR USUÁRIO
	@PutMapping("/{id}")
	public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioAtualizacaoRequest dto) {

		return usuarioService.atualizar(id, dto);
	}

	// EXCLUSÃO LÓGICA
	@DeleteMapping("/{id}")
	public UsuarioResponse inativar(@PathVariable Long id) {

		return usuarioService.inativar(id);
	}

	// REATIVAR USUÁRIO
	@PatchMapping("/{id}/reativar")
	public UsuarioResponse reativar(@PathVariable Long id) {

		return usuarioService.reativar(id);
	}

	// REDEFINIR SENHA DE OUTRO USUÁRIO
	@PatchMapping("/{id}/senha")
	public ResponseEntity<Void> redefinirSenha(@PathVariable Long id, @RequestBody @Valid RedefinirSenhaRequest dto) {

		usuarioService.redefinirSenha(id, dto);

		return ResponseEntity.noContent().build();
	}
}