package projeto.gestao.usuario.usuario.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

import projeto.gestao.usuario.usuario.dto.UsuarioAutenticacaoResponse;
import projeto.gestao.usuario.usuario.service.UsuarioService;

@RestController
@RequestMapping("/api/internal/usuarios")
@RequiredArgsConstructor
public class UsuarioInternoController {

    private final UsuarioService usuarioService;

    @Value("${internal.service.token}")
    private String internalToken;

    @GetMapping("/autenticacao/{cpf}")
    public UsuarioAutenticacaoResponse buscarParaAutenticacao(
            @PathVariable String cpf,
            @RequestHeader(
                value = "X-Internal-Token",
                required = false
            ) String token) {

        System.out.println("CHEGOU NO CONTROLLER");

        if (token == null || internalToken.isBlank()
                || !MessageDigest.isEqual(
                    internalToken.getBytes(StandardCharsets.UTF_8),
                    token.getBytes(StandardCharsets.UTF_8))) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "TOKEN INTERNO INVÁLIDO"
            );
        }

        System.out.println("TOKEN INTERNO VALIDADO");

        return usuarioService.buscarParaAutenticacao(cpf);
    }
}