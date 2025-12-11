package com.turismo.controller;

import com.turismo.dto.PontoTuristicoCreateDTO;
import com.turismo.dto.PontoTuristicoDTO;
import com.turismo.security.UserPrincipal;
import com.turismo.service.PontoTuristicoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/pontos", "/api/pontos-turisticos"})
@CrossOrigin(origins = "*")
public class PontoTuristicoController {

    @Autowired
    private PontoTuristicoService pontoTuristicoService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody PontoTuristicoCreateDTO dto,
                                    @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            PontoTuristicoDTO ponto = pontoTuristicoService.create(dto, userPrincipal.getId());
            return ResponseEntity.ok(ponto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/public")
    public ResponseEntity<Page<PontoTuristicoDTO>> findAllPublic(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Double notaMinima) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PontoTuristicoDTO> pontos = pontoTuristicoService.findByFilters(cidade, estado, notaMinima, pageable);
        return ResponseEntity.ok(pontos);
    }

    @GetMapping
    public ResponseEntity<Page<PontoTuristicoDTO>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Double notaMinima) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PontoTuristicoDTO> pontos = pontoTuristicoService.findByFilters(cidade, estado, notaMinima, pageable);
        return ResponseEntity.ok(pontos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        try {
            PontoTuristicoDTO ponto = pontoTuristicoService.findById(id);
            if (ponto == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Ponto turístico não encontrado"));
            }
            return ResponseEntity.ok(ponto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Ponto turístico não encontrado"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erro ao buscar ponto turístico"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                     @Valid @RequestBody PontoTuristicoCreateDTO dto,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            PontoTuristicoDTO ponto = pontoTuristicoService.update(id, dto, userPrincipal.getId());
            return ResponseEntity.ok(ponto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id,
                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            pontoTuristicoService.delete(id, userPrincipal.getId());
            return ResponseEntity.ok().body("Ponto turístico excluído com sucesso");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/filtros/cidades")
    public ResponseEntity<List<String>> getCidades() {
        List<String> cidades = pontoTuristicoService.getCidades();
        return ResponseEntity.ok(cidades);
    }

    @GetMapping("/filtros/estados")
    public ResponseEntity<List<String>> getEstados() {
        List<String> estados = pontoTuristicoService.getEstados();
        return ResponseEntity.ok(estados);
    }

    @GetMapping("/{id}/como-chegar")
    public ResponseEntity<?> comoChegar(@PathVariable Long id) {
        try {
            PontoTuristicoDTO ponto = pontoTuristicoService.findById(id);
            ComoChegarResponse response = new ComoChegarResponse(
                ponto.getLatitude(),
                ponto.getLongitude(),
                ponto.getEndereco(),
                ponto.getCidade(),
                ponto.getEstado(),
                ponto.getPais()
            );
            return ResponseEntity.ok().body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @SuppressWarnings("unused")
    private static class ComoChegarResponse {
        private final Object latitude;
        private final Object longitude;
        private final String endereco;
        private final String cidade;
        private final String estado;
        private final String pais;
        private final String googleMapsUrl;

        public ComoChegarResponse(Object latitude, Object longitude, String endereco, 
                                 String cidade, String estado, String pais) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.endereco = endereco;
            this.cidade = cidade;
            this.estado = estado;
            this.pais = pais;
            if (latitude != null && longitude != null) {
                this.googleMapsUrl = "https://www.google.com/maps?q=" + latitude + "," + longitude;
            } else {
                this.googleMapsUrl = null;
            }
        }

        // Getters para serialização JSON
        public Object getLatitude() { return latitude; }
        public Object getLongitude() { return longitude; }
        public String getEndereco() { return endereco; }
        public String getCidade() { return cidade; }
        public String getEstado() { return estado; }
        public String getPais() { return pais; }
        public String getGoogleMapsUrl() { return googleMapsUrl; }
    }
}

