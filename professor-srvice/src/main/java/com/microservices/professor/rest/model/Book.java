package com.microservices.professor.rest.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "book", schema = "professor_schema")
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
