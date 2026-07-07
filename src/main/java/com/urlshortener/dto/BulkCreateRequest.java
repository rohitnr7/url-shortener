package com.urlshortener.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkCreateRequest {

    @NotEmpty(message = "URLs list cannot be empty")
    @Size(max = 100, message = "Maximum 100 URLs per request")
    @Valid
    private List<CreateUrlRequest> urls;
}
