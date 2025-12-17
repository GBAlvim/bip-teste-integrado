package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;


@Stateless
@Service
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Realiza transferência com Lock Pessimista para garantir integridade.
     */
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser positivo.");
        }
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Origem e destino não podem ser iguais.");
        }

        Beneficio from = em.find(Beneficio.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        Beneficio to   = em.find(Beneficio.class, toId, LockModeType.PESSIMISTIC_WRITE);

        if (from == null) throw new IllegalArgumentException("Conta origem não encontrada: " + fromId);

        if (to == null) throw new IllegalArgumentException("Conta destino não encontrada: " + toId);

        if (from.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente para a operação.");
        }

        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));
        em.merge(from);
        em.merge(to);

    }

    @Transactional
    public Beneficio create(Beneficio beneficio) {
        beneficio.setAtivo(true);
        if (beneficio.getVersion() == null) {
            beneficio.setVersion(0L);
        }
        em.persist(beneficio);
        return beneficio;
    }

    @Transactional
    public Beneficio update(Long id, Beneficio dadosAtualizados) {
        Beneficio existente = em.find(Beneficio.class, id);
        if (existente == null) {
            throw new IllegalArgumentException("Benefício não encontrado para atualização.");
        }
        existente.setNome(dadosAtualizados.getNome());
        existente.setDescricao(dadosAtualizados.getDescricao());
        existente.setValor(dadosAtualizados.getValor());

        return em.merge(existente);
    }

    @Transactional
    public void delete(Long id) {
        Beneficio b = em.find(Beneficio.class, id);
        if (b != null) {
            em.remove(b);
        } else {
            throw new IllegalArgumentException("Benefício não encontrado para exclusão.");
        }
    }
}