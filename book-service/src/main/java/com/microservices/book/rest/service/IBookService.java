package com.microservices.book.rest.service;


import com.microservices.book.rest.model.Book;

import java.util.List;

public interface IBookService {

    Book addBook(Book book);

    Book updateBook(Book book, String bookId);

    Book deleteBook(String bookId);

    Book getBookById(String bookId, String bookName);

    List<Book> getAllBooks();

    List<Book> addListOfBooks(List<Book> books);
}
