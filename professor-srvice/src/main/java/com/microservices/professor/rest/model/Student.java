package com.microservices.professor.rest.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "student", schema = "professor_schema")
public class Student {

    private static final long serialVersionUID = 20260610L;

    @Id
    private long studentId;
    private String studentName;
    private String studentAddress;
    @Transient
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate studentDateOfBirth;
    private Integer age;
    private String studentClass;
    private String studentSection;
    private Double studentMarks;

    @ManyToMany
    @JoinTable(name = "student_book", schema = "professor_schema", joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "book_id"))
    @ToString.Exclude
    private List<Book> studentBooks;
}
