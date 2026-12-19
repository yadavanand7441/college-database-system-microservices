package com.microservices.student.rest.repositories;


import com.microservices.student.rest.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    Optional<Book> findByBookIdAndBookName(String bookId, String bookName);

    @Modifying
    @Query(value = "DELETE FROM student_schema.student_book WHERE book_id = :bookId", nativeQuery = true)
    void deleteStudentLinksByBookId(@Param("bookId") String bookId);
}
