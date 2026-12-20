package com.microservices.professor.rest.dao;

import com.microservices.professor.rest.exception.ResourceNotFoundException;
import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.repositories.BookRepository;
import com.microservices.professor.rest.util.Constants;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookDao {

    private final BookRepository bookRepository;

    public BookDao(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.BOOK_SINGLE_RECORD, key = "#bookId", unless = "#result == null")
    public Book getBookById(String bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.ALL_BOOK_RECORDS, key = "'all'", unless = "#result == null")
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Transactional
    @CacheEvict(cacheNames = {
            Constants.BOOK_SINGLE_RECORD, Constants.ALL_BOOK_RECORDS,
            Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS
    }, allEntries = true)
    public List<Book> saveSnapshots(List<Book> books) {
        return bookRepository.saveAll(books);
    }
}
