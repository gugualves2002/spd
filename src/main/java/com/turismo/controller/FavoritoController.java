package com.turismo.controller;

import com.turismo.model.Favorito;
import com.turismo.model.PontoTuristico;
import com.turismo.mongodb.model.Foto;
import com.turismo.mongodb.repository.FotoRepository;
import com.turismo.repository.FavoritoRepository;
import com.turismo.repository.PontoTuristicoRepository;
import com.turismo.repository.UsuarioRepository;
import com.turismo.security.UserPrincipal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favoritos")
@CrossOrigin(origins = "*")
public class FavoritoController {

    @Autowired
    private FavoritoRepository favoritoRepository;

    @Autowired
    private PontoTuristicoRepository pontoTuristicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private FotoRepository fotoRepository;

    @PostMapping("/ponto/{pontoId}")
    public ResponseEntity<?> toggleFavorito(@PathVariable Long pontoId,
                                            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Long usuarioId = userPrincipal.getId();
            Optional<Favorito> favoritoExistente = favoritoRepository.findByPontoIdAndUsuarioId(pontoId, usuarioId);

            if (favoritoExistente.isPresent()) {
                // Se já existe, remove
                favoritoRepository.delete(favoritoExistente.get());
                return ResponseEntity.ok().body(Map.of("status", "removido", "favoritado", false));
            } else {
                // Se não existe, adiciona
                Favorito novoFavorito = new Favorito();
                novoFavorito.setPonto(pontoTuristicoRepository.findById(pontoId)
                        .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado")));
                novoFavorito.setUsuario(usuarioRepository.findById(usuarioId)
                        .orElseThrow(() -> new RuntimeException("Usuário não encontrado")));

                favoritoRepository.save(novoFavorito);
                return ResponseEntity.ok().body(Map.of("status", "adicionado", "favoritado", true));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao processar favorito: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<FavoritoDTO>> listarFavoritos(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<Favorito> favoritos = favoritoRepository.findByUsuarioId(userPrincipal.getId());

        // Convertendo a lista de Entidades para uma lista de DTOs
        List<FavoritoDTO> dtos = favoritos.stream()
                .map(favorito -> {
                    PontoTuristico ponto = favorito.getPonto();
                    if (ponto == null) return null; // Evita erro se o ponto for nulo

                    // Buscar a primeira foto do ponto para usar como fotoUrl
                    String fotoUrl = null;
                    List<Foto> fotos = fotoRepository.findByPontoId(ponto.getId());
                    if (fotos != null && !fotos.isEmpty()) {
                        fotoUrl = "/uploads/" + fotos.get(0).getFilename();
                    }

                    // Obter nota média (pode ser null)
                    double notaMedia = ponto.getNotaMedia() != null ? ponto.getNotaMedia() : 0.0;

                    // Cria o DTO do Ponto Turístico
                    PontoTuristicoResumoDTO pontoDTO = new PontoTuristicoResumoDTO(
                            ponto.getId(),
                            ponto.getNome(),
                            ponto.getCidade(),
                            ponto.getEstado(),
                            fotoUrl,
                            notaMedia
                    );

                    // Cria o DTO do Favorito
                    return new FavoritoDTO(favorito.getId(), pontoDTO);
                })
                .filter(dto -> dto != null) // Remove nulos da lista
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/ponto/{pontoId}")
    public ResponseEntity<Map<String, Boolean>> verificarFavorito(@PathVariable Long pontoId,
                                                                   @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Long usuarioId = userPrincipal.getId();
            boolean isFavorito = favoritoRepository.findByPontoIdAndUsuarioId(pontoId, usuarioId).isPresent();
            return ResponseEntity.ok(Map.of("favorito", isFavorito));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("favorito", false));
        }
    }

    @DeleteMapping("/ponto/{pontoId}")
    public ResponseEntity<?> removerFavorito(@PathVariable Long pontoId,
                                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Long usuarioId = userPrincipal.getId();
            Favorito favorito = favoritoRepository.findByPontoIdAndUsuarioId(pontoId, usuarioId)
                    .orElseThrow(() -> new RuntimeException("Favorito não encontrado para este usuário e ponto."));

            favoritoRepository.delete(favorito);
            return ResponseEntity.ok().body(Map.of("status", "removido"));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
    // --- DTOs (Data Transfer Objects) ---
    // Idealmente, estas classes devem ficar em seus próprios arquivos no pacote com.turismo.dto

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PontoTuristicoResumoDTO {
        private Long id;
        private String nome;
        private String cidade;
        private String estado;
        private String fotoUrl;
        private double notaMedia;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FavoritoDTO {
        private Long id;
        private PontoTuristicoResumoDTO pontoTuristico;
    }
}
