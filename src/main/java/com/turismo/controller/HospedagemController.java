package com.turismo.controller;

import com.turismo.dto.HospedagemDTO;
import com.turismo.service.HospedagemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospedagens")
@CrossOrigin(origins = "*")
public class HospedagemController {

    @Autowired
    private HospedagemService hospedagemService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody HospedagemDTO dto) {
        try {
            HospedagemDTO hospedagem = hospedagemService.create(dto);
            return ResponseEntity.ok(hospedagem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/ponto/{pontoId}")
    public ResponseEntity<List<HospedagemDTO>> findByPontoId(@PathVariable Long pontoId) {
        List<HospedagemDTO> hospedagens = hospedagemService.findByPontoId(pontoId);
        return ResponseEntity.ok(hospedagens);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        try {
            HospedagemDTO hospedagem = hospedagemService.findById(id);
            return ResponseEntity.ok(hospedagem);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody HospedagemDTO dto) {
        try {
            HospedagemDTO hospedagem = hospedagemService.update(id, dto);
            return ResponseEntity.ok(hospedagem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            hospedagemService.delete(id);
            return ResponseEntity.ok().body("Hospedagem excluída com sucesso");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

