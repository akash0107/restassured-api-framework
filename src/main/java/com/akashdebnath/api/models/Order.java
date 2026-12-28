package com.akashdebnath.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Order(Long id, Long petId, Integer quantity, String shipDate, String status, Boolean complete) {
}
