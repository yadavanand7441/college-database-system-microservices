package com.microservices.student.rest.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.student.rest.logging.AppLogger;
import com.microservices.student.rest.model.Student;
import com.microservices.student.rest.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class StudentProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public StudentProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendStudentEvent(String eventType, Student student) {
        try {
            Map<String, Object> headers = new HashMap<>();
            headers.put("eventType", eventType);
            headers.put("eventId", UUID.randomUUID().toString());
            headers.put("timestamp", Instant.now().toString());
            headers.put("data", student);

            String message = objectMapper.writeValueAsString(eventType);
            kafkaTemplate.send(Constants.STUDENT_SERVICE_KAFKA_TOPICS, student.getStudentId() + message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            AppLogger.error(StudentProducer.class, "failed to send " + eventType + " for bookId: " + student.getStudentId(), ex);
                        } else {
                            AppLogger.info(StudentProducer.class, "sent " + eventType + " for bookId: " + student.getStudentId()
                                    + " partition: " + result.getRecordMetadata().partition()
                                    + " offset: " + result.getRecordMetadata().offset());
                        }
                    });

        } catch (Exception e) {
            throw new RuntimeException("failed to serialize the student event: ", e);
        }
    }
}
