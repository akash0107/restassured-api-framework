package com.akashdebnath.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/** A pet as the API sends and receives it. Records keep models immutable and equality value-based. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Pet(Long id, String name, Category category, List<String> photoUrls, List<Tag> tags, PetStatus status) {

    public Pet withStatus(PetStatus newStatus) {
        return new Pet(id, name, category, photoUrls, tags, newStatus);
    }

    public Pet withName(String newName) {
        return new Pet(id, newName, category, photoUrls, tags, status);
    }
}
