CREATE TABLE calculation_history (
    id BIGSERIAL PRIMARY KEY,
    first_operand VARCHAR(255) NOT NULL,
    first_operand_radix INT NOT NULL,
    second_operand VARCHAR(255) NOT NULL,
    second_operand_radix INT NOT NULL,
    operation CHAR(1) NOT NULL,
    result VARCHAR(255) NOT NULL,
    calculation_timestamp TIMESTAMP NOT NULL
);