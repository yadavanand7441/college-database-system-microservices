package com.microservices.professor.rest.controller;

import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Professor;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.service.IProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/professors")
public class ProfessorController {

    private final IProfessorService professorService;

    public ProfessorController(IProfessorService professorService) {
        this.professorService = professorService;
    }

    @PostMapping
    public ResponseEntity<Professor> addProfessor(@RequestBody Professor professor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(professorService.addProfessor(professor));
    }

    @GetMapping("/{professorId}")
    public ResponseEntity<Professor> getProfessor(@PathVariable long professorId) {
        return ResponseEntity.ok(professorService.getProfessorById(professorId));
    }

    @GetMapping
    public ResponseEntity<List<Professor>> getAllProfessors() {
        return ResponseEntity.ok(professorService.getAllProfessors());
    }

    @PutMapping("/{professorId}")
    public ResponseEntity<Professor> updateProfessor(@PathVariable long professorId,
                                                     @RequestBody Professor professor) {
        return ResponseEntity.ok(professorService.updateProfessor(professorId, professor));
    }

    @DeleteMapping("/{professorId}")
    public ResponseEntity<Professor> deleteProfessor(@PathVariable long professorId) {
        return ResponseEntity.ok(professorService.deleteProfessor(professorId));
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getStudents() {
        return ResponseEntity.ok(professorService.getAllStudents());
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<Student> getStudent(@PathVariable long studentId) {
        return ResponseEntity.ok(professorService.getStudentById(studentId));
    }

    @GetMapping("/books")
    public ResponseEntity<List<Book>> getBooks() {
        return ResponseEntity.ok(professorService.getAllBooks());
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<Book> getBook(@PathVariable String bookId) {
        return ResponseEntity.ok(professorService.getBookById(bookId));
    }
}
