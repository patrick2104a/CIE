package com.api.cie.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.cie.dto.response.CieResponse;
import com.api.cie.service.CieService;
import com.api.cie.shared.pagination.PaginationRequest;
import com.api.cie.shared.pagination.PaginationResult;
import com.api.cie.shared.response.ResponseBase;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/cie-10")
@RequiredArgsConstructor
public class CieController {

    private final CieService cieService;

    @GetMapping("/pagination")
    public ResponseEntity<ResponseBase<PaginationResult<CieResponse>>> listPaginated(
            @ParameterObject PaginationRequest request) {

        PaginationResult<CieResponse> page = cieService.listPaginated(request);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseBase.ok("Lista obtenida correctamente", page));

    }

    @GetMapping("/{clave}")
    public ResponseEntity<ResponseBase<CieResponse>> getById(@PathVariable String clave) {
        CieResponse response = cieService.obtenerPorClave(clave);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseBase.ok("Diagnóstico obtenido correctamente", response));
    }
    
}
