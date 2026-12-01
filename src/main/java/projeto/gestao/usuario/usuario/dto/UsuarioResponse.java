package projeto.gestao.usuario.usuario.dto;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import projeto.gestao.usuario.usuario.entitys.Usuario;
import projeto.gestao.usuario.usuario.enums.PerfilNome;


public record UsuarioResponse(

    Long idUsuario,
    String nomeUsuario,
    String cpfUsuario,
    String emailUsuario,
    String telefoneUsuario,
    String funcaoUsuario,
    LocalDate dataCadastroUsuario,
    Boolean statusUsuario,
    Long idClinica,
    Long idSetor

) {

    public static UsuarioResponse from(Usuario usuario) {

        return new UsuarioResponse(
            usuario.getIdUsuario(),
            usuario.getNomeUsuario(),
            usuario.getCpfUsuario(),
            usuario.getEmailUsuario(),
            usuario.getTelefoneUsuario(),
            usuario.getFuncaoUsuario(),
            usuario.getDataCadastroUsuario(),
            usuario.getStatusUsuario(),
            usuario.getIdClinica(),
            usuario.getIdSetor()
        );
    }
}