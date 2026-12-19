package com.microservices.student.rest.service.impl;

import com.microservices.student.rest.dao.StudentDao;
import com.microservices.student.rest.eception.ResourceNotFoundException;
import com.microservices.student.rest.logging.AppLogger;
import com.microservices.student.rest.model.Student;
import com.microservices.student.rest.producer.StudentProducer;
import com.microservices.student.rest.service.IStudentService;
import com.microservices.student.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class StudentServiceImpl implements IStudentService {

    private final StudentDao studentDao;
    private final StudentProducer studentProducer;

    @Autowired
    public StudentServiceImpl(StudentDao studentDao, StudentProducer studentProducer) {
        this.studentDao = studentDao;
        this.studentProducer = studentProducer;
    }


    @Override
    public Student addStudentRecord(Student student) {
        AppLogger.info(StudentServiceImpl.class, "adding single student record ");
        try {
            LocalDate dob = student.getStudentDateOfBirth();
            int age = Period.between(dob, LocalDate.now()).getYears();
            student.setAge(age);
            Student savedStudent = studentDao.addSingleStudentRecord(student);
            savedStudent.setStudentDateOfBirth(dob);

            // Publish message to Kafka
            studentProducer.sendStudentEvent(Constants.STUDENT_CREATED, savedStudent);
            return savedStudent;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while adding student ", e);
            throw new ResourceNotFoundException("exception occurred while adding student record");
        }
    }

    @Override
    public Student getStudentById(long studentId) {
        AppLogger.info(StudentServiceImpl.class, "Fetching student with id: " + studentId);
        try {
            Student studentById = studentDao.getStudentById(studentId);
            int age = studentById.getAge();
            LocalDate dob = LocalDate.now().minusYears(age);
            studentById.setStudentDateOfBirth(dob);
            return studentById;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while fetching student with id", e);
            throw new ResourceNotFoundException("student record not found with given id: " + studentId);
        }
    }

    @Override
    public Student updateStudentRecord(long studentId, Student student) {
        AppLogger.info(StudentServiceImpl.class, "Updating student with id " + studentId);
        try {
            LocalDate dob = student.getStudentDateOfBirth();
            if (dob != null) {
                student.setAge(Period.between(dob, LocalDate.now()).getYears());
            }

            Student updatedStudent = studentDao.updateStudentRecord(studentId, student);
            if (dob != null) {
                updatedStudent.setStudentDateOfBirth(dob);
            } else if (updatedStudent.getAge() != null) {
                updatedStudent.setStudentDateOfBirth(LocalDate.now().minusYears(updatedStudent.getAge()));
            }

            // kafka event update
            studentProducer.sendStudentEvent(Constants.STUDENT_UPDATED, updatedStudent);
            return updatedStudent;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while updating student with id ", e);
            throw new ResourceNotFoundException("exception occurred while updating student record with id: " + studentId);
        }

    }

    @Override
    public Student deleteStudentRecordById(long studentId) {
        AppLogger.info(StudentServiceImpl.class, "Deleting student with id " + studentId);
        try {
            Student deletedStudent = studentDao.deleteSingleStudentRecord(studentId);
            int age = deletedStudent.getAge();
            LocalDate dob = LocalDate.now().minusYears(age);
            deletedStudent.setStudentDateOfBirth(dob);

            studentProducer.sendStudentEvent(Constants.STUDENT_DELETED, deletedStudent);
            return deletedStudent;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while deleting student with id: " + studentId, e);
            throw new ResourceNotFoundException("Student not found for delete with id: " + studentId);
        }
    }

    @Override
    public List<Student> getAllStudentRecord() {
        AppLogger.info(StudentServiceImpl.class, "Fetching all student records");
        try {
            List<Student> allStudentRecords = studentDao.getListOfStudentRecords();
            for (Student s : allStudentRecords) {
                LocalDate dob = LocalDate.now().minusYears(s.getAge());
                s.setStudentDateOfBirth(dob);
            }
            return allStudentRecords;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while fetching all student records", e);
            throw new ResourceNotFoundException("exception occurred while fetching list of student record");
        }
    }

    @Override
    public List<Student> addListOfStudent(List<Student> studentList) {
        AppLogger.info(StudentServiceImpl.class, "Adding list of students, record: " + studentList.size());
        try {
            for (Student student : studentList) {
                LocalDate dob = student.getStudentDateOfBirth();
                int age = Period.between(dob, LocalDate.now()).getYears();
                student.setAge(age);
            }
            List<Student> savedListOfStudentRecords = studentDao.addListOfStudent(studentList);
            for (int i = 0; i < savedListOfStudentRecords.size(); i++) {
                savedListOfStudentRecords.get(i).setStudentDateOfBirth(studentList.get(i).getStudentDateOfBirth());
            }

            savedListOfStudentRecords.forEach(record -> studentProducer.sendStudentEvent(Constants.STUDENT_CREATED, record));
            return savedListOfStudentRecords;
        } catch (Exception e) {
            AppLogger.error(StudentServiceImpl.class, "Error while saving list of students", e);
            throw new ResourceNotFoundException("exception occurred while adding lis of student record");
        }
    }
}
