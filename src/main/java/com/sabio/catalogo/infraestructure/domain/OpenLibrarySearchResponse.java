package com.sabio.catalogo.infraestructure.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibrarySearchResponse {
    @JsonProperty("docs")
    public List<OpenLibraryDoc> docs;
}
