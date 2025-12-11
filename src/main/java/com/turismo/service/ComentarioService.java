package com.turismo.service;

import com.turismo.dto.ComentarioDTO;
import com.turismo.mongodb.model.Comentario;
import com.turismo.mongodb.repository.ComentarioRepository;
import com.turismo.model.Usuario;
import com.turismo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class ComentarioService {

    @Autowired
    private ComentarioRepository comentarioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public ComentarioDTO create(ComentarioDTO dto, Long usuarioId) {
        if (dto.getTexto() == null || dto.getTexto().trim().isEmpty()) {
            throw new RuntimeException("Comentário não pode ser vazio");
        }
        if (dto.getTexto().length() > 500) {
            throw new RuntimeException("Comentário deve ter no máximo 500 caracteres");
        }

        Comentario comentario = new Comentario();
        comentario.setPontoId(dto.getPontoId());
        comentario.setUsuarioId(usuarioId);
        comentario.setTexto(dto.getTexto());
        comentario.setCreatedAt(LocalDateTime.now());
        comentario.setMetadata(dto.getMetadata());

        comentario = comentarioRepository.save(comentario);
        return toDTO(comentario);
    }

    public Page<ComentarioDTO> findByPontoId(Long pontoId, Pageable pageable) {
        return comentarioRepository.findByPontoIdOrderByCreatedAtDesc(pontoId, pageable)
                .map(this::toDTO);
    }

    public ComentarioDTO findById(String id) {
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));
        return toDTO(comentario);
    }

    public ComentarioDTO update(String id, ComentarioDTO dto, Long usuarioId) {
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!comentario.getUsuarioId().equals(usuarioId) && 
            !usuario.getRole().equals(Usuario.Role.ADMIN)) {
            throw new RuntimeException("Você não tem permissão para editar este comentário");
        }

        if (dto.getTexto() != null) {
            if (dto.getTexto().trim().isEmpty()) {
                throw new RuntimeException("Comentário não pode ser vazio");
            }
            if (dto.getTexto().length() > 500) {
                throw new RuntimeException("Comentário deve ter no máximo 500 caracteres");
            }
            comentario.setTexto(dto.getTexto());
        }

        comentario = comentarioRepository.save(comentario);
        return toDTO(comentario);
    }

    public void delete(String id, Long usuarioId) {
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!comentario.getUsuarioId().equals(usuarioId) && 
            !usuario.getRole().equals(Usuario.Role.ADMIN)) {
            throw new RuntimeException("Você não tem permissão para excluir este comentário");
        }

        comentarioRepository.delete(comentario);
    }

    public ComentarioDTO addResposta(String comentarioId, ComentarioDTO.RespostaDTO respostaDTO, Long usuarioId) {
        Comentario comentario = comentarioRepository.findById(comentarioId)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));

        Comentario.Resposta resposta = new Comentario.Resposta();
        resposta.setUsuarioId(usuarioId);
        resposta.setTexto(respostaDTO.getTexto());
        resposta.setData(LocalDateTime.now());

        comentario.getRespostas().add(resposta);
        comentario = comentarioRepository.save(comentario);
        return toDTO(comentario);
    }

    private ComentarioDTO toDTO(Comentario comentario) {
        ComentarioDTO dto = new ComentarioDTO();
        dto.setId(comentario.getId());
        dto.setPontoId(comentario.getPontoId());
        dto.setUsuarioId(comentario.getUsuarioId());
        Usuario usuario = usuarioRepository.findById(comentario.getUsuarioId()).orElse(null);
        if (usuario != null) {
            dto.setUsuarioLogin(usuario.getLogin());
        }
        dto.setTexto(comentario.getTexto());
        dto.setCreatedAt(comentario.getCreatedAt());
        dto.setMetadata(comentario.getMetadata());
        
        if (comentario.getRespostas() != null) {
            dto.setRespostas(comentario.getRespostas().stream().map(resposta -> {
                ComentarioDTO.RespostaDTO respDTO = new ComentarioDTO.RespostaDTO();
                respDTO.setUsuarioId(resposta.getUsuarioId());
                respDTO.setTexto(resposta.getTexto());
                respDTO.setData(resposta.getData());
                return respDTO;
            }).collect(Collectors.toList()));
        }
        
        return dto;
    }
}

