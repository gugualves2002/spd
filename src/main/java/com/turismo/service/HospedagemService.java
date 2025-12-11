package com.turismo.service;

import com.turismo.dto.HospedagemDTO;
import com.turismo.model.Hospedagem;
import com.turismo.model.PontoTuristico;
import com.turismo.repository.HospedagemRepository;
import com.turismo.repository.PontoTuristicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HospedagemService {

    @Autowired
    private HospedagemRepository hospedagemRepository;

    @Autowired
    private PontoTuristicoRepository pontoTuristicoRepository;

    @Transactional
    public HospedagemDTO create(HospedagemDTO dto) {
        PontoTuristico ponto = pontoTuristicoRepository.findById(dto.getPontoId())
                .orElseThrow(() -> new RuntimeException("Ponto turístico não encontrado"));

        Hospedagem hospedagem = new Hospedagem();
        hospedagem.setPonto(ponto);
        hospedagem.setNome(dto.getNome());
        hospedagem.setEndereco(dto.getEndereco());
        hospedagem.setTelefone(dto.getTelefone());
        hospedagem.setPrecoMedio(dto.getPrecoMedio());
        hospedagem.setTipo(dto.getTipo());
        hospedagem.setLinkReserva(dto.getLinkReserva());

        hospedagem = hospedagemRepository.save(hospedagem);
        return toDTO(hospedagem);
    }

    public List<HospedagemDTO> findByPontoId(Long pontoId) {
        return hospedagemRepository.findByPontoId(pontoId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public HospedagemDTO findById(Long id) {
        Hospedagem hospedagem = hospedagemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospedagem não encontrada"));
        return toDTO(hospedagem);
    }

    @Transactional
    public HospedagemDTO update(Long id, HospedagemDTO dto) {
        Hospedagem hospedagem = hospedagemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospedagem não encontrada"));

        hospedagem.setNome(dto.getNome());
        hospedagem.setEndereco(dto.getEndereco());
        hospedagem.setTelefone(dto.getTelefone());
        hospedagem.setPrecoMedio(dto.getPrecoMedio());
        hospedagem.setTipo(dto.getTipo());
        hospedagem.setLinkReserva(dto.getLinkReserva());

        hospedagem = hospedagemRepository.save(hospedagem);
        return toDTO(hospedagem);
    }

    @Transactional
    public void delete(Long id) {
        hospedagemRepository.deleteById(id);
    }

    private HospedagemDTO toDTO(Hospedagem hospedagem) {
        HospedagemDTO dto = new HospedagemDTO();
        dto.setId(hospedagem.getId());
        dto.setPontoId(hospedagem.getPonto().getId());
        dto.setNome(hospedagem.getNome());
        dto.setEndereco(hospedagem.getEndereco());
        dto.setTelefone(hospedagem.getTelefone());
        dto.setPrecoMedio(hospedagem.getPrecoMedio());
        dto.setTipo(hospedagem.getTipo());
        dto.setLinkReserva(hospedagem.getLinkReserva());
        return dto;
    }
}

