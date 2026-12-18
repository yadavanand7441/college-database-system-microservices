package com.microservices.book.rest.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.book.rest.logging.AppLogger;
import com.microservices.book.rest.model.Book;
import com.microservices.book.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class BookProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public BookProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }


    public void sendBookEvent(String eventType, Book book) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("eventId", UUID.randomUUID().toString());
            event.put("eventTimeStamp", Instant.now().toString());
            event.put("data", book);

            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(Constants.BOOK_SERVICE_KAFKA_TOPICS, book.getBookId(), message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            AppLogger.error(BookProducer.class, "failed to send " + eventType + " for bookId: " + book.getBookId(), ex);
                        } else {
                            AppLogger.info(BookProducer.class, "sent " + eventType + " for bookId: " + book.getBookId()
                                    + " partition: " + result.getRecordMetadata().partition()
                                    + " offset: " + result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize book event:  ", e);
        }


    }

}
