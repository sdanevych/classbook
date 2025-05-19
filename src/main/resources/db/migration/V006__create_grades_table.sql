CREATE TABLE grades (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    grade_value SMALLINT CHECK (grade_value BETWEEN 1 AND 15) NOT NULL,
    grade_date DATE NOT NULL,
    teacher_id UUID NOT NULL REFERENCES teachers(id)
);