package projeto.gestao.usuario.usuario.dto;

public record SetorResponse(
    Long idSetor,
    String nomeSetor,
    Long idClinica,
    Boolean statusSetor
) {}