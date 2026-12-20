package com.microservices.professor.rest.dao;

import com.microservices.professor.rest.exception.ResourceNotFoundException;
import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Professor;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.repositories.BookRepository;
import com.microservices.professor.rest.repositories.ProfessorRepository;
import com.microservices.professor.rest.repositories.StudentRepository;
import com.microservices.professor.rest.util.Constants;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProfessorDao {

    private final ProfessorRepository professorRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;

    public ProfessorDao(ProfessorRepository professorRepository,
                        StudentRepository studentRepository,
                        BookRepository bookRepository) {
        this.professorRepository = professorRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    @CacheEvict(cacheNames = {Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS}, allEntries = true)
    public Professor addProfessor(Professor professor) {
        attachExistingRecords(professor);
        return professorRepository.save(professor);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.PROFESSOR_SINGLE_RECORD, key = "#professorId", unless = "#result == null")
    public Professor getProfessorById(long professorId) {
        return professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor not found with id: " + professorId));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.ALL_PROFESSOR_RECORDS, key = "'all'", unless = "#result == null")
    public List<Professor> getAllProfessors() {
        return professorRepository.findAll();
    }

    @Transactional
    @CacheEvict(cacheNames = {Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS}, allEntries = true)
    public Professor updateProfessor(long professorId, Professor professor) {
        Professor existing = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor not found with id: " + professorId));

        existing.setProfessorName(professor.getProfessorName());
        existing.setProfessorDepartment(professor.getProfessorDepartment());
        if (professor.getStudents() != null) {
            existing.setStudents(resolveStudents(professor.getStudents()));
        }
        if (professor.getBooks() != null) {
            existing.setBooks(resolveBooks(professor.getBooks()));
        }
        return professorRepository.save(existing);
    }

    @Transactional
    @CacheEvict(cacheNames = {Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS}, allEntries = true)
    public Professor deleteProfessor(long professorId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor not found with id: " + professorId));
        professorRepository.delete(professor);
        return professor;
    }

    private void attachExistingRecords(Professor professor) {
        if (professor.getStudents() != null) {
            professor.setStudents(resolveStudents(professor.getStudents()));
        }
        if (professor.getBooks() != null) {
            professor.setBooks(resolveBooks(professor.getBooks()));
        }
    }

    private List<Student> resolveStudents(List<Student> students) {
        List<Student> resolved = new ArrayList<>(students.size());
        for (Student student : students) {
            resolved.add(studentRepository.findById(student.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Student not found with id: " + student.getStudentId())));
        }
        return resolved;
    }

    private List<Book> resolveBooks(List<Book> books) {
        List<Book> resolved = new ArrayList<>(books.size());
        for (Book book : books) {
            resolved.add(bookRepository.findById(book.getBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + book.getBookId())));
        }
        return resolved;
    }
}
