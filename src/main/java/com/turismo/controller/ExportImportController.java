package com.turismo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.turismo.dto.PontoTuristicoCreateDTO;
import com.turismo.dto.PontoTuristicoDTO;
import com.turismo.model.Usuario;
import com.turismo.repository.UsuarioRepository;
import com.turismo.service.PontoTuristicoService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping({"/api/pontos", "/api/pontos-turisticos"})
@CrossOrigin(origins = "*")
public class ExportImportController {

    @Autowired
    private PontoTuristicoService pontoTuristicoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/export/{formato}")
    public ResponseEntity<?> exportar(@PathVariable String formato) {
        try {
            List<PontoTuristicoDTO> pontos = new ArrayList<>();
            Page<PontoTuristicoDTO> page = pontoTuristicoService.findAll(PageRequest.of(0, 1000));
            pontos.addAll(page.getContent());
            
            // Se houver mais páginas, buscar todas
            int totalPages = page.getTotalPages();
            for (int i = 1; i < totalPages; i++) {
                page = pontoTuristicoService.findAll(PageRequest.of(i, 1000));
                pontos.addAll(page.getContent());
            }

            byte[] data;
            String contentType;
            String filename;

            switch (formato.toUpperCase()) {
                case "JSON":
                    ObjectMapper jsonMapper = new ObjectMapper();
                    data = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(pontos);
                    contentType = MediaType.APPLICATION_JSON_VALUE;
                    filename = "pontos_turisticos.json";
                    break;

                case "XML":
                    XmlMapper xmlMapper = new XmlMapper();
                    PontosWrapper wrapper = new PontosWrapper();
                    wrapper.setPontos(pontos);
                    data = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(wrapper);
                    contentType = MediaType.APPLICATION_XML_VALUE;
                    filename = "pontos_turisticos.xml";
                    break;

                case "CSV":
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8);
                    CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                            .builder()
                            .setHeader("ID", "Nome", "Descrição", "Cidade", "Estado", "País", 
                                       "Latitude", "Longitude", "Endereço", "Nota Média")
                            .build());
                    
                    for (PontoTuristicoDTO ponto : pontos) {
                        csvPrinter.printRecord(
                            ponto.getId(),
                            ponto.getNome(),
                            ponto.getDescricao(),
                            ponto.getCidade(),
                            ponto.getEstado(),
                            ponto.getPais(),
                            ponto.getLatitude(),
                            ponto.getLongitude(),
                            ponto.getEndereco(),
                            ponto.getNotaMedia()
                        );
                    }
                    csvPrinter.flush();
                    data = baos.toByteArray();
                    contentType = "text/csv";
                    filename = "pontos_turisticos.csv";
                    break;

                default:
                    return ResponseEntity.badRequest().body("Formato não suportado. Use: JSON, XML ou CSV");
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(data);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao exportar: " + e.getMessage());
        }
    }

    @PostMapping("/import/{formato}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> importar(@PathVariable String formato,
                                      @RequestParam("file") MultipartFile file) {
        try {
            final List<PontoTuristicoDTO> pontos = new ArrayList<>();

            switch (formato.toUpperCase()) {
                case "JSON": {
                    ObjectMapper jsonMapper = new ObjectMapper();
                    List<PontoTuristicoDTO> pontosJson = jsonMapper.readValue(file.getInputStream(),
                            jsonMapper.getTypeFactory().constructCollectionType(List.class, PontoTuristicoDTO.class));
                    pontos.addAll(pontosJson);
                    break;
                }

                case "XML": {
                    XmlMapper xmlMapper = new XmlMapper();
                    PontosWrapper wrapper = xmlMapper.readValue(file.getInputStream(), PontosWrapper.class);
                    pontos.addAll(wrapper.getPontos());
                    break;
                }

                case "CSV":
                    try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
                        org.apache.commons.csv.CSVParser parser = CSVFormat.DEFAULT
                                .builder()
                                .setHeader()
                                .setSkipHeaderRecord(true)
                                .build()
                                .parse(reader);
                        
                        for (org.apache.commons.csv.CSVRecord record : parser) {
                            PontoTuristicoDTO ponto = new PontoTuristicoDTO();
                            ponto.setNome(record.get("Nome"));
                            ponto.setDescricao(record.get("Descrição"));
                            ponto.setCidade(record.get("Cidade"));
                            ponto.setEstado(record.get("Estado"));
                            ponto.setPais(record.get("País"));
                            String latStr = record.get("Latitude");
                            if (latStr != null && !latStr.isEmpty()) {
                                ponto.setLatitude(new java.math.BigDecimal(latStr));
                            }
                            String lngStr = record.get("Longitude");
                            if (lngStr != null && !lngStr.isEmpty()) {
                                ponto.setLongitude(new java.math.BigDecimal(lngStr));
                            }
                            ponto.setEndereco(record.get("Endereço"));
                            pontos.add(ponto);
                        }
                    }
                    break;

                default:
                    return ResponseEntity.badRequest().body("Formato não suportado. Use: JSON, XML ou CSV");
            }

            // Importar pontos usando o primeiro usuário admin encontrado
            Usuario adminUser = usuarioRepository.findAll().stream()
                    .filter(u -> u.getRole() == Usuario.Role.ADMIN)
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Nenhum usuário admin encontrado para importação"));

            int importados = 0;
            for (PontoTuristicoDTO pontoDTO : pontos) {
                try {
                    PontoTuristicoCreateDTO createDTO = new PontoTuristicoCreateDTO();
                    createDTO.setNome(pontoDTO.getNome());
                    createDTO.setDescricao(pontoDTO.getDescricao());
                    createDTO.setCidade(pontoDTO.getCidade());
                    createDTO.setEstado(pontoDTO.getEstado());
                    createDTO.setPais(pontoDTO.getPais());
                    createDTO.setLatitude(pontoDTO.getLatitude());
                    createDTO.setLongitude(pontoDTO.getLongitude());
                    createDTO.setEndereco(pontoDTO.getEndereco());
                    
                    pontoTuristicoService.create(createDTO, adminUser.getId());
                    importados++;
                } catch (Exception e) {
                    // Continuar importação mesmo se houver erros
                }
            }

            return ResponseEntity.ok().body("Importados " + importados + " de " + pontos.size() + " pontos turísticos");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao importar: " + e.getMessage());
        }
    }

    private static class PontosWrapper {
        private List<PontoTuristicoDTO> pontos;

        public List<PontoTuristicoDTO> getPontos() {
            return pontos;
        }

        public void setPontos(List<PontoTuristicoDTO> pontos) {
            this.pontos = pontos;
        }
    }
}

