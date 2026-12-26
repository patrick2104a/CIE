package com.api.cie.service;

import com.api.cie.dto.response.CieResponse;
import com.api.cie.shared.pagination.PaginationRequest;
import com.api.cie.shared.pagination.PaginationResult;

public interface CieService {

    PaginationResult<CieResponse> listPaginated(PaginationRequest request);

    CieResponse obtenerPorClave(String  clave);

}
