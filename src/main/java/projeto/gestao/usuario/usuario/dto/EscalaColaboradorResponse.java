package projeto.gestao.usuario.usuario.dto;

import java.util.List;

// visão completa da semana de um colaborador: carga contratada x horas já escaladas
public record EscalaColaboradorResponse(

    Long idColaborador,
    String nomeColaborador,
    String tipoConselho,
    String especialidade,
    Integer cargaHorariaSemanal,
    long minutosEscaladosSemana,
    double horasEscaladasSemana,
    List<EscalaTrabalhoResponse> horarios

) {}
