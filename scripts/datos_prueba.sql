-- Ejecutar DESPUÉS de eventgo_mysql.sql
-- Las fechas son relativas a "hoy", así que los eventos siempre quedan en el futuro
-- (salvo el último, que está en el pasado a propósito para probar el estado "Finalizado").
USE eventgo;

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Concierto Rock Sinfónico', 'Orquesta Filarmónica', 1, DATE_ADD(NOW(), INTERVAL 3 DAY), 'Teatro Principal', 25000, 48, 48);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Festival de Jazz al Aire Libre', 'Jazz Quintet', 1, DATE_ADD(NOW(), INTERVAL 5 DAY), 'Parque Central', 15000, 120, 120);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Feria de Tecnología', NULL, 3, DATE_ADD(NOW(), INTERVAL 7 DAY), 'Centro de Eventos', 5000, 12, 12);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Obra de teatro: El Reloj', 'Compañía La Máscara', 2, DATE_ADD(NOW(), INTERVAL 9 DAY), 'Sala Cultural', 12000, 80, 0);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Stand-up: Noche de Humor', 'Varios comediantes', 4, DATE_ADD(NOW(), INTERVAL 14 DAY), 'Teatro Principal', 10000, 30, 30);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Maratón Solidaria 10K', NULL, 5, DATE_ADD(NOW(), INTERVAL 30 DAY), 'Parque Central', 8000, 200, 200);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Taller de Robótica (ya realizado)', NULL, 3, DATE_SUB(NOW(), INTERVAL 5 DAY), 'Centro de Eventos', 3000, 20, 5);
