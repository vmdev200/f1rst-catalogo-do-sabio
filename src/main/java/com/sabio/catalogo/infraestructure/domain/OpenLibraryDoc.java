package com.sabio.catalogo.infraestructure.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibraryDoc {
    @JsonProperty("title")
    public String title;

    @JsonProperty("author_name")
    public List<String> authorName;

    @JsonProperty("subject")
    public List<String> subject;

    @JsonProperty("first_sentence")
    public String firstSentence;
}