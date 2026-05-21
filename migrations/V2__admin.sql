INSERT INTO users (id, username, password, email, balance, is_blocked, created_at)
VALUES (1, 'Alex', '$2a$12$MfTQu9kocIbXE48T3lMdCeab3O08x1e9wAWQb9IhcNt2cLxTN/eyG', '1@1.yandex.ru', 1000.0, false,
        NOW()),
       (2, 'Alexu', '$2a$12$MfTQu9kocIbXE48T3lMdCeab3O08x1e9wAWQb9IhcNt2cLxTN/eyG', '2@2.gmail.com', 1000.0, false,
        NOW()),
       (3, 'Vasilu', '$2a$12$MfTQu9kocIbXE48T3lMdCeab3O08x1e9wAWQb9IhcNt2cLxTN/eyG', '3@3.gmail.com', 1000.0, false,
        NOW());



INSERT INTO user_roles(user_id, role_name)
VALUES (1, 'ADMIN'),
       (2, 'CUSTOMER'),
       (3, 'EXECUTOR');


