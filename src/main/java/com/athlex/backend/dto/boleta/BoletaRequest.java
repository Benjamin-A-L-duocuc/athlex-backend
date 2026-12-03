package com.athlex.backend.dto.boleta;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record BoletaRequest(
        @NotEmpty(message = "La boleta debe tener al menos un producto")
        @Valid
        List<ItemBoletaRequest> items) {
}
