package com.example.backend.dto;

import com.example.ejb.Beneficio;
import java.math.BigDecimal;

public record BeneficioResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal valor,
        Boolean ativo
) {
    public static BeneficioResponse fromEntity(Beneficio b) {
        return new BeneficioResponse(
                b.getId(),
                b.getNome(),
                b.getDescricao(),
                b.getValor(),
                b.getAtivo()
        );
    }
}