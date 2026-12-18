package com.microservices.student.rest.topic;

import com.microservices.student.rest.util.Constants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class StudentTopic {

    @Bean
    public NewTopic createTopicForStudentServices() {
        NewTopic studentTopicName = TopicBuilder.name(Constants.STUDENT_SERVICE_KAFKA_TOPICS).partitions(2).replicas(1).build();
        return studentTopicName;
    }
}
