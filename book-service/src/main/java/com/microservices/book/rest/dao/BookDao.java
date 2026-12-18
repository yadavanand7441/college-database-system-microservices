package com.microservices.book.rest.dao;

import com.microservices.book.rest.eception.ResourceNotFoundException;
import com.microservices.book.rest.logging.AppLogger;
import com.microservices.book.rest.model.Book;
import com.microservices.book.rest.repositories.BookRepository;
import com.microservices.book.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookDao {

    private BookRepository bookRepository;

    @Autowired
    public BookDao(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable(cacheNames = Constants.SINGLE_CACHE_BOOK_RECORD, key = "#bookId + '_' + #bookName", unless = "#result == null")
    public Book getSingleBookRecordById(String bookId, String bookName) {
        AppLogger.info(BookDao.class, "DATABASE HIT: Getting single book data from database");
        Book singleBookRecordById = bookRepository.findByBookIdAndBookName(bookId, bookName).orElseThrow(() -> new ResourceNotFoundException("book record not found "));
        AppLogger.debug(BookDao.class, "singleBookRecordById: " + singleBookRecordById);
        return singleBookRecordById;
    }

    @Cacheable(cacheNames = Constants.ALL_CACHE_BOOK_RECORDS, key = "", unless = "#result == null")
    public List<Book> getListOfBooksRecords() {
        AppLogger.info(BookDao.class, "DATABASE HIT: Getting list of book record from database");
        List<Book> listOfBookRecords = bookRepository.findAll();
        AppLogger.debug(BookDao.class, "listOfBookRecords: " + listOfBookRecords);
        return listOfBookRecords;
    }

    @CacheEvict(cacheNames = Constants.SINGLE_CACHE_BOOK_RECORD, allEntries = true)
    public Book addSingleBookRecord(Book book) {
        AppLogger.info(BookDao.class, "DATABASE HIT: Adding single book data to database");
        Book singleBookRecord = bookRepository.save(book);
        AppLogger.debug(BookDao.class, "singleBookRecord: " + singleBookRecord);
        return singleBookRecord;
    }

    @CachePut(cacheNames = Constants.ALL_CACHE_BOOK_RECORDS, key = "#bookId")
    public Book updateSingleBookRecordById(Book book, String bookId) {
        AppLogger.info(BookDao.class, "DATABASE HIT: Updating single book data from database");
        Book existingBookRecord = bookRepository.findById(bookId).orElseThrow(() -> new ResourceNotFoundException("book record not found with id: " + bookId));
        existingBookRecord.setAuthor(book.getAuthor());
        existingBookRecord.setBookName(book.getBookName());
        existingBookRecord.setPrice(book.getPrice());

        Book updatedSingleBookRecord = bookRepository.save(existingBookRecord);
        AppLogger.debug(BookDao.class, "updatedSingleBookRecord: " + updatedSingleBookRecord);
        return updatedSingleBookRecord;
    }

    @CacheEvict(cacheNames = Constants.SINGLE_CACHE_BOOK_RECORD, key = "#bookId")
    public Book deleteSingleBookRecordById(String bookId) {
        AppLogger.info(BookDao.class, "DATABASE HIT: Deleting single book data from database");
        Book existingBookRecordById = bookRepository.findById(bookId).orElseThrow(() -> new ResourceNotFoundException("book record not found with id: " + bookId));
        AppLogger.debug(BookDao.class, "existingBookRecordById: " + existingBookRecordById);
        bookRepository.delete(existingBookRecordById);
        return existingBookRecordById;
    }

    @CacheEvict(cacheNames = Constants.ALL_CACHE_BOOK_RECORDS, allEntries = true)
    public List<Book> addListOfBooksRecords(List<Book> books) {
        AppLogger.info(BookDao.class, "DATABASE HIT: Adding list of book records into database");
        List<Book> addedListOfBooksRecords = bookRepository.saveAll(books);
        AppLogger.debug(BookDao.class, "addedListOfBooksRecords: " + addedListOfBooksRecords);
        return addedListOfBooksRecords;
    }
}
