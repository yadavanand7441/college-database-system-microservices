package com.microservices.professor.rest.repositories;

import com.microservices.professor.rest.model.Student;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    @Modifying
    @Query(value = "delete from professor_schema.professor_student where student_id = :studentId", nativeQuery = true)
    void unlinkFromProfessors(@Param("studentId") long studentId);
}
