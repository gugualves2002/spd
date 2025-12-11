package com.turismo.service;

import com.turismo.dto.AvaliacaoDTO;
import com.turismo.model.Avaliacao;
import com.turismo.model.PontoTuristico;
import com.turismo.model.Usuario;
import com.turismo.repository.AvaliacaoRepository;
import com.turismo.repository.PontoTuristicoRepository;
import com.turismo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvaliacaoService {

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private PontoTuristicoRepository pontoTuristicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    @CacheEvict(value = "pontos", allEntries = true)
    public AvaliacaoDTO createOrUpdate(AvaliacaoDTO dto, Long usuarioId) {
        PontoTuristico ponto = pontoTuristicoRepository.findById(dto.getPontoId())
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Buscar avaliação existente
        Avaliacao avaliacao = avaliacaoRepository.findByPontoIdAndUsuarioId(dto.getPontoId(), usuarioId)
                .orElse(new Avaliacao());

        avaliacao.setPonto(ponto);
        avaliacao.setUsuario(usuario);
        avaliacao.setNota(dto.getNota());
        avaliacao.setComentario(dto.getComentario());

        avaliacao = avaliacaoRepository.save(avaliacao);

        // Atualizar média do ponto turístico
        atualizarMediaPonto(dto.getPontoId());

        return toDTO(avaliacao);
    }

    public List<AvaliacaoDTO> findByPontoId(Long pontoId) {
        return avaliacaoRepository.findByPontoId(pontoId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AvaliacaoDTO findByPontoIdAndUsuarioId(Long pontoId, Long usuarioId) {
        return avaliacaoRepository.findByPontoIdAndUsuarioId(pontoId, usuarioId)
                .map(this::toDTO)
                .orElse(null);
    }

    @Transactional
    @CacheEvict(value = "pontos", allEntries = true)
    public void delete(Long id, Long usuarioId) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Avaliação não encontrada"));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!avaliacao.getUsuario().getId().equals(usuarioId) && 
            !usuario.getRole().equals(Usuario.Role.ADMIN)) {
            throw new RuntimeException("Você não tem permissão para excluir esta avaliação");
        }

        Long pontoId = avaliacao.getPonto().getId();
        avaliacaoRepository.delete(avaliacao);
        atualizarMediaPonto(pontoId);
    }

    private void atualizarMediaPonto(Long pontoId) {
        Double media = avaliacaoRepository.calcularMediaNota(pontoId);
        PontoTuristico ponto = pontoTuristicoRepository.findById(pontoId)
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));
        ponto.setNotaMedia(media);
        pontoTuristicoRepository.save(ponto);
    }

    private AvaliacaoDTO toDTO(Avaliacao avaliacao) {
        AvaliacaoDTO dto = new AvaliacaoDTO();
        dto.setId(avaliacao.getId());
        dto.setPontoId(avaliacao.getPonto().getId());
        dto.setUsuarioId(avaliacao.getUsuario().getId());
        dto.setUsuarioLogin(avaliacao.getUsuario().getLogin());
        dto.setNota(avaliacao.getNota());
        dto.setComentario(avaliacao.getComentario());
        dto.setCreatedAt(avaliacao.getCreatedAt());
        return dto;
    }
}

