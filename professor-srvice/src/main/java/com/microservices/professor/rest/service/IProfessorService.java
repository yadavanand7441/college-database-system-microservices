package com.microservices.professor.rest.service;

import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Professor;
import com.microservices.professor.rest.model.Student;

import java.util.List;

public interface IProfessorService {

    Professor addProfessor(Professor professor);

    Professor getProfessorById(long professorId);

    List<Professor> getAllProfessors();

    Professor updateProfessor(long professorId, Professor professor);

    Professor deleteProfessor(long professorId);

    Student getStudentById(long studentId);

    List<Student> getAllStudents();

    Book getBookById(String bookId);

    List<Book> getAllBooks();
}
