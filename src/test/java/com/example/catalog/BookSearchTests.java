package com.example.catalog;

import com.example.catalog.data.domain.Book;
import com.example.catalog.data.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookSearchTests {

    @Autowired
    private BookRepository repository;

    @LocalServerPort
    private int port;

    @BeforeEach
    void seedBooks() {
        repository.deleteAll();
        save(1L, "Java Basics", "Practical programming", "Alice Smith");
        save(2L, "Java Advanced", "Database guide", "Bob Jones");
        save(3L, "100% SQL", null, null);
    }

    @Test
    void matchesAllKeywordsAcrossFieldsIgnoringCase() {
        assertThat(repository.search("  JAVA\tpractical  SMITH  "))
                .extracting(Book::getIsbn).containsExactly(1L);
        assertThat(repository.search("java missing")).isEmpty();
        assertThat(repository.search("java")).hasSize(2);
    }

    @Test
    void treatsWildcardsLiterallyAndAllowsNullFields() {
        assertThat(repository.search("%"))
                .extracting(Book::getIsbn).containsExactly(3L);
        assertThat(repository.search("_")).isEmpty();
        assertThat(repository.search("sql"))
                .extracting(Book::getIsbn).containsExactly(3L);
    }

    @Test
    void returnsAllBooksForMissingOrBlankQuery() {
        assertThat(repository.search(null)).hasSize(3);
        assertThat(repository.search("  \t ")).hasSize(3);
    }

    @Test
    void endpointAcceptsQueryAndReturnsBookFieldsAsJson() {
        RestClient client = RestClient.create("http://localhost:" + port);
        String result = client.get().uri("/books?query={query}", "JAVA SMITH")
                .retrieve().body(String.class);
        assertThat(result).startsWith("[").endsWith("]")
                .contains("\"isbn\":1", "\"title\":\"Java Basics\"",
                        "\"description\":\"Practical programming\"", "\"author\":\"Alice Smith\"")
                .doesNotContain("Java Advanced");
        assertThat(client.get().uri("/books?query=missing").retrieve().body(String.class))
                .isEqualTo("[]");
        assertThat(client.get().uri("/books").retrieve().body(String.class))
                .contains("Java Basics", "Java Advanced", "100% SQL");
    }

    private void save(long isbn, String title, String description, String author) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setDescription(description);
        book.setAuthor(author);
        repository.save(book);
    }
}
