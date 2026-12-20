package com.microservices.professor.rest.dao;

import com.microservices.professor.rest.exception.ResourceNotFoundException;
import com.microservices.professor.rest.logging.AppLogger;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.repositories.StudentRepository;
import com.microservices.professor.rest.util.Constants;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentDao {

    private final StudentRepository studentRepository;

    public StudentDao(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.STUDENT_SINGLE_RECORD, key = "#studentId", unless = "#result == null")
    public Student getStudentById(long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = Constants.ALL_STUDENT_RECORDS, key = "'all'", unless = "#result == null")
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional
    @CacheEvict(cacheNames = {
            Constants.STUDENT_SINGLE_RECORD, Constants.ALL_STUDENT_RECORDS,
            Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS
    }, allEntries = true)
    public Student saveSnapshot(Student student) {
        AppLogger.info(StudentDao.class, "Saving student snapshot from Kafka event: " + student.getStudentId());
        return studentRepository.save(student);
    }

    @Transactional
    @CacheEvict(cacheNames = {
            Constants.STUDENT_SINGLE_RECORD, Constants.ALL_STUDENT_RECORDS,
            Constants.PROFESSOR_SINGLE_RECORD, Constants.ALL_PROFESSOR_RECORDS
    }, allEntries = true)
    public void deleteSnapshot(long studentId) {
        studentRepository.unlinkFromProfessors(studentId);
        studentRepository.deleteById(studentId);
        AppLogger.info(StudentDao.class, "Deleted student snapshot from professor database: " + studentId);
    }
}
