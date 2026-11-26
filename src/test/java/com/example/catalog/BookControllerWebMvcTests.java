package com.example.catalog;

import com.example.catalog.controller.BookController;
import com.example.catalog.data.domain.Book;
import com.example.catalog.data.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerWebMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookRepository bookRepository;

    @Test
    void getBooksReturnsBooksAsJson() throws Exception {
        when(bookRepository.search(null)).thenReturn(List.of(book()));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].isbn").value(9780134685991L))
                .andExpect(jsonPath("$[0].title").value("Effective Java"))
                .andExpect(jsonPath("$[0].author").value("Joshua Bloch"))
                .andExpect(jsonPath("$[0].description").value("Java best practices"));
    }

    @Test
    void getBooksPassesQueryToRepository() throws Exception {
        when(bookRepository.search("Java")).thenReturn(List.of(book()));

        mockMvc.perform(get("/books").param("query", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));

        verify(bookRepository).search("Java");
    }

    @Test
    void getBookReturnsBookWithMatchingIsbn() throws Exception {
        when(bookRepository.findById(9780134685991L)).thenReturn(Optional.of(book()));

        mockMvc.perform(get("/books/{isbn}", 9780134685991L))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.isbn").value(9780134685991L))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.description").value("Java best practices"));
    }

    private Book book() {
        Book book = new Book();
        book.setIsbn(9780134685991L);
        book.setTitle("Effective Java");
        book.setAuthor("Joshua Bloch");
        book.setDescription("Java best practices");
        return book;
    }
}
