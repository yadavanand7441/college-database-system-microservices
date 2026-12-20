package com.microservices.professor.rest.service.impl;

import com.microservices.professor.rest.dao.BookDao;
import com.microservices.professor.rest.dao.ProfessorDao;
import com.microservices.professor.rest.dao.StudentDao;
import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Professor;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.service.IProfessorService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorServiceImpl implements IProfessorService {

    private final ProfessorDao professorDao;
    private final StudentDao studentDao;
    private final BookDao bookDao;

    public ProfessorServiceImpl(ProfessorDao professorDao, StudentDao studentDao, BookDao bookDao) {
        this.professorDao = professorDao;
        this.studentDao = studentDao;
        this.bookDao = bookDao;
    }

    @Override
    public Professor addProfessor(Professor professor) {
        return professorDao.addProfessor(professor);
    }

    @Override
    public Professor getProfessorById(long professorId) {
        return professorDao.getProfessorById(professorId);
    }

    @Override
    public List<Professor> getAllProfessors() {
        return professorDao.getAllProfessors();
    }

    @Override
    public Professor updateProfessor(long professorId, Professor professor) {
        return professorDao.updateProfessor(professorId, professor);
    }

    @Override
    public Professor deleteProfessor(long professorId) {
        return professorDao.deleteProfessor(professorId);
    }

    @Override
    public Student getStudentById(long studentId) {
        return studentDao.getStudentById(studentId);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentDao.getAllStudents();
    }

    @Override
    public Book getBookById(String bookId) {
        return bookDao.getBookById(bookId);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookDao.getAllBooks();
    }
}
