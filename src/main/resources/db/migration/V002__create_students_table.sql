CREATE TABLE students (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    average_grade DECIMAL(4,2) CHECK (average_grade BETWEEN 0 AND 15) NOT NULL,
    class_name VARCHAR(50) NOT NULL,
    birthdate DATE NOT NULL
);