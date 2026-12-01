package projeto.gestao.usuario.usuario.dto;

// todos os campos são opcionais
public record UsuarioFiltro(

		Boolean ativo,
	    Long idClinica,
	    Long idSetor,
	    String busca

) {}
