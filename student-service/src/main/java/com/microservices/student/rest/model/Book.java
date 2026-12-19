package com.microservices.student.rest.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "book", schema = "student_schema")
public class Book {

    @Id
    private String bookId;
    private String bookName;
    private String author;
    private Double price;

    @ManyToMany(mappedBy = "studentBooks")
    @ToString.Exclude
    @JsonIgnore
    private List<Student> students;
}
