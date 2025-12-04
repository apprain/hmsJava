- Basic schema starter for Reza Inns (MySQL)
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    guestName VARCHAR(200),
    phone VARCHAR(50),
    roomType VARCHAR(50),
    checkIn DATE,
    checkOut DATE,
    status VARCHAR(50),
    totalAmount DOUBLE
);