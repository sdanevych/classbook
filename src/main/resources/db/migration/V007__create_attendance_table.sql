CREATE TABLE attendance (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    attendance_date DATE NOT NULL,
    status INT CHECK (status IN (0, 1)) -- 0 - absent, 1 - present
);