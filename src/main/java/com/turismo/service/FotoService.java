package com.turismo.service;

import com.turismo.dto.FotoDTO;
import com.turismo.dto.FotoResponseDTO;
import com.turismo.mongodb.model.Foto;
import com.turismo.mongodb.repository.FotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FotoService {

    @Autowired
    private FotoRepository fotoRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public FotoResponseDTO upload(FotoDTO dto, Long usuarioId) throws IOException {
        // Verificar limite de 10 fotos por ponto
        long count = fotoRepository.countByPontoId(dto.getPontoId());
        if (count >= 10) {
            throw new RuntimeException("Limite de 10 fotos por ponto turístico atingido");
        }

        MultipartFile arquivo = dto.getArquivo();
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RuntimeException("Arquivo não pode estar vazio");
        }
        
        String originalFilename = arquivo.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : ".jpg"; // Extensão padrão se não houver
        
        String filename = UUID.randomUUID().toString() + extension;
        Path uploadPath = Paths.get(uploadDir);
        
        // Criar diretório se não existir
        try {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new IOException("Erro ao criar diretório de upload: " + e.getMessage(), e);
        }

        Path filePath = uploadPath.resolve(filename);
        try {
            Files.copy(arquivo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IOException("Erro ao salvar arquivo: " + e.getMessage(), e);
        }

        Foto foto = new Foto();
        foto.setPontoId(dto.getPontoId());
        foto.setUsuarioId(usuarioId);
        foto.setFilename(filename);
        foto.setTitulo(dto.getTitulo());
        foto.setPath(filePath.toString());
        foto.setCreatedAt(LocalDateTime.now());

        foto = fotoRepository.save(foto);

        FotoResponseDTO response = new FotoResponseDTO();
        response.setId(foto.getId());
        response.setPontoId(foto.getPontoId());
        response.setUsuarioId(foto.getUsuarioId());
        response.setFilename(foto.getFilename());
        response.setTitulo(foto.getTitulo());
        response.setUrl("/uploads/" + filename);
        response.setCreatedAt(foto.getCreatedAt());

        return response;
    }

    public List<FotoResponseDTO> findByPontoId(Long pontoId) {
        return fotoRepository.findByPontoId(pontoId).stream()
                .map(foto -> {
                    FotoResponseDTO dto = new FotoResponseDTO();
                    dto.setId(foto.getId());
                    dto.setPontoId(foto.getPontoId());
                    dto.setUsuarioId(foto.getUsuarioId());
                    dto.setFilename(foto.getFilename());
                    dto.setTitulo(foto.getTitulo());
                    dto.setUrl("/uploads/" + foto.getFilename());
                    dto.setCreatedAt(foto.getCreatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public void delete(String id, Long usuarioId) throws IOException {
        Foto foto = fotoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Foto não encontrada"));

        // Verificar permissão (usuário que fez upload ou admin)
        // TODO: adicionar verificação de role admin

        // Deletar arquivo do disco
        Path filePath = Paths.get(foto.getPath());
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }

        fotoRepository.delete(foto);
    }
}

