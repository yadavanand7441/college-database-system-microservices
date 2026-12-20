package com.microservices.professor.rest.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.professor.rest.dao.BookDao;
import com.microservices.professor.rest.dao.StudentDao;
import com.microservices.professor.rest.logging.AppLogger;
import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.util.Constants;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProfessorConsumer {

    private final ObjectMapper objectMapper;
    private final StudentDao studentDao;
    private final BookDao bookDao;

    public ProfessorConsumer(ObjectMapper objectMapper,
                             StudentDao studentDao,
                             BookDao bookDao) {
        this.objectMapper = objectMapper;
        this.studentDao = studentDao;
        this.bookDao = bookDao;
    }

    @KafkaListener(topics = Constants.STUDENT_SERVICE_KAFKA_TOPICS,
            groupId = Constants.PROFESSOR_CONSUMER_GROUP)
    @Transactional
    public void consumeStudentEvent(String message) throws Exception {
        JsonNode event = objectMapper.readTree(message);
        String eventType = event.path("eventType").asText(null);
        JsonNode data = event.get("data");
        if (eventType == null || data == null || data.isNull()) {
            throw new IllegalArgumentException("Student event must include eventType and data");
        }

        Student student = objectMapper.treeToValue(data, Student.class);
        switch (eventType) {
            case Constants.STUDENT_CREATED, Constants.STUDENT_UPDATED -> saveStudentSnapshot(student);
            case Constants.STUDENT_DELETED -> {
                studentDao.deleteSnapshot(student.getStudentId());
            }
            default -> AppLogger.warn(ProfessorConsumer.class, "Ignoring unknown student event: " + eventType);
        }
    }

    private void saveStudentSnapshot(Student student) {
        List<Book> incomingBooks = student.getStudentBooks();
        Map<String, Book> booksById = new LinkedHashMap<>();
        if (incomingBooks != null) {
            for (Book book : incomingBooks) {
                if (book.getBookId() != null) {
                    booksById.put(book.getBookId(), book);
                }
            }
        }

        List<Book> savedBooks = bookDao.saveSnapshots(new ArrayList<>(booksById.values()));
        student.setStudentBooks(savedBooks);
        studentDao.saveSnapshot(student);
        AppLogger.info(ProfessorConsumer.class,
                "Saved student and book snapshots from student event: " + student.getStudentId());
    }
}
