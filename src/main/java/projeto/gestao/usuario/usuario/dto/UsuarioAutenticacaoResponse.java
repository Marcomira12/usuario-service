package projeto.gestao.usuario.usuario.dto;

public record UsuarioAutenticacaoResponse(

	    Long idUsuario,
	    String cpf,
	    String senhaHash,
	    boolean ativo

	) {}