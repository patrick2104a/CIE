package com.api.cie.service;

import java.text.Normalizer;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.api.cie.dto.response.CieResponse;
import com.api.cie.model.Cie;
import com.api.cie.repositories.CieRepository;
import com.api.cie.shared.exception.ResourceNotFoundException;
import com.api.cie.shared.pagination.PaginationRequest;
import com.api.cie.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class CieServiceImp implements CieService {

    private static final int MAX_PAGE_SIZE = 100;

    private final CieRepository cieRepository;
    private final ModelMapper modelMapper;


    @Override
    public PaginationResult<CieResponse> listPaginated(PaginationRequest request) {
        
        int pageNumber = (request.getPageNumber() == null || request.getPageNumber() < 1) ? 1
                : request.getPageNumber();
        int size = (request.getPageSize() == null || request.getPageSize() < 1) ? 10
                : Math.min(request.getPageSize(), MAX_PAGE_SIZE);

        int page = pageNumber - 1;

        Sort sort = Sort.unsorted();
        if (request.getOrderBy() != null && !request.getOrderBy().isBlank()) {
            sort = Boolean.TRUE.equals(request.getOrderAsc())
                    ? Sort.by(request.getOrderBy()).ascending()
                    : Sort.by(request.getOrderBy()).descending();
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Cie> pageResult;

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            String search = quitarTildes(request.getSearch().trim());
            pageResult = cieRepository
                    .findByDescripcionContainingIgnoreCaseOrClaveStartingWithIgnoreCase(search, search, pageable);
        } else {
            pageResult = cieRepository.findAll(pageable);
        }

        PaginationResult<CieResponse> response = new PaginationResult<>();

        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(pageResult.getTotalElements());
        response.setTotalNumberOfPages(pageResult.getTotalPages());
        response.setData(
                pageResult.getContent()
                        .stream()
                        .map(m -> modelMapper.map(m, CieResponse.class))
                        .toList());

        return response;
    }


    @Override
    public CieResponse obtenerPorClave(String clave) {
        
        return  cieRepository.findByClave(clave.trim().toUpperCase(Locale.ROOT)).map(c->modelMapper.map(c, CieResponse.class))
        .orElseThrow(()-> new ResourceNotFoundException("Diagnóstico no encontrado"));
    }

    // El catálogo está guardado sin tildes; se conserva la ñ porque sí distingue palabras
    private static String quitarTildes(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\u0301|(?<=[uU])\\u0308", "");
        return Normalizer.normalize(sinTildes, Normalizer.Form.NFC);
    }
    
}
