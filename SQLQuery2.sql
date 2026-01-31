CREATE DATABASE ChatOnline;
GO
USE ChatOnline;
GO
CREATE TABLE users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL
);
GO
INSERT INTO users (username, password)
VALUES ('bin', '123');

INSERT INTO users (username, password)
VALUES ('admin', 'admin');

INSERT INTO users (username, password)
VALUES ('user1', '123456');
GO
CREATE TABLE chat_history (
    id INT IDENTITY(1,1) PRIMARY KEY,
    sender VARCHAR(50),
    message NVARCHAR(500),
    send_time DATETIME DEFAULT GETDATE()
);
GO
SELECT * FROM users;
SELECT * FROM chat_history;
