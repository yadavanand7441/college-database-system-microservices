package com.microservices.student.rest.service;

import com.microservices.student.rest.model.Student;

import java.util.List;

public interface IStudentService {

    public Student addStudentRecord(Student student);

    Student getStudentById(long studentId);

    Student updateStudentRecord(long studentId, Student student);

    Student deleteStudentRecordById(long studentId);

    List<Student> getAllStudentRecord();

    List<Student> addListOfStudent(List<Student> studentList);
}
