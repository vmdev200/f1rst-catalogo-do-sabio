package com.sabio.catalogo.infraestructure.gateways;

import com.sabio.catalogo.infraestructure.domain.OpenLibraryDoc;
import com.sabio.catalogo.infraestructure.domain.OpenLibraryGateway;
import com.sabio.catalogo.infraestructure.domain.OpenLibrarySearchResponse;
import com.sabio.catalogo.domain.entities.Book;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
public class OpenLibraryRestGateway implements OpenLibraryGateway {

    private final WebClient webClient;

    public OpenLibraryRestGateway(
            @Value("${openlibrary.base-url:https://openlibrary.org}") String baseUrl) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(20));
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    @Override
    public List<Book> fetchByGenre(String genre, int limit) {
        return callSearch(limit, genre);
    }

    private List<Book> callSearch(int limit, String subject) {
        WebClient.RequestHeadersSpec<?> req = webClient.get()
                .uri(uriBuilder -> {
                    var b = uriBuilder.path("/search.json")
                            .queryParam("subject", subject)
                            .queryParam("limit", limit);

                    return b.build();
                });

        OpenLibrarySearchResponse resp = req.retrieve()
                .bodyToMono(OpenLibrarySearchResponse.class)
                .block(Duration.ofSeconds(15));

        List<Book> out = new ArrayList<>();
        if (resp != null && resp.docs != null) {
            for (OpenLibraryDoc d : resp.docs) {
                String title = d.title != null ? d.title : "Unknown title";
                String author = (d.authorName != null && !d.authorName.isEmpty())
                        ? d.authorName.getFirst() : "Unknown author";
                out.add(new Book(title, author, subject));
            }
        }
        return out;
    }
}
