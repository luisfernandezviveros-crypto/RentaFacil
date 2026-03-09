CREATE DATABASE clinica;
USE clinica;

CREATE TABLE especialidad (
  especialidad_id   INT PRIMARY KEY,
  nombre            VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE metodo_pago (
  metodo_pago_id    INT PRIMARY KEY,
  nombre            ENUM('Efectivo','Tarjeta','Seguro') NOT NULL
);

CREATE TABLE ciudad (
  ciudad_id         INT PRIMARY KEY,
  nombre            VARCHAR(120) NOT NULL
);

CREATE TABLE aseguradora (
  aseguradora_id    INT PRIMARY KEY,
  nombre            VARCHAR(150) NOT NULL,
  ciudad_id         INT NOT NULL,
  FOREIGN KEY (ciudad_id) REFERENCES ciudad(ciudad_id)
);

CREATE TABLE servicio (
  servicio_id       INT PRIMARY KEY,
  nombre            VARCHAR(120) NOT NULL
);

CREATE TABLE paciente (
  paciente_id       BIGINT PRIMARY KEY,
  nombre            VARCHAR(150) NOT NULL,
  direccion         VARCHAR(200)
);

CREATE TABLE medico (
  medico_id         INT PRIMARY KEY,
  nombre            VARCHAR(150) NOT NULL,
  telefono          VARCHAR(30),
  especialidad_id   INT NOT NULL,
  FOREIGN KEY (especialidad_id) REFERENCES especialidad(especialidad_id)
);

CREATE TABLE consultorio (
  consultorio_id    INT PRIMARY KEY,
  num               INT NOT NULL,
  piso              INT NOT NULL
);

CREATE TABLE cita (
  cita_id           INT PRIMARY KEY,
  fecha_cita        DATE NOT NULL,
  paciente_id       BIGINT NOT NULL,
  medico_id         INT NOT NULL,
  consultorio_id    INT NOT NULL,
  servicio_id       INT NOT NULL,
  metodo_pago_id    INT NOT NULL,
  aseguradora_id    INT NULL,
  valor_cobrado     DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (paciente_id) REFERENCES paciente(paciente_id),
  FOREIGN KEY (medico_id) REFERENCES medico(medico_id),
  FOREIGN KEY (consultorio_id) REFERENCES consultorio(consultorio_id),
  FOREIGN KEY (servicio_id) REFERENCES servicio(servicio_id),
  FOREIGN KEY (metodo_pago_id) REFERENCES metodo_pago(metodo_pago_id),
  FOREIGN KEY (aseguradora_id) REFERENCES aseguradora(aseguradora_id)
);



INSERT INTO especialidad (especialidad_id, nombre) VALUES
  (1,'Pediatría'),
  (2,'Odontología'),
  (3,'Cardiología'),
  (4,'Dermatología'),
  (5,'Neurología');

INSERT INTO metodo_pago (metodo_pago_id, nombre) VALUES
  (1,'Efectivo'),
  (2,'Tarjeta'),
  (3,'Seguro');

INSERT INTO ciudad (ciudad_id, nombre) VALUES
  (1,'Cali'),
  (2,'Palmira'),
  (3,'Jamundí'),
  (4,'Buga');

INSERT INTO aseguradora (aseguradora_id, nombre, ciudad_id) VALUES
  (1,'SaludVida', 1),
  (2,'ColSalud',  2),
  (3,'SegurCol',  3);

INSERT INTO servicio (servicio_id, nombre) VALUES
  (1,'Consulta General'),
  (2,'Limpieza Dental'),
  (3,'Extracción'),
  (4,'Vacunación'),
  (5,'Control Crecimiento'),
  (6,'Terapia Física');

INSERT INTO paciente (paciente_id, nombre, direccion) VALUES
  (10987543,'Ana Torres','Cra 10 #22-50'),
  (10562345,'Carlos Ruiz','Cl 8 #14-70'),
  (10812333,'Laura Díaz','Av 5 #6-50'),
  (10223344,'Miguel López','Cl 3 #21-10');

INSERT INTO medico (medico_id, nombre, telefono, especialidad_id) VALUES
  (1,'Dr. Gómez','312555999', 1),
  (2,'Dr. Pérez','310654321', 2),
  (3,'Dra. Ríos','310111222', 3);

INSERT INTO consultorio (consultorio_id, num, piso) VALUES
  (1,101,1),
  (2,202,2),
  (3,303,3),
  (4,404,4);

INSERT INTO cita (
  cita_id, fecha_cita, paciente_id, medico_id, consultorio_id,
  servicio_id, metodo_pago_id, aseguradora_id, valor_cobrado
) VALUES
  (1,'2025-10-01',10987543,1,1, 1,1, NULL,    80000.00),
  (2,'2025-10-02',10987543,2,2, 2,2, NULL,   150000.00),
  (3,'2025-10-02',10562345,2,2, 3,1, NULL,   200000.00),
  (4,'2025-10-03',10812333,1,1, 4,3, 1,       60000.00),
  (5,'2025-10-03',10987543,1,1, 5,3, 1,       75000.00),
  (6,'2025-10-04',10812333,3,3, 1,1, NULL,    90000.00),
  (7,'2025-10-05',10562345,3,3, 1,3, 2,       90000.00),
  (8,'2025-10-06',10987543,2,2, 2,2, NULL,   150000.00);


SELECT 
    e.nombre AS Especialidad,
    m.nombre AS Medico
FROM especialidad e
LEFT JOIN medico m ON e.especialidad_id = m.especialidad_id
ORDER BY e.nombre;

SELECT 
    p.nombre AS Paciente,
    c.cita_id AS Numero_Cita
FROM cita c
JOIN paciente p ON c.paciente_id = p.paciente_id
ORDER BY c.cita_id;


SELECT 
    c.cita_id AS Numero_Cita,
    m.nombre AS Medico,
    cons.num AS Numero_Consultorio,
    cons.piso AS Piso
FROM cita c
JOIN medico m ON c.medico_id = m.medico_id
JOIN consultorio cons ON c.consultorio_id = cons.consultorio_id
ORDER BY c.cita_id;

SELECT 
    p.nombre AS Paciente,
    SUM(c.valor_cobrado) AS Total_Pagado
FROM cita c
JOIN paciente p ON c.paciente_id = p.paciente_id
GROUP BY p.nombre;


SELECT 
    m.nombre AS Medico,
    COUNT(c.cita_id) AS Total_Citas
FROM medico m
LEFT JOIN cita c ON m.medico_id = c.medico_id
GROUP BY m.nombre;


SELECT 
    a.nombre AS Aseguradora,
    SUM(c.valor_cobrado) AS Total_Valor_Cobrado
FROM aseguradora a
LEFT JOIN cita c ON a.aseguradora_id = c.aseguradora_id
GROUP BY a.nombre;


SELECT 
    c.cita_id AS Numero_Cita,
    p.nombre AS Paciente,
    m.nombre AS Medico,
    s.nombre AS Servicio,
    c.valor_cobrado AS Valor_Original,
    ROUND(c.valor_cobrado * 1.05, 2) AS Valor_Con_Recargo
FROM cita c
JOIN paciente p ON c.paciente_id = p.paciente_id
JOIN medico m ON c.medico_id = m.medico_id
JOIN servicio s ON c.servicio_id = s.servicio_id
ORDER BY c.cita_id;
