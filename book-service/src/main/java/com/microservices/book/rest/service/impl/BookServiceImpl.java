package com.microservices.book.rest.service.impl;


import com.microservices.book.rest.dao.BookDao;
import com.microservices.book.rest.eception.ResourceNotFoundException;
import com.microservices.book.rest.logging.AppLogger;
import com.microservices.book.rest.model.Book;
import com.microservices.book.rest.producer.BookProducer;
import com.microservices.book.rest.service.IBookService;
import com.microservices.book.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements IBookService {


    private BookDao bookDao;
    private BookProducer bookProducer;

    @Autowired
    public BookServiceImpl(BookDao bookDao, BookProducer bookProducer) {
        this.bookDao = bookDao;
        this.bookProducer = bookProducer;
    }

    @Override
    public Book addBook(Book book) {
        AppLogger.info(BookServiceImpl.class, "adding single book record ");
        try {
            Book addSingleBookRecord = bookDao.addSingleBookRecord(book);

            //publish messages to kafka topic
            bookProducer.sendBookEvent(Constants.BOOK_CREATED, addSingleBookRecord);
            return addSingleBookRecord;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while adding single book record: ", e);
            throw new ResourceNotFoundException("exception occurred while adding book record");
        }

    }

    @Override
    public Book updateBook(Book book, String bookId) {
        AppLogger.info(BookServiceImpl.class, "going to updating book record by id ");
        try {
            Book updateBookRecord = bookDao.updateSingleBookRecordById(book, bookId);

            // update book record and send to kafka topic
            bookProducer.sendBookEvent(Constants.BOOK_UPDATED, updateBookRecord);
            return updateBookRecord;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while updating book record: ", e);
            throw new ResourceNotFoundException("exception occurred while updating book record");
        }
    }

    @Override
    public Book deleteBook(String bookId) {
        AppLogger.info(BookServiceImpl.class, "deleting book record by id ");
        try {
            Book existingBookRecordForDelete = bookDao.deleteSingleBookRecordById(bookId);

            // delete book record
            bookProducer.sendBookEvent(Constants.BOOK_DELETED, existingBookRecordForDelete);
            return existingBookRecordForDelete;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while deleting book record: ", e);
            throw new ResourceNotFoundException("exception occurred while deleting book record");
        }

    }

    @Override
    public Book getBookById(String bookId, String bookName) {
        AppLogger.info(BookServiceImpl.class, "getting book record by id ");
        try {
            Book singleBookRecordById = bookDao.getSingleBookRecordById(bookId, bookName);
            return singleBookRecordById;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while getting book record: ", e);
            throw new ResourceNotFoundException("exception occurred while getting book record");
        }
    }

    @Override
    public List<Book> getAllBooks() {
        AppLogger.info(BookServiceImpl.class, "getting all books ");
        try {
            List<Book> listOfBookRecord = bookDao.getListOfBooksRecords();
            return listOfBookRecord;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while getting list of books: ", e);
            throw new ResourceNotFoundException("exception occurred while getting books");
        }
    }

    @Override
    public List<Book> addListOfBooks(List<Book> books) {
        AppLogger.info(BookServiceImpl.class, "adding books to list");
        try {
            List<Book> addedListOfBooksRecords = bookDao.addListOfBooksRecords(books);
            addedListOfBooksRecords.forEach(record -> bookProducer.sendBookEvent(Constants.BOOK_CREATED, record));
            return addedListOfBooksRecords;
        } catch (Exception e) {
            AppLogger.error(BookServiceImpl.class, "error occurred while adding list of books: ", e);
            throw new ResourceNotFoundException("exception occurred while adding list of books");
        }
    }
}
