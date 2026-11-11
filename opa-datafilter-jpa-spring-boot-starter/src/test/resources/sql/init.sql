DROP TABLE IF EXISTS pets;
CREATE TABLE pets
(
    id int NOT NULL,
    name varchar(250),
    owner varchar(250),
    veterinarian varchar(250),
    clinic varchar(50),
    price double,
    active boolean
);

INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(1, 'fluffy', 'alice', 'alice', 'SOMA', 10.5, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(2, 'browny', 'bob', 'alice', 'SOMA', 15.0, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(3, 'chopper', 'peter', 'alice', 'SOMA', 8.2, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(4, 'soba', 'jolly', 'alice', 'SOMA', 12.0, false);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(5, 'samsam', 'joffry', 'wella', 'VETE', 20.0, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(6, 'chiko', 'mongkoy', 'wella', 'VETE', 7.5, false);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(7, 'hatchi', 'alvin', 'wella', 'VETE', 11.0, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(8, 'kaikai', 'joy', 'wella', 'VETE', 9.9, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(9, 'nicole', 'justin', 'wella', 'VETE', 14.5, true);
INSERT INTO pets (id, name, owner, veterinarian, clinic, price, active) VALUES(10, 'whitey', 'debby', 'alice', 'SOMA', 18.0, false);
