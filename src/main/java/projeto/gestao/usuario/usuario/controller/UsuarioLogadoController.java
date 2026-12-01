package projeto.gestao.usuario.usuario.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import projeto.gestao.usuario.usuario.dto.AlterarSenhaRequest;
import projeto.gestao.usuario.usuario.dto.UsuarioResponse;
import projeto.gestao.usuario.usuario.service.UsuarioLogadoService;

@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UsuarioLogadoController {

    private final UsuarioLogadoService usuarioLogadoService;

    @GetMapping
    public UsuarioResponse meusDados() {

        return usuarioLogadoService.meusDados();
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(
            @RequestBody @Valid AlterarSenhaRequest dto) {

        usuarioLogadoService.alterarSenha(dto);

        return ResponseEntity.noContent().build();
    }
}