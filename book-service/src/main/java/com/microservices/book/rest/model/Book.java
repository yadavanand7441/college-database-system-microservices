package com.microservices.book.rest.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "book", schema = "book_schema")
public class Book {

    @Id
    private String bookId;
    private String bookName;
    private String author;
    private double price;
}
