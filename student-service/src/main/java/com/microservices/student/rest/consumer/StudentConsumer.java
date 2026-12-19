package com.microservices.student.rest.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.student.rest.logging.AppLogger;
import com.microservices.student.rest.model.Book;
import com.microservices.student.rest.repositories.BookRepository;
import com.microservices.student.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class StudentConsumer {

    private final ObjectMapper objectMapper;
    private final BookRepository bookRepository;

    @Autowired
    public StudentConsumer(ObjectMapper objectMapper, BookRepository bookRepository) {
        this.objectMapper = objectMapper;
        this.bookRepository = bookRepository;
    }

    @KafkaListener(topics = Constants.BOOK_SERVICE_KAFKA_TOPICS, groupId = Constants.STUDENT_CONSUMER_GROUP)
    @Transactional
    public void consumeBookEvent(String message) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(message);
        String eventType = root.get("eventType").asText();
        Book book = objectMapper.treeToValue(root.get("data"), Book.class);

        switch (eventType) {
            case "BOOK_CREATED", "BOOK_UPDATED" -> {
                bookRepository.save(book);
                AppLogger.info(StudentConsumer.class, "book saved in student database book table: " + book.getBookId());
            }
            case "BOOK_DELETED" -> {
                bookRepository.deleteStudentLinksByBookId(book.getBookId());
                bookRepository.deleteById(book.getBookId());
                AppLogger.info(StudentConsumer.class, "book deleted from student database book table: " + book.getBookId());
            }
            default -> AppLogger.info(StudentConsumer.class, "unknown event type: " + eventType);
        }
    }
}
