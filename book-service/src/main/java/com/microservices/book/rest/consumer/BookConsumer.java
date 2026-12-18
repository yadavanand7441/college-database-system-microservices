package com.microservices.book.rest.consumer;

import com.microservices.book.rest.logging.AppLogger;
import com.microservices.book.rest.util.Constants;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BookConsumer {

    @KafkaListener(topics = Constants.BOOK_SERVICE_KAFKA_TOPICS, groupId = Constants.BOOK_CONSUMER_GROUP)
    public void consumeBookEvent(String message) {
        AppLogger.info(BookConsumer.class, "book record subscribed: " + message);
    }
}
