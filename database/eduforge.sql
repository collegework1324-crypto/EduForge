-- EduForge Database Schema & Seed Data Initialization
-- Database: eduforge

CREATE DATABASE IF NOT EXISTS eduforge DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eduforge;

-- Drop existing tables in reverse dependency order
DROP TABLE IF EXISTS activity_logs;
DROP TABLE IF EXISTS user_streaks;
DROP TABLE IF EXISTS student_badges;
DROP TABLE IF EXISTS badges;
DROP TABLE IF EXISTS student_subject_progress;
DROP TABLE IF EXISTS student_topic_progress;
DROP TABLE IF EXISTS practice_attempts;
DROP TABLE IF EXISTS test_answers;
DROP TABLE IF EXISTS test_attempts;
DROP TABLE IF EXISTS test_questions;
DROP TABLE IF EXISTS tests;
DROP TABLE IF EXISTS coding_details;
DROP TABLE IF EXISTS mcq_options;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS important_points;
DROP TABLE IF EXISTS formulas;
DROP TABLE IF EXISTS examples;
DROP TABLE IF EXISTS definitions;
DROP TABLE IF EXISTS learning_content;
DROP TABLE IF EXISTS topics;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS semesters;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS users;

-- 1. Users Table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(64) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    course_id INT NULL,
    semester_id INT NULL,
    xp INT DEFAULT 0,
    level INT DEFAULT 1,
    streak_count INT DEFAULT 0,
    last_active_date DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE'
);

-- 2. Courses Table
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon VARCHAR(50) DEFAULT 'book',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Semesters Table
CREATE TABLE semesters (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    semester_number INT NOT NULL,
    name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    UNIQUE KEY uq_course_sem (course_id, semester_number)
);

-- 4. Subjects Table
CREATE TABLE subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    semester_id INT NOT NULL,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon VARCHAR(50) DEFAULT 'code',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (semester_id) REFERENCES semesters(id) ON DELETE CASCADE
);

-- 5. Topics Table
CREATE TABLE topics (
    id INT AUTO_INCREMENT PRIMARY KEY,
    subject_id INT NOT NULL,
    topic_order INT DEFAULT 1,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

-- 6. Learning Content Table
CREATE TABLE learning_content (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL UNIQUE,
    concept_explanation LONGTEXT NOT NULL,
    simple_explanation LONGTEXT NOT NULL,
    summary TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 7. Definitions Table
CREATE TABLE definitions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL,
    term VARCHAR(150) NOT NULL,
    definition TEXT NOT NULL,
    importance ENUM('HIGH', 'MEDIUM', 'LOW') DEFAULT 'HIGH',
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 8. Examples Table
CREATE TABLE examples (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    code_or_text LONGTEXT NOT NULL,
    explanation TEXT NOT NULL,
    language VARCHAR(30) DEFAULT 'Java',
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 9. Formulas Table
CREATE TABLE formulas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    formula_text TEXT NOT NULL,
    explanation TEXT NOT NULL,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 10. Important Points Table
CREATE TABLE important_points (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL,
    point_text TEXT NOT NULL,
    point_order INT DEFAULT 1,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 11. Questions Table
CREATE TABLE questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic_id INT NOT NULL,
    question_type ENUM('MCQ', 'OUTPUT_PREDICTION', 'DEBUGGING', 'COMPLETE_CODE', 'PROGRAMMING') NOT NULL,
    question_text TEXT NOT NULL,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'EASY',
    code_snippet TEXT,
    explanation TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
);

-- 12. MCQ Options Table
CREATE TABLE mcq_options (
    id INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT NOT NULL,
    option_label VARCHAR(5) NOT NULL,
    option_text TEXT NOT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 13. Coding Details Table
CREATE TABLE coding_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT NOT NULL UNIQUE,
    problem_statement LONGTEXT NOT NULL,
    input_format TEXT,
    output_format TEXT,
    sample_input TEXT,
    sample_output TEXT,
    reference_solution LONGTEXT NOT NULL,
    language VARCHAR(30) DEFAULT 'Java',
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 14. Tests Table
CREATE TABLE tests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    subject_id INT NOT NULL,
    topic_id INT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    test_type ENUM('TOPIC_TEST', 'SUBJECT_TEST') NOT NULL,
    time_limit_minutes INT DEFAULT 15,
    total_questions INT DEFAULT 5,
    passing_score INT DEFAULT 60,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE SET NULL
);

-- 15. Test Questions Bridge Table
CREATE TABLE test_questions (
    test_id INT NOT NULL,
    question_id INT NOT NULL,
    question_order INT DEFAULT 1,
    PRIMARY KEY (test_id, question_id),
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 16. Test Attempts Table
CREATE TABLE test_attempts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    test_id INT NOT NULL,
    total_questions INT NOT NULL,
    correct_count INT NOT NULL,
    incorrect_count INT NOT NULL,
    score INT NOT NULL,
    percentage DOUBLE NOT NULL,
    accuracy DOUBLE NOT NULL,
    time_taken_seconds INT DEFAULT 0,
    status ENUM('COMPLETED', 'IN_PROGRESS') DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE
);

-- 17. Test Answers Table
CREATE TABLE test_answers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    attempt_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_option_id INT NULL,
    user_answer TEXT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    score_earned INT DEFAULT 0,
    FOREIGN KEY (attempt_id) REFERENCES test_attempts(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 18. Practice Attempts Table
CREATE TABLE practice_attempts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_option_id INT NULL,
    user_answer TEXT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    xp_earned INT DEFAULT 10,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 19. Student Topic Progress Table
CREATE TABLE student_topic_progress (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    topic_id INT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    questions_attempted INT DEFAULT 0,
    correct_count INT DEFAULT 0,
    accuracy DOUBLE DEFAULT 0.0,
    status ENUM('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED') DEFAULT 'NOT_STARTED',
    last_accessed TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_topic (user_id, topic_id)
);

-- 20. Student Subject Progress Table
CREATE TABLE student_subject_progress (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    subject_id INT NOT NULL,
    progress_percentage DOUBLE DEFAULT 0.0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_subject (user_id, subject_id)
);

-- 21. Badges Table
CREATE TABLE badges (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    icon VARCHAR(50) DEFAULT 'award',
    xp_threshold INT DEFAULT 0,
    condition_type VARCHAR(50) DEFAULT 'GENERAL'
);

-- 22. Student Badges Table
CREATE TABLE student_badges (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    badge_id INT NOT NULL,
    awarded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_badge (user_id, badge_id)
);

-- 23. User Streaks Table
CREATE TABLE user_streaks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    current_streak INT DEFAULT 1,
    longest_streak INT DEFAULT 1,
    last_activity_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 24. Activity Logs Table
CREATE TABLE activity_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    activity_type ENUM('LEARN', 'PRACTICE', 'TEST', 'LOGIN') NOT NULL,
    activity_description VARCHAR(255) NOT NULL,
    xp_gained INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- INDEXES for Performance
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_subject_semester ON subjects(semester_id);
CREATE INDEX idx_topic_subject ON topics(subject_id);
CREATE INDEX idx_question_topic ON questions(topic_id);
CREATE INDEX idx_practice_user ON practice_attempts(user_id);
CREATE INDEX idx_test_attempt_user ON test_attempts(user_id);

-- =================================================================================
-- SEED DATA INSERTION
-- =================================================================================

-- Insert Courses
INSERT INTO courses (id, code, name, description, icon) VALUES
(1, 'BTECH', 'B.Tech Computer Science & Engineering', 'Bachelor of Technology in Computer Science & Engineering', 'laptop'),
(2, 'BCA', 'Bachelor of Computer Applications', '3-Year Undergraduate Program in Computer Applications', 'code'),
(3, 'BSCCS', 'B.Sc Computer Science / IT', 'Undergraduate Degree program focusing on Core Computer Science', 'terminal'),
(4, 'MCA', 'Master of Computer Applications', '2-Year Postgraduate Program for Advanced Software Engineering', 'cpu'),
(5, 'MSCCS', 'M.Sc Computer Science / IT', 'Postgraduate Degree with Research & High-Level Software Topics', 'database');

-- Insert Semesters for B.Tech
INSERT INTO semesters (id, course_id, semester_number, name) VALUES
(1, 1, 1, 'Semester 1'),
(2, 1, 2, 'Semester 2'),
(3, 1, 3, 'Semester 3'),
(4, 1, 4, 'Semester 4'),
(5, 2, 1, 'Semester 1 (BCA)'),
(6, 2, 2, 'Semester 2 (BCA)');

-- Insert Subjects
INSERT INTO subjects (id, semester_id, code, name, description, icon) VALUES
(1, 2, 'CS201', 'Data Structures & Algorithms', 'Fundamental concepts of linear and non-linear data structures, trees, graphs, and algorithm design.', 'layers'),
(2, 2, 'CS202', 'Programming in Java', 'Object-oriented programming principles, exception handling, streams, and collection framework in Java.', 'code'),
(3, 3, 'CS301', 'Database Management Systems', 'Relational database model, SQL queries, normalization, ACID properties, and transaction management.', 'database'),
(4, 3, 'CS302', 'Operating Systems', 'Process management, synchronization, memory management, virtual memory, and file systems.', 'cpu'),
(5, 1, 'MA101', 'Engineering Mathematics', 'Discrete structures, probability, linear algebra, and logic for computer engineering.', 'calculator');

-- Insert Seed Users (PBKDF2WithHmacSHA256, Salt: 1234567890abcdef1234567890abcdef)
-- Passwords: admin -> admin123, student -> student123
INSERT INTO users (id, name, email, password_hash, salt, role, course_id, semester_id, xp, level, streak_count, last_active_date) VALUES
(1, 'EduForge Admin', 'admin@eduforge.com', 'df309ab76044fa3438df7a3dac90c4bbf1a541731b23ccd09e47cb6d3b84dc2b', '1234567890abcdef1234567890abcdef', 'ADMIN', NULL, NULL, 1000, 10, 5, CURDATE()),
(2, 'Atharva Student', 'student@eduforge.com', '76d7492a0e6c3d9c1f4dd80c0ed9b393cc6fcb672c0f098f5ffdecd99527944d', '1234567890abcdef1234567890abcdef', 'STUDENT', 1, 2, 240, 3, 3, CURDATE());

-- Insert Topics for Subject 1 (Data Structures)
INSERT INTO topics (id, subject_id, topic_order, title, description) VALUES
(1, 1, 1, 'Arrays & Dynamic Arrays', 'Linear collection of elements stored at contiguous memory locations with fast index access.'),
(2, 1, 2, 'Singly & Doubly Linked Lists', 'Dynamic data structure consisting of nodes where each node contains data and references to next/previous nodes.'),
(3, 1, 3, 'Stacks & Queues', 'LIFO and FIFO linear data structures used in function call management and request scheduling.'),
(4, 1, 4, 'Binary Search Trees (BST)', 'Hierarchical tree structure maintaining sorted order allowing logarithmic search, insertion, and deletion.');

-- Insert Topics for Subject 2 (Java Programming)
INSERT INTO topics (id, subject_id, topic_order, title, description) VALUES
(5, 2, 1, 'Object-Oriented Programming (OOP)', 'Core pillars of OOP in Java: Encapsulation, Inheritance, Polymorphism, and Abstraction.'),
(6, 2, 2, 'Exception Handling & Robustness', 'Handling runtime errors safely using try, catch, finally, throw, and custom exception classes.'),
(7, 2, 3, 'Java Collections Framework', 'Standardized collection utilities including ArrayList, LinkedList, HashMap, HashSet, and TreeMaps.');

-- Insert Topics for Subject 3 (DBMS)
INSERT INTO topics (id, subject_id, topic_order, title, description) VALUES
(8, 3, 1, 'Relational Model & SQL Fundamentals', 'Understanding tables, primary keys, foreign keys, and writing SELECT, JOIN, GROUP BY queries.'),
(9, 3, 2, 'Database Normalization (1NF to 3NF & BCNF)', 'Decomposing tables to eliminate redundancy and update anomalies while preserving functional dependencies.'),
(10, 3, 3, 'ACID Properties & Transactions', 'Ensuring Atomicity, Consistency, Isolation, and Durability in multi-user concurrent database environments.');

-- Insert Learning Content
INSERT INTO learning_content (id, topic_id, concept_explanation, simple_explanation, summary) VALUES
(1, 2, 
'A Linked List is a linear data structure where elements are stored in nodes. Each node contains two components: a data payload and a reference pointer to the next node in sequence. Unlike arrays, nodes are allocated dynamically in heap memory and do not require contiguous physical memory location.

Singly Linked Lists allow unidirectional traversal from head to tail. Doubly Linked Lists contain pointers to both the next node and the previous node, enabling bidirectional navigation at the expense of an extra pointer memory overhead.',

'Think of a Linked List like a Treasure Hunt! Each clue (node) gives you a prize (data) and a map direction pointing to where the next clue is located. You don\'t need all clues stored in one box (contiguous memory) — they can be scattered anywhere in the house, as long as each clue holds the secret address of the next clue.',

'• Nodes consist of Data and Pointer references.\n• Insertion/Deletion at head is O(1) time complexity.\n• Dynamic memory allocation without fixed size limitations.\n• Sequential access required — random access O(N).'),

(2, 5,
'Object-Oriented Programming (OOP) is a design paradigm organized around objects containing fields (attributes) and methods (behaviors). Java enforces OOP principles through four fundamental pillars:
1. Encapsulation: Restricting direct access to state by bundling data and methods inside class boundaries with private access modifiers and getters/setters.
2. Inheritance: Mechanism where a child class acquires attributes and behavior from a parent class via the extends keyword.
3. Polymorphism: Ability of an object to take on multiple forms through Method Overriding (runtime) and Method Overloading (compile-time).
4. Abstraction: Hiding internal implementation details using Interfaces and Abstract Classes while exposing only essential interfaces.',

'Imagine driving a modern car! You push the accelerator pedal to speed up and turn the steering wheel to navigate. You don\'t need to understand how fuel combustion or electrical sensors work under the hood. The pedal is the clean Abstract interface, the car engine is Encapsulated inside the hood, and sports cars vs trucks Inherit base vehicle features!',

'• Encapsulation protects private data integrity.\n• Inheritance fosters code reusability across class hierarchies.\n• Polymorphism enables flexible method invocation at runtime.\n• Abstraction exposes functionality while concealing implementation complexities.'),

(3, 9,
'Normalization is a systematic database design approach aimed at decomposing large, redundant tables into smaller, well-structured relations. It minimizes data redundancy and prevents update, insertion, and deletion anomalies.

The standard normal forms are:
• First Normal Form (1NF): Eliminates repeating groups; enforces atomic values in every cell and unique column names.
• Second Normal Form (2NF): Must be in 1NF and eliminate partial functional dependencies where non-key attributes depend on a subset of a composite candidate key.
• Third Normal Form (3NF): Must be in 2NF and eliminate transitive dependencies where non-prime attributes depend on other non-prime attributes.
• Boyce-Codd Normal Form (BCNF): A stricter version of 3NF where for every functional dependency X -> Y, X must be a super key.',

'Imagine organizing a messy school file cabinet! Instead of creating one gigantic spreadsheet where a student\'s address and teacher\'s phone number are typed 500 times for every subject taken, you split the file into 3 neat folders: Students, Subjects, and Enrollments. If a student changes their phone number, you only update it once in the Student folder instead of 500 places!',

'• 1NF ensures all attribute values are atomic (indivisible).\n• 2NF removes partial key dependencies in composite key tables.\n• 3NF eliminates transitive dependencies (A -> B -> C).\n• Prevents Insertion, Deletion, and Modification anomalies.');

-- Insert Definitions
INSERT INTO definitions (topic_id, term, definition, importance) VALUES
(2, 'Node', 'The fundamental unit of a linked list containing data and pointer references.', 'HIGH'),
(2, 'Head Pointer', 'A reference variable pointing to the first node of a linked list.', 'HIGH'),
(2, 'Doubly Linked List', 'A linked list variant where nodes maintain pointers to both next and previous nodes.', 'MEDIUM'),
(5, 'Encapsulation', 'Bundling data and methods together while restricting direct external access via access modifiers.', 'HIGH'),
(5, 'Polymorphism', 'The capability of a method or object to perform different behaviors based on runtime object type.', 'HIGH'),
(9, '1NF (First Normal Form)', 'Database state where every column contains single, atomic values and no repeating groups exist.', 'HIGH'),
(9, 'Transitive Dependency', 'A functional dependency X -> Z derived from X -> Y and Y -> Z where Y is not a super key.', 'HIGH');

-- Insert Examples
INSERT INTO examples (topic_id, title, code_or_text, explanation, language) VALUES
(2, 'Singly Linked List Insertion at Head',
'class Node {\n    int data;\n    Node next;\n    Node(int d) { data = d; next = null; }\n}\n\npublic class LinkedList {\n    Node head;\n    public void insertAtHead(int val) {\n        Node newNode = new Node(val);\n        newNode.next = head;\n        head = newNode;\n    }\n}',
'Creates a new node in O(1) time. The new node\'s next pointer is assigned to the current head, and the head pointer is updated to reference the new node.', 'Java'),

(5, 'Polymorphism via Method Overriding',
'class Animal {\n    void makeSound() { System.out.println("Animal sound"); }\n}\nclass Dog extends Animal {\n    @Override\n    void makeSound() { System.out.println("Woof! Woof!"); }\n}\n\npublic class Test {\n    public static void main(String[] args) {\n        Animal myPet = new Dog();\n        myPet.makeSound(); // Outputs: Woof! Woof!\n    }\n}',
'The runtime virtual machine evaluates the actual instance type (Dog) rather than the reference type (Animal) to invoke the overridden method.', 'Java'),

(9, '3NF Normalization SQL Query',
'-- Unnormalized Table: Student (ID, Name, Dept_ID, Dept_Name)\n-- Decomposed into 3NF:\n\nCREATE TABLE Department (\n    dept_id INT PRIMARY KEY,\n    dept_name VARCHAR(100) NOT NULL\n);\n\nCREATE TABLE Student (\n    student_id INT PRIMARY KEY,\n    student_name VARCHAR(100) NOT NULL,\n    dept_id INT,\n    FOREIGN KEY (dept_id) REFERENCES Department(dept_id)\n);',
'Eliminates transitive dependency student_id -> dept_id -> dept_name by separating Department into its own table.', 'SQL');

-- Insert Formulas
INSERT INTO formulas (topic_id, title, formula_text, explanation) VALUES
(1, 'Array Element Memory Location', 'Location(A[i]) = BaseAddress + (i * ElementSize)', 'Calculates exact physical memory address of index i in O(1) time.'),
(2, 'Linked List Search Complexity', 'Time Complexity = O(N), Auxiliary Space = O(1)', 'Sequentially traverses from Head node up to N elements in worst case.'),
(9, 'Functional Dependency Transitivity Rule', 'If X -> Y and Y -> Z, then X -> Z holds true', 'Armstrong\'s Axiom of Transitivity used to evaluate transitive dependencies.');

-- Insert Important Points
INSERT INTO important_points (topic_id, point_text, point_order) VALUES
(2, 'Linked lists do not require contiguous memory blocks like static arrays.', 1),
(2, 'Insertion and deletion at head position take O(1) constant time.', 2),
(2, 'Random element access (A[k]) is not supported; traversing to index k takes O(k) operations.', 3),
(5, 'Encapsulation is achieved using private fields and public getter/setter methods.', 1),
(5, 'Java supports single class inheritance but multiple interface inheritance.', 2),
(9, 'BCNF is stricter than 3NF and eliminates all anomalies caused by non-superkey determinants.', 1),
(9, 'Normalizing beyond 3NF may increase query join overhead, requiring selective denormalization for performance.', 2);

-- Insert Questions (MCQs, Output Prediction, Debugging, Coding)
INSERT INTO questions (id, topic_id, question_type, question_text, difficulty, code_snippet, explanation) VALUES
-- MCQ Questions for Linked Lists (Topic 2)
(1, 2, 'MCQ', 'What is the time complexity of inserting a new node at the head of a Singly Linked List?', 'EASY', NULL, 'Insertion at the head only requires creating a node, pointing its next to the current head, and updating the head pointer, which takes constant time O(1).'),
(2, 2, 'MCQ', 'Which pointer structure is required for a node in a Doubly Linked List?', 'EASY', NULL, 'Each node in a Doubly Linked List must contain data, a next pointer to the subsequent node, and a prev pointer to the preceding node.'),
(3, 2, 'MCQ', 'Why is random access by index O(N) in a Linked List compared to O(1) in an Array?', 'MEDIUM', NULL, 'Linked list nodes are non-contiguous in memory, so accessing element i requires sequential pointer traversal starting from head.'),

-- Output Prediction Question for Java OOP (Topic 5)
(4, 5, 'OUTPUT_PREDICTION', 'What is the output of the following Java snippet?', 'MEDIUM',
'class Parent {\n    static void show() { System.out.print("P "); }\n}\nclass Child extends Parent {\n    static void show() { System.out.print("C "); }\n}\npublic class Main {\n    public static void main(String[] args) {\n        Parent obj = new Child();\n        obj.show();\n    }\n}',
'Static methods cannot be overridden in Java; they are hidden. Method resolution for static methods is based on the reference type (Parent), not runtime instance (Child). Hence output is P.'),

-- Debugging Question for DBMS Normalization (Topic 9)
(5, 9, 'DEBUGGING', 'Identify the error in the following SQL table definition meant to be in 3NF.', 'MEDIUM',
'CREATE TABLE Orders (\n    order_id INT PRIMARY KEY,\n    customer_id INT,\n    customer_name VARCHAR(100),\n    order_date DATE\n);',
'customer_name creates a transitive dependency on order_id via customer_id (order_id -> customer_id -> customer_name). To achieve 3NF, customer_name must be stored in a Customers table.'),

-- Programming Question for Linked Lists (Topic 2)
(6, 2, 'PROGRAMMING', 'Write a Java program to reverse a Singly Linked List and print the node values.', 'HARD',
'// Implement reverseLinkedList method',
'Traverse the list maintaining three pointers: prev (null), current (head), and next (null). In each iteration, save current.next, reverse current.next to prev, advance prev to current, and current to next.');

-- Insert MCQ Options
INSERT INTO mcq_options (question_id, option_label, option_text, is_correct) VALUES
(1, 'A', 'O(1)', TRUE),
(1, 'B', 'O(N)', FALSE),
(1, 'C', 'O(N log N)', FALSE),
(1, 'D', 'O(N^2)', FALSE),

(2, 'A', 'Single pointer (next)', FALSE),
(2, 'B', 'Two pointers (next and prev)', TRUE),
(2, 'C', 'Three pointers (next, prev, parent)', FALSE),
(2, 'D', 'Array index reference', FALSE),

(3, 'A', 'Arrays use less memory', FALSE),
(3, 'B', 'Nodes are non-contiguous, requiring sequential pointer traversal from Head', TRUE),
(3, 'C', 'Linked lists store data in reverse order', FALSE),
(3, 'D', 'Java VM disables indexing on linked structures', FALSE);

-- Insert Coding Details for Programming Question 6
INSERT INTO coding_details (question_id, problem_statement, input_format, output_format, sample_input, sample_output, reference_solution, language) VALUES
(6,
'Given the head of a singly linked list with N integer elements, reverse the list and return the head of the reversed list.',
'First line contains integer N (number of nodes). Second line contains N space-separated integers.',
'Print N space-separated integers representing the reversed linked list.',
'5\n1 2 3 4 5',
'5 4 3 2 1',
'class Node {\n    int val;\n    Node next;\n    Node(int v) { val = v; }\n}\n\npublic class Solution {\n    public static Node reverseList(Node head) {\n        Node prev = null;\n        Node current = head;\n        while (current != null) {\n            Node nextTemp = current.next;\n            current.next = prev;\n            prev = current;\n            current = nextTemp;\n        }\n        return prev;\n    }\n}',
'Java');

-- Insert Sample Tests
INSERT INTO tests (id, subject_id, topic_id, title, description, test_type, time_limit_minutes, total_questions, passing_score) VALUES
(1, 1, 2, 'Linked Lists Mastery Test', 'Evaluate your knowledge on Singly & Doubly Linked List operations and complexities.', 'TOPIC_TEST', 10, 3, 60),
(2, 2, 5, 'Java OOP Core Test', 'Assess your depth in Encapsulation, Polymorphism, and Static Method behaviors.', 'TOPIC_TEST', 15, 2, 70),
(3, 3, 9, 'DBMS Normalization & SQL Test', 'Comprehensive test covering 1NF, 2NF, 3NF, BCNF, and relational schema validation.', 'SUBJECT_TEST', 20, 2, 60);

-- Insert Test Questions Bridge
INSERT INTO test_questions (test_id, question_id, question_order) VALUES
(1, 1, 1),
(1, 2, 2),
(1, 3, 3),
(2, 4, 1),
(3, 5, 1);

-- Insert Badges
INSERT INTO badges (id, code, title, description, icon, xp_threshold, condition_type) VALUES
(1, 'FIRST_STEP', 'First Step', 'Registered on EduForge and embarked on your academic learning journey!', 'compass', 0, 'REGISTRATION'),
(2, 'QUICK_LEARNER', 'Quick Learner', 'Earned 100 XP by completing learning topics and practice questions.', 'zap', 100, 'XP_ACCUMULATION'),
(3, 'PRACTICE_PRO', 'Practice Pro', 'Attempted 10 practice questions across data structures and core subjects.', 'target', 200, 'PRACTICE_COUNT'),
(4, 'MCQ_MASTER', 'MCQ Master', 'Achieved 80%+ accuracy in MCQ quizzes.', 'award', 300, 'ACCURACY'),
(5, 'TEST_TAKER', 'Test Taker', 'Successfully passed your first subject topic test with flying colors!', 'check-circle', 150, 'TEST_PASS'),
(6, 'PROBLEM_SOLVER', 'Problem Solver', 'Solved programming challenges and output prediction exercises.', 'code', 250, 'CODING_COMPLETE'),
(7, 'CONSISTENT_LEARNER', 'Consistent Learner', 'Maintained a 3-day active learning streak on EduForge.', 'flame', 300, 'STREAK');

-- Insert Initial Badges for Student User 2
INSERT INTO student_badges (user_id, badge_id) VALUES
(2, 1),
(2, 2);

-- Insert Student Progress & Practice Attempts for Demo Student User 2
INSERT INTO student_topic_progress (user_id, topic_id, is_read, questions_attempted, correct_count, accuracy, status) VALUES
(2, 2, TRUE, 3, 2, 66.67, 'COMPLETED'),
(2, 5, TRUE, 1, 1, 100.0, 'COMPLETED'),
(2, 9, TRUE, 2, 1, 50.0, 'IN_PROGRESS');

INSERT INTO student_subject_progress (user_id, subject_id, progress_percentage) VALUES
(2, 1, 50.0),
(2, 2, 33.33),
(2, 3, 33.33);

INSERT INTO practice_attempts (user_id, question_id, selected_option_id, user_answer, is_correct, xp_earned) VALUES
(2, 1, 1, 'A', TRUE, 10),
(2, 2, 6, 'B', TRUE, 10),
(2, 3, 9, 'A', FALSE, 0),
(2, 4, NULL, 'P ', TRUE, 20);

INSERT INTO user_streaks (user_id, current_streak, longest_streak, last_activity_date) VALUES
(2, 3, 3, CURDATE());

INSERT INTO activity_logs (user_id, activity_type, activity_description, xp_gained) VALUES
(2, 'LOGIN', 'Logged into EduForge', 5),
(2, 'LEARN', 'Completed topic Linked Lists', 20),
(2, 'PRACTICE', 'Attempted 3 MCQs on Linked Lists', 20),
(2, 'PRACTICE', 'Solved Output Prediction question on OOP', 20);

-- =================================================================================
-- BCA DEGREE SEED DATA (Subjects, Topics, Content, Definitions, Examples, Questions, Tests)
-- =================================================================================

-- Insert Subjects for BCA
INSERT INTO subjects (id, semester_id, code, name, description, icon) VALUES
(6, 5, 'BCA101', 'Web Technologies & HTML5', 'Modern front-end development using HTML5 semantic elements, CSS3 flexbox, grid, and DOM manipulation.', 'globe'),
(7, 5, 'BCA102', 'Programming in C', 'Procedural programming, pointers, dynamic memory allocation with malloc/free, and structure definitions in C.', 'code'),
(8, 6, 'BCA201', 'Python Programming', 'Python syntax, built-in data structures, list comprehensions, object-oriented concepts, and modules.', 'terminal'),
(9, 6, 'BCA202', 'Computer Networks & Security', 'OSI model, TCP/IP architecture, IP addressing, subnetting, HTTP/HTTPS protocols, and network safety.', 'wifi');

-- Insert Topics for BCA
INSERT INTO topics (id, subject_id, topic_order, title, description) VALUES
(11, 6, 1, 'HTML5 Semantic Structure & Forms', 'Building accessible, SEO-friendly web documents using semantic tags (<header>, <nav>, <article>, <section>).'),
(12, 6, 2, 'CSS3 Flexbox & Grid Layout Systems', 'Designing responsive web layouts using 1D Flexbox and 2D CSS Grid containers.'),
(13, 7, 1, 'C Pointers & Dynamic Memory Allocation', 'Understanding memory addresses, pointer arithmetic, dereferencing, and heap allocation with malloc/free.'),
(14, 8, 1, 'Python Lists, Tuples & Dictionaries', 'Working with dynamic Python collections, key-value maps, set operations, and list comprehensions.'),
(15, 9, 1, 'OSI 7-Layer Reference Model', 'Comprehensive breakdown of Physical, Data Link, Network, Transport, Session, Presentation, and Application layers.');

-- Insert Learning Content for BCA Topics
INSERT INTO learning_content (topic_id, concept_explanation, simple_explanation, summary) VALUES
(11,
'HTML5 introduced structural semantic elements that explicitly define the purpose and meaning of web page sections to search engines and screen readers. Prior to HTML5, developers relied heavily on generic <div> tags with custom class names.

Key semantic elements include:
• <header>: Represents introductory content or top navigation controls.
• <nav>: Wraps primary navigation links.
• <main>: Holds the dominant, unique body content of the document.
• <article>: Self-contained composition intended to be independently reusable.
• <section>: Standalone section of functionality or thematic grouping.
• <footer>: Contains author details, copyright notices, and document links.',

'Think of a physical newspaper! The front page masthead is the <header>, the table of contents list is the <nav>, each individual news story is an <article>, different topics (Sports, Politics) are <section>s, and the printing info at the bottom is the <footer>. It makes the document easy for anyone (including search engines) to navigate!',

'• Semantic tags improve accessibility, readability, and SEO rankings.
• <header>, <nav>, <main>, <article>, <section>, and <footer> are block-level elements.
• Form input validation attributes like required, pattern, and type="email" reduce client-side JS overhead.'),

(13,
'A pointer in C is a variable whose value is the memory address of another variable. Pointers enable direct memory manipulation, dynamic memory allocation, efficient array processing, and call-by-reference parameter passing in function calls.

Key operations:
1. Address-of operator (&): Obtains the memory location address of a variable.
2. Dereference operator (*): Accesses or modifies the value stored at the target memory address.
3. Dynamic Memory Allocation: Functions in <stdlib.h> like malloc(bytes) and calloc(n, size) allocate contiguous memory on the heap at runtime, which must be manually released using free(pointer) to prevent memory leaks.',

'Imagine a house address on an envelope! The variable holds the actual furniture inside the house (data), while the pointer is a piece of paper holding the postal street address of where that house is built. If you give someone the paper (pointer), they can walk straight to the house and modify the furniture inside!',

'• Pointers hold memory addresses (&var).
• Dereferencing (*ptr) retrieves/modifies the value at that address.
• Heap allocation (malloc/free) requires explicit memory management to prevent memory leaks.
• Dangling pointers occur when referencing memory that has been freed.');

-- Insert Definitions for BCA
INSERT INTO definitions (topic_id, term, definition, importance) VALUES
(11, 'Semantic Tag', 'An HTML element that conveys its structural meaning both to the browser and developer.', 'HIGH'),
(13, 'Pointer Variable', 'A variable storing the physical memory address of another variable.', 'HIGH'),
(13, 'Memory Leak', 'Failure to release unneeded heap memory allocated via malloc/calloc.', 'HIGH'),
(14, 'List Comprehension', 'A concise Python syntax for creating lists based on existing iterables.', 'HIGH'),
(15, 'Transport Layer', 'OSI Layer 4 responsible for end-to-end communication, error recovery, and flow control (TCP/UDP).', 'HIGH');

-- Insert Examples for BCA
INSERT INTO examples (topic_id, title, code_or_text, explanation, language) VALUES
(11, 'HTML5 Semantic Web Structure',
'<!DOCTYPE html>\n<html lang="en">\n<head>\n    <title>My Web Page</title>\n</head>\n<body>\n    <header>\n        <h1>EduForge Student Portal</h1>\n        <nav><a href="#home">Home</a></nav>\n    </header>\n    <main>\n        <article>\n            <h2>Learn Web Tech</h2>\n            <p>HTML5 provides clean semantics.</p>\n        </article>\n    </main>\n    <footer>&copy; 2026 EduForge</footer>\n</body>\n</html>',
'Demonstrates clean HTML5 semantic outline using header, nav, main, article, and footer tags.', 'HTML'),

(13, 'C Pointer Dereferencing & Pass by Reference',
'#include <stdio.h>\n\nvoid swap(int *a, int *b) {\n    int temp = *a;\n    *a = *b;\n    *b = temp;\n}\n\nint main() {\n    int x = 10, y = 20;\n    swap(&x, &y);\n    printf("x = %d, y = %d\n", x, y);\n    return 0;\n}',
'Passes memory addresses &x and &y to function swap. Dereferencing pointers *a and *b modifies variables x and y directly in main memory.', 'C'),

(14, 'Python List Comprehension & Dictionary Operations',
'# Filter even numbers squared\nnumbers = [1, 2, 3, 4, 5, 6]\neven_squares = [x**2 for x in numbers if x % 2 == 0]\nprint(even_squares) # Outputs: [4, 16, 36]\n\n# Dictionary mapping student grades\nstudent = {"name": "Rahul", "course": "BCA", "gpa": 3.9}\nprint(f"{student[\'name\']} in {student[\'course\']}")',
'Demonstrates concise list filtering and dictionary key-value access in Python.', 'Python');

-- Insert Formulas for BCA
INSERT INTO formulas (topic_id, title, formula_text, explanation) VALUES
(13, 'Pointer Arithmetic Address Offset', 'TargetAddress = BaseAddress + (index * sizeof(DataType))', 'Calculates exact memory address offset when accessing array element via pointer ptr + index.'),
(15, 'Max Transmission Unit (MTU) Frame Size', 'PayloadSize = MTU - (IPHeaderLength + TCPHeaderLength)', 'Calculates available TCP data payload size per packet (Standard MTU 1500 bytes - 40 bytes headers = 1460 bytes payload).');

-- Insert Questions for BCA
INSERT INTO questions (id, topic_id, question_type, question_text, difficulty, code_snippet, explanation) VALUES
(7, 11, 'MCQ', 'Which HTML5 element should be used to encapsulate a self-contained blog post or news article?', 'EASY', NULL, '<article> is designed for self-contained compositions intended to be independently reusable or distributable.'),
(8, 13, 'MCQ', 'What is the correct C statement to dynamically allocate memory for an array of 10 integers on the heap?', 'MEDIUM', 'int *arr;', 'malloc(10 * sizeof(int)) calculates byte allocation size and returns a void pointer castable to int*.'),
(9, 14, 'OUTPUT_PREDICTION', 'What is the output of the following Python snippet?', 'EASY',
'data = [x * 2 for x in range(4)]\nprint(data)',
'range(4) produces 0, 1, 2, 3. Multiplying each element by 2 yields list [0, 2, 4, 6].'),
(10, 15, 'MCQ', 'Which layer of the OSI 7-Layer model is responsible for IP addressing and packet routing across networks?', 'EASY', NULL, 'The Network Layer (Layer 3) handles IP addressing, packet encapsulation, and routing decisions.');

-- Insert MCQ Options for BCA Questions
INSERT INTO mcq_options (question_id, option_label, option_text, is_correct) VALUES
(7, 'A', '<section>', FALSE),
(7, 'B', '<article>', TRUE),
(7, 'C', '<div>', FALSE),
(7, 'D', '<aside>', FALSE),

(8, 'A', 'arr = (int*) malloc(10 * sizeof(int));', TRUE),
(8, 'B', 'arr = alloc(10, int);', FALSE),
(8, 'C', 'arr = new int[10];', FALSE),
(8, 'D', 'arr = create_memory(10);', FALSE),

(10, 'A', 'Data Link Layer (Layer 2)', FALSE),
(10, 'B', 'Network Layer (Layer 3)', TRUE),
(10, 'C', 'Transport Layer (Layer 4)', FALSE),
(10, 'D', 'Application Layer (Layer 7)', FALSE);

-- Insert Tests for BCA
INSERT INTO tests (id, subject_id, topic_id, title, description, test_type, time_limit_minutes, total_questions, passing_score) VALUES
(4, 6, 11, 'HTML5 Web Semantics Test', 'Test your understanding of modern HTML5 structural elements and form controls.', 'TOPIC_TEST', 10, 1, 60),
(5, 7, 13, 'C Pointers & Heap Memory Test', 'Assess your depth in C pointer arithmetic, dereferencing, and malloc/free management.', 'TOPIC_TEST', 15, 1, 70);

-- Insert Test Questions Bridge for BCA
INSERT INTO test_questions (test_id, question_id, question_order) VALUES
(4, 7, 1),
(5, 8, 1);

-- End of SQL Initialization Script
