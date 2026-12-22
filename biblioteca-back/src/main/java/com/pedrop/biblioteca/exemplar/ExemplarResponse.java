package com.pedrop.biblioteca.exemplar;


public record ExemplarResponse(
    Long id,
    String codigoTombo,
    StatusExemplar status,
    Long livroId
) {
    public static ExemplarResponse de(Exemplar exemplar){
        return new ExemplarResponse(exemplar.getId(), exemplar.getCodigoTombo(), exemplar.getStatus(), exemplar.getLivro().getId());
    }
}
