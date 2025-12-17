package com.example.backend;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.TransferenciaRequest;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.Beneficio;
import com.example.ejb.BeneficioEjbService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/beneficios")
@Tag(name = "Benefícios", description = "Gerenciamento e transações de benefícios")
@CrossOrigin(origins = "*")
public class BeneficioController {

    private final BeneficioRepository beneficioRepository;
    private final BeneficioEjbService beneficioEjbService;


    public BeneficioController(BeneficioRepository beneficioRepository,
                               BeneficioEjbService beneficioEjbService) {
        this.beneficioRepository = beneficioRepository;
        this.beneficioEjbService = beneficioEjbService;
    }

    @GetMapping
    @Operation(summary = "Listar todos os benefícios")
    public ResponseEntity<List<BeneficioResponse>> listar() {
        var lista = beneficioRepository.findAll().stream()
                .map(BeneficioResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/transferencia")
    @Operation(summary = "Realizar transferência entre benefícios")
    public ResponseEntity<Void> transferir(@RequestBody TransferenciaRequest request) {
        beneficioEjbService.transfer(
                request.origemId(),
                request.destinoId(),
                request.valor()
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping
    @Operation(summary = "Criar novo benefício")
    public ResponseEntity<BeneficioResponse> criar(@RequestBody BeneficioRequest request) {
        Beneficio criado = beneficioEjbService.create(request.toEntity());
        return ResponseEntity.ok(BeneficioResponse.fromEntity(criado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar benefício existente")
    public ResponseEntity<BeneficioResponse> atualizar(@PathVariable("id") Long id, @RequestBody BeneficioRequest request) {
        Beneficio atualizado = beneficioEjbService.update(id, request.toEntity());
        return ResponseEntity.ok(BeneficioResponse.fromEntity(atualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir benefício")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        beneficioEjbService.delete(id);
        return ResponseEntity.noContent().build();
    }
}