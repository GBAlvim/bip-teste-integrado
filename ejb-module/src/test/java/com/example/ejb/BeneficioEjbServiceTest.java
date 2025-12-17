package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager em;

    @InjectMocks
    private BeneficioEjbService service;

    @Test
    void deveTransferirComSucesso() {
        Beneficio origem = new Beneficio();
        origem.setId(1L);
        origem.setValor(new BigDecimal("1000.00"));

        Beneficio destino = new Beneficio();
        destino.setId(2L);
        destino.setValor(new BigDecimal("500.00"));

        when(em.find(eq(Beneficio.class), eq(1L), any(LockModeType.class))).thenReturn(origem);
        when(em.find(eq(Beneficio.class), eq(2L), any(LockModeType.class))).thenReturn(destino);

        service.transfer(1L, 2L, new BigDecimal("100.00"));

        assertEquals(new BigDecimal("900.00"), origem.getValor());
        assertEquals(new BigDecimal("600.00"), destino.getValor());

        verify(em).merge(origem);
        verify(em).merge(destino);
    }

    @Test
    void deveLancarErroSeSaldoInsuficiente() {
        Beneficio origem = new Beneficio();
        origem.setId(1L);
        origem.setValor(new BigDecimal("50.00"));

        Beneficio destino = new Beneficio();
        destino.setId(2L);

        when(em.find(eq(Beneficio.class), eq(1L), any(LockModeType.class))).thenReturn(origem);
        when(em.find(eq(Beneficio.class), eq(2L), any(LockModeType.class))).thenReturn(destino);

        assertThrows(IllegalStateException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("100.00"));
        });

        verify(em, never()).merge(any());
    }

    @Test
    void deveCriarBeneficioComSucesso() {
        Beneficio novo = new Beneficio();
        novo.setNome("Teste");
        novo.setValor(BigDecimal.TEN);

        service.create(novo);

        ArgumentCaptor<Beneficio> captor = ArgumentCaptor.forClass(Beneficio.class);
        verify(em).persist(captor.capture());

        Beneficio capturado = captor.getValue();
        assertTrue(capturado.getAtivo(), "Benefício deve nascer ativo");
        assertEquals(0L, capturado.getVersion(), "Versão deve iniciar em 0");
    }

    @Test
    void deveAtualizarBeneficioComSucesso() {
        Long id = 1L;
        Beneficio existente = new Beneficio();
        existente.setId(id);
        existente.setNome("Antigo");
        existente.setValor(new BigDecimal("100.00"));
        Beneficio dadosNovos = new Beneficio();
        dadosNovos.setNome("Novo Nome");
        dadosNovos.setDescricao("Nova Desc");
        dadosNovos.setValor(new BigDecimal("200.00"));

        when(em.find(Beneficio.class, id)).thenReturn(existente);
        when(em.merge(any(Beneficio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Beneficio resultado = service.update(id, dadosNovos);

        assertEquals("Novo Nome", resultado.getNome());
        assertEquals("Nova Desc", resultado.getDescricao());
        assertEquals(new BigDecimal("200.00"), resultado.getValor());
        verify(em).merge(existente);
    }

    @Test
    void deveLancarErroAoAtualizarInexistente() {
        when(em.find(Beneficio.class, 99L)).thenReturn(null);
        Beneficio dados = new Beneficio();
        assertThrows(IllegalArgumentException.class, () -> {
            service.update(99L, dados);
        });

        verify(em, never()).merge(any());
    }

    @Test
    void deveDeletarComSucesso() {
        Long id = 1L;
        Beneficio existente = new Beneficio();
        existente.setId(id);

        when(em.find(Beneficio.class, id)).thenReturn(existente);

        service.delete(id);

        verify(em).remove(existente);
    }

    @Test
    void deveLancarErroAoDeletarInexistente() {
        when(em.find(Beneficio.class, 99L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            service.delete(99L);
        });

        verify(em, never()).remove(any());
    }
}