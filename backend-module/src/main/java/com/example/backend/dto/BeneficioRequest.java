package com.example.backend.dto;

import com.example.ejb.Beneficio;
import java.math.BigDecimal;

public record BeneficioRequest(
        String nome,
        String descricao,
        BigDecimal valor
) {
    public Beneficio toEntity() {
        Beneficio b = new Beneficio();
        b.setNome(this.nome);
        b.setDescricao(this.descricao);
        b.setValor(this.valor);
        return b;
    }
}