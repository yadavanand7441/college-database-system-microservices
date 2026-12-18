package com.microservices.book.rest.repositories;


import com.microservices.book.rest.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    Optional<Book> findByBookIdAndBookName(String bookId, String bookName);
}
