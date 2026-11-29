/*
-- Creacion de tabla Org
CREATE TABLE Organizacion(
	idOrganizacion INT IDENTITY(1,1) PRIMARY KEY,
	nombre NVARCHAR(150) NOT NULL,
	
	tipo VARCHAR(20) NOT NULL
		CONSTRAINT CK_Organizacion_Type
		CHECK (tipo IN ('CLINICA', 'CONSULTORIO')),

	telefono VARCHAR(25) NULL,
	email VARCHAR(150) NULL,
	direccion NVARCHAR(250) NULL,

	estado VARCHAR(10) NOT NULL
		CONSTRAINT DF_Organizacion_Estado DEFAULT 'ACTIVO'
		CONSTRAINT CK_Organizacion_Estado
		CHECK (estado in ('ACTIVO', 'INACTIVO')),

	fechaCreacion DATETIME2 NOT NULL
		CONSTRAINT DF_Organizacion_FechaCreacion DEFAULT SYSDATETIME()
);

-- Creacion de tabla Rol para usuarios del sistema 
CREATE TABLE Rol(
	idRol INT IDENTITY(1,1) PRIMARY KEY,

	nombre VARCHAR(150) NOT NULL,
	descripcion NVARCHAR(200) NOT NULL,

	CONSTRAINT UQ_Rol_Nombre UNIQUE (nombre)
);

-- Roles para los usuarios 
INSERT INTO Rol(nombre, descripcion)
VALUES ('RECEPCIONISTA','Personal encargado de pacientes, agenda, citas y pagos'),
	   ('PSICOLOGO', 'Profesional encargado de agenda y atencion clinica');


CREATE TABLE Usuario (
    idUsuario INT IDENTITY(1,1) PRIMARY KEY,

    idOrganizacion INT NOT NULL,
    idRol INT NOT NULL,

    username VARCHAR(60) NOT NULL,
    passwordHash VARCHAR(255) NOT NULL,

    estado VARCHAR(10) NOT NULL
        CONSTRAINT DF_Usuario_Estado DEFAULT 'ACTIVO'
        CONSTRAINT CK_Usuario_Estado
        CHECK (estado IN ('ACTIVO', 'INACTIVO')),

    ultimoAcceso DATETIME2 NULL,

    fechaCreacion DATETIME2 NOT NULL
        CONSTRAINT DF_Usuario_FechaCreacion DEFAULT SYSDATETIME(),

    CONSTRAINT FK_Usuario_Organizacion
        FOREIGN KEY (idOrganizacion)
        REFERENCES Organizacion(idOrganizacion),

    CONSTRAINT FK_Usuario_Rol
        FOREIGN KEY (idRol)
        REFERENCES Rol(idRol),

    CONSTRAINT UQ_Usuario_Organizacion_Username
        UNIQUE (idOrganizacion, username)
);


CREATE TABLE Profesional(
	idProfesional INT IDENTITY(1,1) PRIMARY KEY,

	idOrganizacion INT NOT NULL,
	idUsuario INT NOT NULL,

	nombres NVARCHAR(100) NOT NULL,
	apellidos NVARCHAR(100) NOT NULL,

	numeroColegiacion VARCHAR(50) NULL,
	especialidad NVARCHAR(100) NULL,

	telefono VARCHAR(25) NULL,
	email VARCHAR(150) NULL,

	estado VARCHAR(10) NOT NULL
		CONSTRAINT DF_Profesional_Estado DEFAULT 'ACTIVO'
		CONSTRAINT CK_Profesional_Estado
		CHECK (estado IN ('ACTIVO', 'INACTIVO')),

	fechaCreacion DATETIME2 NOT NULL
		CONSTRAINT DF_Profesional_FechaCreacion DEFAULT SYSDATETIME(),

	CONSTRAINT FK_Profesional_Organizacion
		FOREIGN KEY (idOrganizacion)
		REFERENCES Organizacion(idOrganizacion),

	CONSTRAINT FK_Profesional_Usuario
		FOREIGN KEY (idUsuario)
		REFERENCES Usuario(idUsuario),

	CONSTRAINT UQ_Profesional_Usuario
		UNIQUE (idUsuario)
);


CREATE TABLE Paciente(
	idPaciente INT IDENTITY(1,1) PRIMARY KEY,

	idOrganizacion INT NOT NULL,

	nombres NVARCHAR(100) NOT NULL,
	apellidos NVARCHAR(100) NOT NULL,

	fechaNacimiento DATE NULL,

	telefono VARCHAR(25) NULL,
	email VARCHAR(150) NULL,
	direccion NVARCHAR(250) NULL,

	contactoEmergencia NVARCHAR(150) NULL,
	telefonoEmergencia NVARCHAR(25) NULL,

	estado VARCHAR(10) NOT NULL
		CONSTRAINT DF_Paciente_Estado DEFAULT 'ACTIVO'
		CONSTRAINT CK_Paciente_Estado
		CHECK (estado IN ('ACTIVO', 'INACTIVO')),

	fechaRegistro DATETIME2 NOT NULL
		CONSTRAINT DF_Paciente_Registro DEFAULT SYSDATETIME(),

	CONSTRAINT FK_Paciente_Organizacion
		FOREIGN KEY (idOrganizacion)
		REFERENCES Organizacion(idOrganizacion)
);


CREATE TABLE Servicio(
	idServicio INT IDENTITY(1,1) PRIMARY KEY,

	idOrganizacion INT NOT NULL,

	nombre NVARCHAR(120) NOT NULL,
	descripcion NVARCHAR(300) NULL,

	duracionMinutos SMALLINT NOT NULL,

	precio DECIMAL(10,2) NOT NULL
		CONSTRAINT DF_Servicio_Precio DEFAULT 0,

	estado VARCHAR(10) NOT NULL
		CONSTRAINT DF_Servicio_Estado DEFAULT 'ACTIVO'
		CONSTRAINT CK_Servicio_Estado
		CHECK (estado IN ('ACTIVO', 'INACTIVO')),

	fechaCreacion DATETIME2 NOT NULL
		CONSTRAINT DF_Servicio_FechaCreacion DEFAULT SYSDATETIME(),

	CONSTRAINT CK_Servicio_DURACION
		CHECK (duracionMinutos > 0),

	CONSTRAINT CK_Servicio_Precio
		CHECK (precio >= 0),

	CONSTRAINT FK_Servicio_Organizacion
		FOREIGN KEY (idOrganizacion)
		REFERENCES Organizacion(idOrganizacion),

	CONSTRAINT UQ_Servicio_Organizacion_Nombre
		UNIQUE (idOrganizacion, nombre)
);


CREATE TABLE HorarioProfesional (
    idHorario INT IDENTITY(1,1) PRIMARY KEY,

    idProfesional INT NOT NULL,

    diaSemana TINYINT NOT NULL,

    horaInicio TIME(0) NOT NULL,
    horaFin TIME(0) NOT NULL,

    estado VARCHAR(10) NOT NULL
        CONSTRAINT DF_Horario_Estado DEFAULT 'ACTIVO'
        CONSTRAINT CK_Horario_Estado
        CHECK (estado IN ('ACTIVO', 'INACTIVO')),

    CONSTRAINT FK_Horario_Profesional
        FOREIGN KEY (idProfesional)
        REFERENCES Profesional(idProfesional),

    CONSTRAINT CK_Horario_DiaSemana
        CHECK (diaSemana BETWEEN 1 AND 7),

    CONSTRAINT CK_Horario_Horas
        CHECK (horaFin > horaInicio)
);


CREATE TABLE BloqueoAgenda (
    idBloqueo INT IDENTITY(1,1) PRIMARY KEY,

    idProfesional INT NOT NULL,

    fechaInicio DATE NOT NULL,
    fechaFin DATE NOT NULL,

    horaInicio TIME(0) NULL,
    horaFin TIME(0) NULL,

    tipo VARCHAR(30) NOT NULL,

    motivo NVARCHAR(250) NULL,

    fechaCreacion DATETIME2 NOT NULL
        CONSTRAINT DF_Bloqueo_FechaCreacion DEFAULT SYSDATETIME(),

    CONSTRAINT FK_Bloqueo_Profesional
        FOREIGN KEY (idProfesional)
        REFERENCES Profesional(idProfesional),

    CONSTRAINT CK_Bloqueo_Fechas
        CHECK (fechaFin >= fechaInicio),

    CONSTRAINT CK_Bloqueo_Horas
        CHECK (
            (horaInicio IS NULL AND horaFin IS NULL)
            OR
            (horaInicio IS NOT NULL
             AND horaFin IS NOT NULL
             AND horaFin > horaInicio)
        )
);


CREATE TABLE Cita (
    idCita INT IDENTITY(1,1) PRIMARY KEY,

    idOrganizacion INT NOT NULL,

    idPaciente INT NOT NULL,
    idProfesional INT NOT NULL,
    idServicio INT NOT NULL,

    fecha DATE NOT NULL,

    horaInicio TIME(0) NOT NULL,
    horaFin TIME(0) NOT NULL,

    duracionPactada SMALLINT NOT NULL,
    precioPactado DECIMAL(10,2) NOT NULL,

    estado VARCHAR(20) NOT NULL
        CONSTRAINT DF_Cita_Estado DEFAULT 'CONFIRMADA',

    motivoCancelacion NVARCHAR(300) NULL,

    idUsuarioCreacion INT NOT NULL,

    fechaCreacion DATETIME2 NOT NULL
        CONSTRAINT DF_Cita_FechaCreacion DEFAULT SYSDATETIME(),

    fechaModificacion DATETIME2 NULL,

    CONSTRAINT FK_Cita_Organizacion
        FOREIGN KEY (idOrganizacion)
        REFERENCES Organizacion(idOrganizacion),

    CONSTRAINT FK_Cita_Paciente
        FOREIGN KEY (idPaciente)
        REFERENCES Paciente(idPaciente),

    CONSTRAINT FK_Cita_Profesional
        FOREIGN KEY (idProfesional)
        REFERENCES Profesional(idProfesional),

    CONSTRAINT FK_Cita_Servicio
        FOREIGN KEY (idServicio)
        REFERENCES Servicio(idServicio),

    CONSTRAINT FK_Cita_UsuarioCreacion
        FOREIGN KEY (idUsuarioCreacion)
        REFERENCES Usuario(idUsuario),

    CONSTRAINT CK_Cita_Horas
        CHECK (horaFin > horaInicio),

    CONSTRAINT CK_Cita_Duracion
        CHECK (duracionPactada > 0),

    CONSTRAINT CK_Cita_Precio
        CHECK (precioPactado >= 0),

    CONSTRAINT CK_Cita_Estado
        CHECK (
            estado IN (
                'CONFIRMADA',
                'REPROGRAMADA',
                'CANCELADA',
                'EN_ATENCION',
                'FINALIZADA',
                'NO_ASISTIO'
            )
        )
);


CREATE INDEX IX_Cita_Profesional_Fecha
ON Cita (
    idProfesional,
    fecha,
    horaInicio,
    horaFin
);


CREATE INDEX IX_Cita_Paciente
ON Cita (
    idPaciente,
    fecha
);


CREATE INDEX IX_Bloqueo_Profesional_Fechas
ON BloqueoAgenda (
    idProfesional,
    fechaInicio,
    fechaFin
);


INSERT INTO Organizacion (nombre, tipo, telefono, email)
VALUES ('Clinica Psicologica Demo', 'CLINICA', '0000-0000', 'demo@clinica.local');


INSERT INTO Servicio (idOrganizacion, nombre, descripcion, duracionMinutos, precio)
VALUES (1, 'Evaluacion Inicial', 'Primera Evaluacion del Paciente', 60, 0),
       (1, 'Psicoterapia Individual', 'Sesion individual de psicoterapia', 50, 0),
       (1, 'Psicoterapia Infantil', 'Sesion de psicoterapia infantil', 50, 0),
       (1, 'Terapia de Pareja', 'Sesion de terapa de pareja', 60, 0),
       (1, 'Orientacion Psicologica', 'Sesion de orientacion psicologica', 45, 0);
*/

SELECT * FROM Organizacion;
SELECT * FROM Rol;
SELECT * FROM Servicio;