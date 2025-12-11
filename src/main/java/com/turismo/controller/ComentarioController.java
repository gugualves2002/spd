package com.turismo.controller;

import com.turismo.dto.ComentarioDTO;
import com.turismo.security.UserPrincipal;
import com.turismo.service.ComentarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comentarios")
@CrossOrigin(origins = "*")
public class ComentarioController {

    @Autowired
    private ComentarioService comentarioService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ComentarioDTO dto,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ComentarioDTO comentario = comentarioService.create(dto, userPrincipal.getId());
            return ResponseEntity.ok(comentario);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/ponto/{pontoId}")
    public ResponseEntity<Page<ComentarioDTO>> findByPontoId(
            @PathVariable Long pontoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ComentarioDTO> comentarios = comentarioService.findByPontoId(pontoId, pageable);
        return ResponseEntity.ok(comentarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable String id) {
        try {
            ComentarioDTO comentario = comentarioService.findById(id);
            return ResponseEntity.ok(comentario);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id,
                                     @Valid @RequestBody ComentarioDTO dto,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ComentarioDTO comentario = comentarioService.update(id, dto, userPrincipal.getId());
            return ResponseEntity.ok(comentario);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            comentarioService.delete(id, userPrincipal.getId());
            return ResponseEntity.ok().body("Comentário excluído com sucesso");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/respostas")
    public ResponseEntity<?> addResposta(@PathVariable String id,
                                         @Valid @RequestBody ComentarioDTO.RespostaDTO respostaDTO,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            ComentarioDTO comentario = comentarioService.addResposta(id, respostaDTO, userPrincipal.getId());
            return ResponseEntity.ok(comentario);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

