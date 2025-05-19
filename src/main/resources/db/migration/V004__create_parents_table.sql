CREATE TABLE parents (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    occupation VARCHAR(255) NOT NULL
);