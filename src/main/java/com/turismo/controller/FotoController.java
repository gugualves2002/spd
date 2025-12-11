package com.turismo.controller;

import com.turismo.dto.FotoDTO;
import com.turismo.dto.FotoResponseDTO;
import com.turismo.security.UserPrincipal;
import com.turismo.service.FotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fotos")
@CrossOrigin(origins = "*")
public class FotoController {

    @Autowired
    private FotoService fotoService;

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> upload(@RequestParam("pontoId") Long pontoId,
                                    @RequestParam(value = "titulo", required = false) String titulo,
                                    @RequestParam("arquivo") MultipartFile arquivo,
                                    @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            // Validações básicas
            if (arquivo == null || arquivo.isEmpty()) {
                return ResponseEntity.badRequest().body("Arquivo não pode estar vazio");
            }
            
            if (arquivo.getSize() > 10 * 1024 * 1024) { // 10MB
                return ResponseEntity.badRequest().body("Arquivo muito grande. Tamanho máximo: 10MB");
            }
            
            // Verificar se é uma imagem
            String contentType = arquivo.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body("Arquivo deve ser uma imagem");
            }
            
            FotoDTO dto = new FotoDTO();
            dto.setPontoId(pontoId);
            dto.setTitulo(titulo);
            dto.setArquivo(arquivo);
            
            FotoResponseDTO foto = fotoService.upload(dto, userPrincipal.getId());
            return ResponseEntity.ok(foto);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erro ao fazer upload da foto: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erro inesperado ao fazer upload: " + e.getMessage()));
        }
    }

    @GetMapping("/ponto/{pontoId}")
    public ResponseEntity<List<FotoResponseDTO>> findByPontoId(@PathVariable Long pontoId) {
        List<FotoResponseDTO> fotos = fotoService.findByPontoId(pontoId);
        return ResponseEntity.ok(fotos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            fotoService.delete(id, userPrincipal.getId());
            return ResponseEntity.ok().body("Foto excluída com sucesso");
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Erro ao excluir foto: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

