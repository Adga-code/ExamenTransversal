--Insert de datos de ejemplo
INSERT INTO EMPRESA (NOMBRE, PORCENTAJE_PRECIO) VALUES
('Figumundo',            null),
('Friki figuras',       null),
('Calidad en figuras',  null),
('Norma Editorial',     10),
('Ivrea',               15),
('Internacional',       20);


INSERT INTO PRODUCTO (IDENTIFICADOR, NOMBRE, EMPRESA_ASOCIADA) VALUES
('FQQ233','NARUTO RASENGAN',1),
('ASD123','LUFFY SABO Y ACE',2),
('SSS222','MARIN KITAGAWA',3),
('POR709','Solo Leveling VOL.4',4),
('GIT123','Hori x Miyamura VOL.3',5),
('HOR234','100 Girlfriends VOL.15',6);


INSERT INTO FIGURA_ANIME (IDENTIFICADOR, TAMANIO, EDICION_LIMITADA) VALUES
('FQQ233', 20, true),
('ASD123', 15, false),
('SSS222', 25, false);

INSERT INTO MANGA (IDENTIFICADOR, IDIOMA, TRADUCIDO) VALUES
('POR709', 'Español Neutro', true),
('GIT123', 'Español Latino', true),
('HOR234', 'Español España', true);