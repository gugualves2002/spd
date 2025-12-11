package com.turismo.service;

import com.turismo.dto.PontoTuristicoCreateDTO;
import com.turismo.dto.PontoTuristicoDTO;
import com.turismo.model.PontoTuristico;
import com.turismo.model.Usuario;
import com.turismo.mongodb.model.Foto;
import com.turismo.mongodb.repository.FotoRepository;
import com.turismo.repository.PontoTuristicoRepository;
import com.turismo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PontoTuristicoService {

    @Autowired
    private PontoTuristicoRepository pontoTuristicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private FotoRepository fotoRepository;

    @Transactional
    @CacheEvict(value = "pontos", allEntries = true)
    public PontoTuristicoDTO create(PontoTuristicoCreateDTO dto, Long usuarioId) {
        // Validação: não pode ter dois pontos com mesmo nome na mesma cidade
        Optional<PontoTuristico> existente = pontoTuristicoRepository.findByNomeAndCidade(dto.getNome(), dto.getCidade());
        if (existente.isPresent()) {
            throw new RuntimeException("Já existe um ponto turístico com este nome nesta cidade");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        PontoTuristico ponto = new PontoTuristico();
        ponto.setNome(dto.getNome());
        ponto.setDescricao(dto.getDescricao());
        ponto.setCidade(dto.getCidade());
        ponto.setEstado(dto.getEstado());
        ponto.setPais(dto.getPais());
        ponto.setLatitude(dto.getLatitude());
        ponto.setLongitude(dto.getLongitude());
        ponto.setEndereco(dto.getEndereco());
        ponto.setCriadoPor(usuario);

        ponto = pontoTuristicoRepository.save(ponto);
        return toDTO(ponto);
    }

    // Cache temporariamente desabilitado devido a problemas de deserialização com dados antigos
    // Para reativar, limpe o cache Redis primeiro: redis-cli FLUSHALL
    // @Cacheable(value = "pontos", key = "#id")
    public PontoTuristicoDTO findById(Long id) {
        PontoTuristico ponto = pontoTuristicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));
        return toDTO(ponto);
    }

    // Cache temporariamente desabilitado devido a problemas de deserialização com dados antigos
    // @Cacheable(value = "pontos")
    public Page<PontoTuristicoDTO> findAll(Pageable pageable) {
        return pontoTuristicoRepository.findAll(pageable).map(this::toDTO);
    }

    public Page<PontoTuristicoDTO> findByFilters(String cidade, String estado, Double notaMinima, Pageable pageable) {
        // Implementação melhorada que usa query customizada para suportar múltiplos filtros
        Page<PontoTuristico> pontos = pontoTuristicoRepository.findByFiltersCustom(cidade, estado, notaMinima, pageable);
        return pontos.map(this::toDTO);
    }

    @Transactional
    @CacheEvict(value = "pontos", allEntries = true)
    public PontoTuristicoDTO update(Long id, PontoTuristicoCreateDTO dto, Long usuarioId) {
        PontoTuristico ponto = pontoTuristicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));

        // Verificar se o usuário é o criador ou admin
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        if (!ponto.getCriadoPor().getId().equals(usuarioId) && 
            !usuario.getRole().equals(Usuario.Role.ADMIN)) {
            throw new RuntimeException("Você não tem permissão para editar este ponto turístico");
        }

        // Verificar duplicação de nome na cidade
        Optional<PontoTuristico> existente = pontoTuristicoRepository.findByNomeAndCidade(dto.getNome(), dto.getCidade());
        if (existente.isPresent() && !existente.get().getId().equals(id)) {
            throw new RuntimeException("Já existe um ponto turístico com este nome nesta cidade");
        }

        ponto.setNome(dto.getNome());
        ponto.setDescricao(dto.getDescricao());
        ponto.setCidade(dto.getCidade());
        ponto.setEstado(dto.getEstado());
        ponto.setPais(dto.getPais());
        ponto.setLatitude(dto.getLatitude());
        ponto.setLongitude(dto.getLongitude());
        ponto.setEndereco(dto.getEndereco());

        ponto = pontoTuristicoRepository.save(ponto);
        return toDTO(ponto);
    }

    @Transactional
    @CacheEvict(value = "pontos", allEntries = true)
    public void delete(Long id, Long usuarioId) {
        PontoTuristico ponto = pontoTuristicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!ponto.getCriadoPor().getId().equals(usuarioId) && 
            !usuario.getRole().equals(Usuario.Role.ADMIN)) {
            throw new RuntimeException("Você não tem permissão para excluir este ponto turístico");
        }

        pontoTuristicoRepository.delete(ponto);
    }

    private PontoTuristicoDTO toDTO(PontoTuristico ponto) {
        PontoTuristicoDTO dto = new PontoTuristicoDTO();
        dto.setId(ponto.getId());
        dto.setNome(ponto.getNome());
        dto.setDescricao(ponto.getDescricao());
        dto.setCidade(ponto.getCidade());
        dto.setEstado(ponto.getEstado());
        dto.setPais(ponto.getPais());
        dto.setLatitude(ponto.getLatitude());
        dto.setLongitude(ponto.getLongitude());
        dto.setEndereco(ponto.getEndereco());
        dto.setCriadoPorId(ponto.getCriadoPor().getId());
        dto.setCriadoPorLogin(ponto.getCriadoPor().getLogin());
        dto.setNotaMedia(ponto.getNotaMedia());
        dto.setCreatedAt(ponto.getCreatedAt());
        
        // Buscar a primeira foto do ponto para usar como foto principal
        String fotoUrl = null;
        try {
            List<Foto> fotos = fotoRepository.findByPontoId(ponto.getId());
            if (fotos != null && !fotos.isEmpty()) {
                fotoUrl = "/uploads/" + fotos.get(0).getFilename();
            }
        } catch (Exception e) {
            // Se houver erro ao buscar fotos, continua sem fotoUrl
            // Não deve interromper a criação do DTO
        }
        dto.setFotoUrl(fotoUrl);
        
        return dto;
    }

    @Cacheable(value = "cidades")
    public List<String> getCidades() {
        return pontoTuristicoRepository.findDistinctCidades();
    }

    @Cacheable(value = "estados")
    public List<String> getEstados() {
        return pontoTuristicoRepository.findDistinctEstados();
    }
}

