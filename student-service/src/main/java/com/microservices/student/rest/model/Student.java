package com.microservices.student.rest.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;


@Data
@Entity
@Table(name = "student")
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
    private double studentMarks;

    @JsonIgnore
    @OneToMany
    List<Book> books;


}
