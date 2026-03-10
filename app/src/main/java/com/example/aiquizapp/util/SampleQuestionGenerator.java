package com.example.aiquizapp.util;

import com.example.aiquizapp.data.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generates sample quiz questions for testing.
 * This is a TEMPORARY placeholder — will be replaced by AI-generated
 * questions in Phase 3 (API integration).
 */
public class SampleQuestionGenerator {

    /**
     * Generate sample questions based on topic and count.
     * In Phase 3, this will be replaced by an AI API call.
     */
    public static List<Question> generate(long quizId, String topic, int count) {
        List<Question> allQuestions = new ArrayList<>();

        // Pool of sample questions across various topics
        allQuestions.add(new Question(quizId, 1,
            "Which layer of the OSI model is responsible for end-to-end communication?",
            "Network Layer", "Transport Layer", "Session Layer", "Data Link Layer",
            "B", "The Transport Layer (Layer 4) provides end-to-end communication between hosts."));

        allQuestions.add(new Question(quizId, 2,
            "What does HTTP stand for?",
            "HyperText Transfer Protocol", "High Transfer Text Protocol",
            "HyperText Transmission Protocol", "Hybrid Text Transfer Protocol",
            "A", "HTTP stands for HyperText Transfer Protocol, used for web communication."));

        allQuestions.add(new Question(quizId, 3,
            "Which data structure uses LIFO (Last In First Out) principle?",
            "Queue", "Stack", "Array", "Linked List",
            "B", "A Stack follows the LIFO principle where the last element added is the first to be removed."));

        allQuestions.add(new Question(quizId, 4,
            "What is the time complexity of binary search?",
            "O(n)", "O(n²)", "O(log n)", "O(1)",
            "C", "Binary search divides the search space in half each time, giving O(log n) complexity."));

        allQuestions.add(new Question(quizId, 5,
            "Which protocol is used for sending emails?",
            "FTP", "HTTP", "SMTP", "SNMP",
            "C", "SMTP (Simple Mail Transfer Protocol) is used for sending emails between servers."));

        allQuestions.add(new Question(quizId, 6,
            "In Object-Oriented Programming, what is encapsulation?",
            "Inheriting properties from parent class",
            "Bundling data and methods that operate on the data",
            "Having multiple forms of a method",
            "Creating objects from classes",
            "B", "Encapsulation is the bundling of data and methods within a single unit (class)."));

        allQuestions.add(new Question(quizId, 7,
            "What is the default port number for HTTPS?",
            "80", "8080", "443", "21",
            "C", "HTTPS uses port 443 by default, while HTTP uses port 80."));

        allQuestions.add(new Question(quizId, 8,
            "Which sorting algorithm has the best average-case time complexity?",
            "Bubble Sort", "Selection Sort", "Merge Sort", "Insertion Sort",
            "C", "Merge Sort has O(n log n) average-case complexity, which is optimal for comparison-based sorting."));

        allQuestions.add(new Question(quizId, 9,
            "What does SQL stand for?",
            "Structured Query Language", "Simple Query Language",
            "Standard Query Logic", "System Query Language",
            "A", "SQL stands for Structured Query Language, used for managing relational databases."));

        allQuestions.add(new Question(quizId, 10,
            "Which of the following is NOT a valid IP address?",
            "192.168.1.1", "256.100.50.0", "10.0.0.1", "172.16.0.1",
            "B", "IP addresses range from 0-255 per octet. 256 is out of range, making it invalid."));

        allQuestions.add(new Question(quizId, 11,
            "What is polymorphism in OOP?",
            "The ability of an object to take many forms",
            "The process of creating new classes",
            "Hiding the internal implementation",
            "Grouping related variables together",
            "A", "Polymorphism allows objects to be treated as instances of their parent class."));

        allQuestions.add(new Question(quizId, 12,
            "What is the primary purpose of DNS?",
            "Encrypt data", "Translate domain names to IP addresses",
            "Transfer files", "Send emails",
            "B", "DNS (Domain Name System) converts human-readable domain names to IP addresses."));

        allQuestions.add(new Question(quizId, 13,
            "Which of these is a NoSQL database?",
            "MySQL", "PostgreSQL", "MongoDB", "Oracle",
            "C", "MongoDB is a NoSQL document database, unlike MySQL, PostgreSQL, and Oracle which are relational."));

        allQuestions.add(new Question(quizId, 14,
            "What does API stand for?",
            "Application Programming Interface", "Advanced Programming Integration",
            "Automated Programming Interface", "Application Process Integration",
            "A", "API stands for Application Programming Interface."));

        allQuestions.add(new Question(quizId, 15,
            "Which Java keyword is used to inherit a class?",
            "implements", "extends", "inherits", "super",
            "B", "The 'extends' keyword is used in Java for class inheritance."));

        // Shuffle and pick the requested count
        Collections.shuffle(allQuestions);
        int actualCount = Math.min(count, allQuestions.size());
        List<Question> selected = new ArrayList<>(allQuestions.subList(0, actualCount));

        // Re-number the questions
        for (int i = 0; i < selected.size(); i++) {
            selected.get(i).setQuestionNumber(i + 1);
        }

        return selected;
    }
}
