package com.microservices.student.rest.controller;

import com.microservices.student.rest.logging.AppLogger;
import com.microservices.student.rest.model.Student;
import com.microservices.student.rest.service.IStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final IStudentService iStudentService;

    @Autowired
    public StudentController(IStudentService iStudentService) {
        this.iStudentService = iStudentService;
    }

    @PostMapping("/save")
    public ResponseEntity<Student> addStudentData(@RequestBody Student student) {
        AppLogger.info(StudentController.class, "Request received to add student: ");
        Student addStudentRecord = iStudentService.addStudentRecord(student);
        AppLogger.debug(StudentController.class, "Saved student details: ");
        return ResponseEntity.ok(addStudentRecord);
    }

    @GetMapping("/getStudentById/{id}")
    public ResponseEntity<?> getStudentRecordById(@PathVariable("id") Long studentId) {
        AppLogger.info(StudentController.class, "Fetching student record with id: " + studentId);
        try {
            Student studentById = iStudentService.getStudentById(studentId);
            return ResponseEntity.ok(studentById);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student record not found with given id: " + studentId);
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable("id") long studentId, @RequestBody Student student) {
        AppLogger.info(StudentController.class, "Updating student with id: " + studentId);
        Student updatedStudent = iStudentService.updateStudentRecord(studentId, student);
        AppLogger.debug(StudentController.class, "Updated student details: ");
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{delete}")
    public ResponseEntity<Student> deleteStudentRecordById(@PathVariable("delete") long studentId) {
        AppLogger.info(StudentController.class, "Deleting student with id: " + studentId);
        Student deletedStudent = iStudentService.deleteStudentRecordById(studentId);
        if (deletedStudent == null) {
            AppLogger.warn(StudentController.class, "No student found to delete with id: " + studentId);
        } else {
            AppLogger.debug(StudentController.class, "Deleted student details: ");
        }
        return ResponseEntity.ok(deletedStudent);
    }

    @PostMapping("/saveList")
    public ResponseEntity<List<Student>> addListOfStudentRecords(@RequestBody List<Student> studentList) {
        AppLogger.info(StudentController.class, "Request received to add list of students, count: " + studentList.size());
        List<Student> addedListOfStudent = iStudentService.addListOfStudent(studentList);
        AppLogger.debug(StudentController.class, "Saved student list: ");
        return ResponseEntity.ok(addedListOfStudent);
    }

    @GetMapping("/all_records")
    public ResponseEntity<List<Student>> getAllStudentRecords() {
        AppLogger.info(StudentController.class, "Fetching all student records");
        List<Student> allStudentRecord = iStudentService.getAllStudentRecord();
        if (allStudentRecord.isEmpty()) {
            AppLogger.warn(StudentController.class, "No student records found in DB");
        } else {
            AppLogger.debug(StudentController.class, "Fetched " + allStudentRecord.size() + " student records");
        }
        return ResponseEntity.ok(allStudentRecord);
    }
}
