package com.microservices.book.rest.controller;


import com.microservices.book.rest.logging.AppLogger;
import com.microservices.book.rest.model.Book;
import com.microservices.book.rest.service.IBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private IBookService iBookService;

    @Autowired
    public BookController(IBookService iBookService) {
        this.iBookService = iBookService;
    }

    @PostMapping("/addOneBook")
    public ResponseEntity<Book> addBook(@RequestBody Book book) {
        AppLogger.debug(BookController.class, "adding single book record");
        Book addBook = iBookService.addBook(book);
        AppLogger.info(BookController.class, "single book record added successfully");
        return ResponseEntity.ok(addBook);
    }

    @GetMapping("/getAllBookData")
    public ResponseEntity<List<Book>> getAllBooks() {
        AppLogger.debug(BookController.class, "getting all books record");
        List<Book> allBooks = iBookService.getAllBooks();
        AppLogger.info(BookController.class, "all books record retrieved successfully");
        return ResponseEntity.ok(allBooks);
    }

    @GetMapping("getOneBookById")
    public ResponseEntity<Book> getBookById(@RequestParam("bookId") String bookById, @RequestParam("bookName") String bookName) {
        AppLogger.debug(BookController.class, "getting book by id " + bookById);
        Book getBookDataById = iBookService.getBookById(bookById, bookName);
        AppLogger.info(BookController.class, "single book record retrieved successfully");
        return ResponseEntity.ok(getBookDataById);
    }

    @PutMapping("/updateBookById/{id}")
    public ResponseEntity<Book> updateBook(@RequestBody Book book, @PathVariable("id") String bookId) {
        AppLogger.debug(BookController.class, "updating book by id " + bookId);
        Book updatedBookData = iBookService.updateBook(book, bookId);
        AppLogger.info(BookController.class, "single book record updated successfully");
        return ResponseEntity.ok(updatedBookData);
    }

    @PostMapping("/addListOfBooks")
    public ResponseEntity<List<Book>> addListOfBooks(@RequestBody List<Book> books) {
        AppLogger.debug(BookController.class, "adding list of books record ");
        List<Book> addListOfBooks = iBookService.addListOfBooks(books);
        AppLogger.info(BookController.class, "list of books record added successfully");
        return ResponseEntity.ok(addListOfBooks);
    }

    @DeleteMapping("/deleteBookById/{bookId}")
    public ResponseEntity<Book> deleteBookById(@PathVariable String bookId) {
        AppLogger.debug(BookController.class, "deleting book by id " + bookId);
        Book deletedBookData = iBookService.deleteBook(bookId);
        AppLogger.info(BookController.class, "single book record deleted successfully");
        return ResponseEntity.ok(deletedBookData);
    }
}
