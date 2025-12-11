package com.turismo.controller;

import com.turismo.dto.AvaliacaoDTO;
import com.turismo.security.UserPrincipal;
import com.turismo.service.AvaliacaoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/avaliacoes")
@CrossOrigin(origins = "*")
public class AvaliacaoController {

    @Autowired
    private AvaliacaoService avaliacaoService;

    @PostMapping
    public ResponseEntity<?> createOrUpdate(@Valid @RequestBody AvaliacaoDTO dto,
                                             @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            dto.setUsuarioId(userPrincipal.getId());
            AvaliacaoDTO avaliacao = avaliacaoService.createOrUpdate(dto, userPrincipal.getId());
            return ResponseEntity.ok(avaliacao);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/ponto/{pontoId}")
    public ResponseEntity<List<AvaliacaoDTO>> findByPontoId(@PathVariable Long pontoId) {
        List<AvaliacaoDTO> avaliacoes = avaliacaoService.findByPontoId(pontoId);
        return ResponseEntity.ok(avaliacoes);
    }

    @GetMapping("/ponto/{pontoId}/usuario")
    public ResponseEntity<?> findByPontoIdAndUsuarioId(@PathVariable Long pontoId,
                                                        @AuthenticationPrincipal UserPrincipal userPrincipal) {
        AvaliacaoDTO avaliacao = avaliacaoService.findByPontoIdAndUsuarioId(pontoId, userPrincipal.getId());
        if (avaliacao != null) {
            return ResponseEntity.ok(avaliacao);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id,
                                    @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            avaliacaoService.delete(id, userPrincipal.getId());
            return ResponseEntity.ok().body("Avaliação excluída com sucesso");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

