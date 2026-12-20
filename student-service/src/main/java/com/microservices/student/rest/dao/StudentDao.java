package com.microservices.student.rest.dao;

import com.microservices.student.rest.eception.ResourceNotFoundException;
import com.microservices.student.rest.logging.AppLogger;
import com.microservices.student.rest.model.Student;
import com.microservices.student.rest.repositories.StudentRepository;
import com.microservices.student.rest.util.Constants;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentDao {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentDao(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Cacheable(cacheNames = Constants.CACHE_STUDENT_SINGLE_RECORD, key = "#studentId", unless = "#result ==null")
    public Student getStudentById(long studentId) {
        AppLogger.info(StudentDao.class, "DATABASE HIT: Getting student data from database");
        Student studentRecordById = studentRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        AppLogger.debug(StudentDao.class, "studentRecordById: " + studentRecordById);
        return studentRecordById;
    }

    @Cacheable(cacheNames = Constants.CACHE_ALL_STUDENT_RECORDS, key = "", unless = "#result == null")
    public List<Student> getListOfStudentRecords() {
        AppLogger.info(StudentDao.class, "DATABASE HIT: Getting list of student records from database");
        List<Student> allStudentRecords = studentRepository.findAll();
        if (allStudentRecords.isEmpty()) {
            AppLogger.warn(StudentDao.class, "No student records found in DB");
        }
        AppLogger.info(StudentDao.class, "allStudentRecords found: ");
        return allStudentRecords;
    }

    @CacheEvict(cacheNames = Constants.CACHE_STUDENT_SINGLE_RECORD, allEntries = true)
    public Student addSingleStudentRecord(Student student) {
        AppLogger.info(StudentDao.class, "DATABASE HIT: adding single student record and evicting cache");
        Student savedStudent = studentRepository.save(student);
        AppLogger.debug(StudentDao.class, "Student saved successfully. Evicting cache.");
        return savedStudent;
    }

    @CacheEvict(cacheNames = Constants.CACHE_STUDENT_SINGLE_RECORD, key = "#studentId")
    @Transactional
    public Student deleteSingleStudentRecord(long studentId) {
        AppLogger.info(StudentDao.class, "DATABASE HIT: deleting student record with id: " + studentId);
        Student studentById = studentRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Hibernate.initialize(studentById.getStudentBooks());
        studentRepository.delete(studentById);
        AppLogger.debug(StudentDao.class, "Student record deleted successfully. Cache evicted for id: " + studentId);
        return studentById;
    }

    @CachePut(cacheNames = Constants.CACHE_STUDENT_SINGLE_RECORD, key = "#studentId")
    @Transactional
    public Student updateStudentRecord(long studentId, Student student) {
        AppLogger.info(StudentDao.class, "DATABASE HIT: Updating student record");
        Student existingStudent = studentRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Hibernate.initialize(existingStudent.getStudentBooks());
        if (student.getAge() != null) {
            existingStudent.setAge(student.getAge());
        }
        existingStudent.setStudentSection(student.getStudentSection());
        existingStudent.setStudentMarks(student.getStudentMarks());
        Student updatedStudent = studentRepository.save(existingStudent);
        AppLogger.debug(StudentDao.class, "Student record updated successfully. Cache evicted for id: " + studentId);
        return updatedStudent;
    }

    @CacheEvict(cacheNames = Constants.CACHE_ALL_STUDENT_RECORDS, allEntries = true)
    public List<Student> addListOfStudent(List<Student> studentList) {
        AppLogger.info(StudentDao.class, "DATABASE HIT: adding list of student record and evicting cache");
        List<Student> savedListOfStudentRecords = studentRepository.saveAll(studentList);
        AppLogger.debug(StudentDao.class, "List of student record added successfully. Cache evicted");
        return savedListOfStudentRecords;
    }

}
