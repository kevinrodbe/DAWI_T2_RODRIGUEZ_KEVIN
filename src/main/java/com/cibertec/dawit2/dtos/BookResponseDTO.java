package com.cibertec.dawit2.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookResponseDTO {

    @JsonProperty("id")
    private final Long id;

    @JsonProperty("titulo")
    private final String title;

    @JsonProperty("autor")
    private final String author;

    @JsonProperty("isbn")
    private final String isbn;

    @JsonProperty("stock")
    private final Integer stock;
}
