CREATE TABLE IF NOT EXISTS сырые_события_студентов (
    идентификатор BIGSERIAL PRIMARY KEY,
    фамилия VARCHAR(255) NOT NULL,
    имя VARCHAR(255) NOT NULL,
    группа VARCHAR(255) NOT NULL,
    дата_события DATE NOT NULL,
    время_получения TIMESTAMP NOT NULL
);
