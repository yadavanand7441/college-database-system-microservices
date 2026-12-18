package com.microservices.book.rest.topic;

import com.microservices.book.rest.util.Constants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class BookTopics {

    @Bean
    public NewTopic createTopicForBookServices() {
        return TopicBuilder.name(Constants.BOOK_SERVICE_KAFKA_TOPICS).partitions(3).replicas(1).build();
    }
}
