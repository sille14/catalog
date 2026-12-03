package com.example.catalog;

import com.example.catalog.data.domain.Book;
import com.example.catalog.data.repository.BookRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class BookControllerHttpTests {

    @LocalServerPort
    private int port;

    @Autowired
    private BookRepository bookRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://localhost:" + port);
        // Remove startup seed data so each test has a known set of books.
        bookRepository.deleteAll();
        bookRepository.saveAndFlush(book(9780134685991L, "Effective Java", "Joshua Bloch"));
        bookRepository.saveAndFlush(book(9781617294945L, "Spring in Action", "Craig Walls"));
    }

    @AfterEach
    void cleanUp() {
        // HTTP requests run in a separate transaction, so clean up explicitly.
        bookRepository.deleteAllById(java.util.List.of(9780134685991L, 9781617294945L));
    }

    @Test
    void getBooksReturnsAllBooks() {
        var response = client.get().uri("/books").retrieve().toEntity(Book[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).extracting(Book::getIsbn)
                .containsExactlyInAnyOrder(9780134685991L, 9781617294945L);
    }

    @Test
    void getBooksFiltersByQuery() {
        var response = client.get().uri("/books?query=Java").retrieve().toEntity(Book[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).extracting(Book::getIsbn)
                .containsExactly(9780134685991L);
    }

    @Test
    void getBookReturnsBookWithMatchingIsbn() {
        var response = client.get().uri("/books/{isbn}", 9780134685991L)
                .retrieve().toEntity(Book.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getIsbn()).isEqualTo(9780134685991L);
        assertThat(response.getBody().getTitle()).isEqualTo("Effective Java");
        assertThat(response.getBody().getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(response.getBody().getDescription()).isEqualTo("Programming reference");
    }

    private Book book(long isbn, String title, String author) {
        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setDescription("Programming reference");
        return book;
    }
}
