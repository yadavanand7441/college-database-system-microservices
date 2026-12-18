package com.microservices.student.rest.util;

public class Constants {

    public static final String CACHE_STUDENT_SINGLE_RECORD = "CACHE_STUDENT_SINGLE_RECORD";
    public static final String CACHE_ALL_STUDENT_RECORDS = "CACHE_ALL_STUDENT_RECORDS";

    // cache constants for books
    public static final String SINGLE_CACHE_BOOK_RECORD = "SINGLE_CACHE_BOOK_RECORD";
    public static final String ALL_CACHE_BOOK_RECORDS = "CACHE_ALL_BOOK_RECORDS";

    // kafka-constants
    public static final String BOOK_SERVICE_KAFKA_TOPICS = "book-service";
    public static final String BOOK_CREATED = "BOOK_CREATED";
    public static final String BOOK_UPDATED = "BOOK_UPDATED";
    public static final String BOOK_DELETED = "BOOK_DELETED";
    public static final String BOOK_CONSUMER_GROUP = "book-consumer-group";

    public static final String STUDENT_CONSUMER_GROUP = "student-consumer-group";
    public static final String STUDENT_CREATED = "STUDENT_CREATED";
    public static final String STUDENT_UPDATED = "STUDENT_UPDATED";
    public static final String STUDENT_DELETED = "STUDENT_DELETED";
    public static final String STUDENT_SERVICE_KAFKA_TOPICS = "student-service";


}
