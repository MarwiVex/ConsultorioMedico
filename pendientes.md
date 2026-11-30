# Cosas Pendientes - Consultorio Médico

## 1. [Arquitectura / UI]
- **Rediseño visual de la aplicación**:
  * Migrar los menús principales (Admin, Asistente, Médico) de ventanas modales a un layout de Dashboard moderno (`BorderPane` / `StackPane` central).
  * Cargar las vistas principales dinámicamente dentro de un contenedor central en lugar de abrir ventanas modales separadas.
  * Dejar ventanas modales únicamente para acciones emergentes o secundarias (*Mi Perfil*, *Atender Consulta*, confirmaciones).

## 2. [Explicación y Revisión Conceptual]
- Explicar y repasar a fondo qué hace internamente cada método de:
  * `ConsultaAdmon` (inserción de consulta, obtención de ID autoincremental con `last_insert_rowid()`, enlace con cita atendida y consultas por paciente).
  * `PrescripcionAdmon` (inserción de recetas de medicamentos asociadas a `consulta_id` y consulta de medicamentos prescritos).

## 3. [Funcionalidades Finales del Sistema]
- [x] **Historial Clínico del Paciente**: búsqueda de paciente, visualización cronológica de consultas y detalle de prescripciones. *(Completado)*
- [ ] **Generación de Reportes con JasperReports**.
- [ ] **Internacionalización (i18n)** con `ResourceBundle` / archivos `.properties`.

---

## 4. [Especificación de Reportes - JasperReports]

| Reporte | ¿Quién lo genera / Ubicación y Botones? | Contenido requerido | Parámetros |
| :--- | :--- | :--- | :--- |
| **1. Resumen de consultas** | **Administrador**:<br>• Menú Admin (`adminMenu.fxml`) → Botón `"Reportes"` (`#clickReportes`). | Periodo seleccionado; total de consultas realizadas; número de pacientes atendidos; consultas por médico; consultas por especialidad; citas canceladas y atendidas. | `fechaInicio`, `fechaFin` |
| **2. Agenda diaria** | **Médico y Asistente**:<br>• Agenda Médico (`agendaMedico.fxml`) → Botón `"Imprimir Agenda"` (`#clicReporteAgenda`).<br>• Gestión Citas (`gestionCitas.fxml`) → Botón `"Imprimir Agenda"` (`#clicReporteAgenda`). | Fecha seleccionada; hora de las citas; nombre del paciente; nombre del médico; especialidad médica; estado de la cita. | `fecha`, *(opcional `medico_id`)* |
| **3. Historial clínico** | **Médico**:<br>• Historial Clínico (`historialClinico.fxml`) → Botón `"Imprimir Historial Clínico"` (`#clicImprimirHistorial`). | Datos generales del paciente; fecha de consultas; médico y especialidad de cada consulta; diagnósticos; tratamientos; medicamentos prescritos. | `paciente_id` |
| **4. Receta médica** | **Médico**:<br>• Registro Consulta (`registroConsulta.fxml`) → Botón `"Imprimir Receta"` (`#clicImprimirReceta`).<br>• Historial Clínico (`historialClinico.fxml`) → Botón `"Imprimir Receta de Consulta"` (`#clicImprimirReceta`). | Nombre del consultorio; nombre del médico; especialidad médica; nombre del paciente; fecha de consulta; lista de medicamentos prescritos (dosis, frecuencia, duración, indicaciones); espacio para firma del médico. | `consulta_id` |

Sistema de administración de un consultorio médico
UA- IILI04132
Proyecto Final Sistema de administración de un consultorio médico Requisitos de finalización
1. Descripción general Desarrollar una aplicación de escritorio en Java para administrar las actividades de un consultorio médico, considerando tres tipos de usuarios: Administrador, Asistente y Médico. El sistema permitirá gestionar usuarios, pacientes, citas, consultas médicas, historial clínico, medicamentos prescritos y especialidades médicas.

La aplicación deberá contar con una interfaz gráfica desarrollada en JavaFX, persistencia de información mediante SQLite, manejo de archivos de propiedades, internacionalización y generación de reportes con JasperReports. El acceso a las funcionalidades deberá controlarse mediante autenticación y roles.

2. Roles del sistema
   2.1 Administrador
   Responsable de gestionar las cuentas de usuario y los catálogos generales del consultorio.

· Iniciar sesión y acceder a las funcionalidades correspondientes a su rol.

· Registrar médicos con nombre, datos de contacto, credenciales y especialidad seleccionada del catálogo.

· Consultar médicos registrados y activar o desactivar sus cuentas.

· Registrar asistentes con nombre, datos de contacto y credenciales de acceso.

· Consultar asistentes registrados y activar o desactivar sus cuentas.

· Mantener el catálogo de especialidades: registrar, consultar, modificar nombre y descripción, activar o desactivar y consultar los médicos asociados.

Restricciones: no podrá registrar pacientes, programar citas ni registrar consultas médicas.

2.2 Asistente
Responsable de las actividades administrativas del consultorio.

· Iniciar sesión y acceder a las funcionalidades de su rol.

· Registrar, modificar, consultar y buscar pacientes por nombre, teléfono o identificador.

· Programar citas y consultar la agenda por día, semana o paciente.

· Modificar fecha y hora de citas y cancelar citas.

· Registrar la llegada de un paciente y consultar citas pendientes, atendidas y canceladas.

· Consultar y modificar sus propios datos personales y de contacto, así como cambiar su contraseña.

Restricciones: no podrá registrar consultas, modificar diagnósticos, prescribir medicamentos ni consultar el contenido clínico privado de las consultas. Tampoco podrá registrar o modificar médicos y asistentes ni marcar manualmente una cita como atendida.

2.3 Médico
Responsable de la atención de los pacientes y del seguimiento de su historial clínico.

· Consultar sus datos personales y profesionales, su especialidad y modificar sus datos personales, de contacto y contraseña.

· Consultar la agenda, pacientes pendientes de atención y citas del día.

· Consultar datos generales de pacientes, consultas anteriores, diagnósticos y medicamentos prescritos.

· Registrar consultas indicando fecha, síntomas, observaciones, diagnóstico, recomendaciones y tratamiento.

· Registrar uno o varios medicamentos por consulta, con dosis, frecuencia, duración e indicaciones.

· Consultar el historial cronológico del paciente y registrar observaciones de seguimiento.

La especialidad será asignada desde el catálogo por el administrador. El médico podrá consultarla, pero no modificarla. El médico no podrá registrar pacientes, modificar datos administrativos de pacientes, modificar la agenda ni administrar cuentas de otros usuarios.

3. Requerimientos funcionales
1. Autenticación · Validar la existencia del usuario y su contraseña.

· Identificar el rol y mostrar las opciones correspondientes.

·	Permitir cerrar sesión.

· Impedir el acceso a funcionalidades que no correspondan al rol.

· Se proporcionarán cuentas iniciales para probar los tres roles.

2. Administración de usuarios El administrador podrá registrar médicos y asistentes.

Campo de médico

Descripción

ID

Identificador único

Nombre

Nombre completo

Teléfono

Número de contacto

Correo

Correo electrónico

Especialidad

Especialidad médica del catálogo

Usuario

Nombre de usuario

Contraseña

Credencial de acceso

Estado

Activo o inactivo

Campo de asistente

Descripción

ID

Identificador único

Nombre

Nombre completo

Teléfono

Número de contacto

Correo

Correo electrónico

Usuario

Nombre de usuario

Contraseña

Credencial de acceso

Estado

Activo o inactivo

Cada usuario podrá modificar sus propios datos personales y de contacto desde su cuenta, así como cambiar su contraseña. El administrador podrá consultar y activar o desactivar cuentas, pero no será responsable de modificar los datos personales de otros usuarios.

3. Catálogo de especialidades Campo

Descripción

ID

Identificador único

Nombre

Nombre de la especialidad

Descripción

Descripción de la especialidad

Estado

Activa o inactiva

·	Registrar nuevas especialidades.

·	Consultar y modificar especialidades existentes.

·	Activar o desactivar especialidades.

· Consultar los médicos asociados a cada especialidad.

· Las especialidades inactivas no podrán asignarse a nuevos médicos.

Ejemplos: Medicina general, Pediatría, Cardiología, Dermatología, Ginecología y Oftalmología.

4. Registro de pacientes Campo

Descripción

ID

Identificador único

Nombre

Nombre completo

Fecha de nacimiento

Fecha de nacimiento

Sexo

Valor entero del catálogo de sexo

Teléfono

Número de contacto

Correo

Correo electrónico

Fecha de registro

Fecha de alta

La asistente podrá registrar, consultar, actualizar y buscar pacientes.

5. Administración de citas Campo

Descripción

ID

Identificador de cita

Paciente

Paciente asociado

Médico

Médico asignado

Fecha

Fecha de la cita

Hora

Hora de la cita

Estado

Programada, atendida o cancelada

· No se podrán programar dos citas en el mismo horario para el mismo médico.

· No se podrán programar citas para fechas anteriores.

· Las citas deberán respetar los días y horarios configurados en el archivo de propiedades.

· Una cita cancelada no podrá registrarse como atendida.

· Una cita atendida deberá estar asociada a una consulta médica.

· La asistente no podrá marcar manualmente una cita como atendida; el cambio se realizará al guardar la consulta médica.

6. Registro de consultas médicas Campo

Descripción

ID

Identificador de consulta

Paciente

Paciente atendido

Médico

Médico que realizó la consulta

Cita

Cita asociada

Fecha

Fecha de consulta

Síntomas

Síntomas reportados

Diagnóstico

Diagnóstico médico

Observaciones

Observaciones generales

Tratamiento

Indicaciones generales

Cada paciente podrá tener múltiples consultas y cada consulta deberá estar asociada a un médico y a una cita. Al guardar una consulta, el sistema deberá actualizar automáticamente el estado de la cita asociada a ATENDIDA. Se recomienda utilizar una transacción SQL para garantizar la consistencia de la operación.

7. Registro de medicamentos Campo

Descripción

ID

Identificador

Consulta

Consulta asociada

Medicamento

Medicamento seleccionado del catálogo

Dosis

Dosis indicada

Frecuencia

Frecuencia de administración

Duración

Duración del tratamiento

Indicaciones

Instrucciones adicionales

Una consulta podrá tener uno o varios medicamentos asociados.

8. Historial clínico · Mostrar datos generales del paciente y listado cronológico de consultas.

· Mostrar el médico y especialidad que atendieron cada consulta.

· Mostrar diagnósticos, medicamentos prescritos, observaciones y tratamientos.

· Permitir seleccionar una consulta anterior para consultar sus detalles y medicamentos.

4. Generación de reportes con JasperReports
1. Agenda diaria Fecha seleccionada; hora de las citas; nombre del paciente; nombre del médico; especialidad médica; estado de la cita.

2. Historial clínico del paciente Datos generales del paciente; médico y especialidad de cada consulta; fecha de las consultas; diagnósticos; tratamientos; medicamentos prescritos.

3. Resumen de consultas Periodo seleccionado; total de consultas realizadas; número de pacientes atendidos; consultas por médico; consultas por especialidad; citas canceladas y atendidas.

4. Receta médica Nombre del consultorio; nombre del médico; especialidad médica; nombre del paciente; fecha de consulta; lista de medicamentos prescritos; dosis; frecuencia; duración del tratamiento; indicaciones adicionales; espacio para firma del médico.

La receta deberá generarse a partir de la información registrada en la consulta y sus prescripciones, sin necesidad de capturar nuevamente los datos. Los reportes se generarán con información de SQLite, utilizando consultas SQL y parámetros cuando corresponda.

5. Consideraciones técnicas
1. Programación orientada a objetos · Utilizar clases para representar las entidades del sistema.

·	Aplicar encapsulamiento.

·	Utilizar herencia y polimorfismo cuando corresponda.

·	Establecer relaciones entre los objetos.

2. Archivos de propiedades Se deberá utilizar un archivo consultorio.properties para almacenar parámetros de configuración del consultorio y de la aplicación. Como mínimo, deberá incluir:

Parámetro

Descripción consultorio.nombre

Nombre del consultorio consultorio.horaInicio

Hora de inicio de la jornada de atención consultorio.horaFin

Hora de finalización de la jornada de atención consultorio.diasAtencion

Días de la semana en que se ofrecen consultas database.url

Ruta o ubicación de la base de datos SQLite consultorio.nombre=Consultorio Central consultorio.horaInicio=09:00 consultorio.horaFin=18:00 consultorio.diasAtencion=LUNES,MARTES,MIERCOLES,JUEVES,VIERNES database.url=jdbc:sqlite:./data/consultorio.db

· El sistema deberá leer estos valores al iniciar.

· La agenda deberá validar que las citas se encuentren dentro de los días y horarios establecidos.

· No se permitirán citas fuera del horario configurado.

· La ubicación de la base de datos deberá obtenerse del archivo de propiedades.

· Los parámetros deberán poder modificarse sin necesidad de recompilar la aplicación.

3. Interfaz gráfica
   ·	Desarrollar la aplicación utilizando JavaFX.

· Implementar formularios para captura y consulta de información.

·	Utilizar tablas para mostrar registros.

·	Incorporar validaciones y mensajes de confirmación.

4. Internacionalización · Incorporar al menos dos idiomas: español e inglés.

· El idioma inicial deberá determinarse automáticamente mediante Locale.getDefault() de la máquina donde se ejecute la aplicación.

· Utilizar archivos de recursos, por ejemplo messages_es.properties y messages_en.properties.

·	Traducir etiquetas, botones, menús y mensajes.

· Si el idioma del sistema operativo no está soportado, se utilizará español como idioma predeterminado.

No se requiere implementar un selector de idioma dentro de la aplicación.

5. Base de datos
   ·	Utilizar SQLite como sistema de almacenamiento.

· Implementar el patrón Singleton para administrar la conexión.

· Utilizar sentencias SQL para las operaciones CRUD.

· Implementar mecanismos de acceso a datos para las operaciones con la base de datos.

·	Utilizar la base de datos proporcionada.

· Obtener la ubicación de la base de datos desde el archivo .properties.

6. Generación de reportes
   ·	Utilizar JasperReports.

·	Diseñar los reportes mediante archivos .jrxml.

· Utilizar consultas SQL y parámetros para obtener la información.

· Permitir visualizar y exportar los reportes generados.

6. Base de datos proporcionada Se proporcionará una base de datos SQLite con la estructura necesaria para almacenar la información del consultorio. Incluirá usuarios y roles, pacientes, médicos, asistentes, catálogo de especialidades, citas, consultas, medicamentos y prescripciones. Los estudiantes deberán utilizar la estructura proporcionada y desarrollar las operaciones necesarias para interactuar con la información. No será necesario diseñar una nueva base de datos.

6.1 Modelo entidad–relación

PK: llave primaria. FK: llave foránea. Las cardinalidades se indican junto a las relaciones.

6.2 Catálogos representados mediante enteros
Campo

Valor

Significado usuarios.rol

1

Administrador usuarios.rol

2

Asistente usuarios.rol

3

Médico pacientes.sexo

1

Masculino pacientes.sexo

2

Femenino pacientes.sexo

3

Otro pacientes.sexo

4

No especificado citas.estado

1

Programada citas.estado

2

Atendida citas.estado

3

Cancelada activo

0

Inactivo activo

1

Activo

Los campos rol, sexo y estado se almacenan como INTEGER. En Java se recomienda representarlos mediante constantes o enumeraciones (enum) para evitar el uso de números mágicos.

7. Requisitos de entrega
1. Código fuente: proyecto completo desarrollado en Java, organizado y con sus clases y paquetes.

2. Base de datos: archivo SQLite proporcionado, incluyendo los registros utilizados para las pruebas.

3. Archivos de configuración: archivos .properties y demás recursos necesarios para el funcionamiento de la aplicación.

4. Archivos de reportes: archivos .jrxml correspondientes a los reportes implementados.

5. Despliegue del sistema: aplicación empaquetada y lista para ejecutarse en un equipo diferente al utilizado durante el desarrollo.

El despliegue deberá considerar:

· Incluir las bibliotecas necesarias para ejecutar la aplicación.

·	Configurar correctamente Java y JavaFX.

·	Incorporar JasperReports y sus dependencias.

· Mantener la base de datos y los archivos externos necesarios para el funcionamiento.

· Verificar que la aplicación pueda ejecutarse sin depender del entorno de desarrollo (IntelliJ IDEA).

La aplicación deberá entregarse funcional y deberá poder ejecutarse en un equipo distinto al utilizado para su desarrollo.

8. Criterios de evaluación Criterio

Ponderación

Diseño orientado a objetos

15%

Manejo de archivos de propiedades

10%

Interfaz gráfica JavaFX

15%

Internacionalización

5%

Base de datos SQLite y patrón Singleton

15%

Autenticación y manejo de roles

15%

Generación de reportes con JasperReports

10%

Funcionamiento, validaciones y manejo de excepciones

5%

Despliegue del sistema

10%

TOTAL

100%

Anexo A. Script de creación de la base de datos
Contiene la creación de tablas, llaves, restricciones, índices, triggers y datos iniciales de catálogos. La base de datos SQLite será proporcionada para el desarrollo del proyecto.

-- ============================================================

-- Sistema de administración de consultorio médico

-- Esquema SQLite para el proyecto integrador de POO en Java

-- ============================================================

PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

-- ------------------------------------------------------------

-- 1. Catálogo de especialidades médicas

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS especialidades ( id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL COLLATE NOCASE UNIQUE, descripcion TEXT,

activo	INTEGER NOT NULL DEFAULT 1

CHECK (activo IN (0, 1))

);

-- ------------------------------------------------------------

-- 2. Usuarios

-- Los roles se almacenan como enteros: 1 Administrador, 2 Asistente, 3 Medico.

-- specialty_id solo aplica a usuarios con rol MEDICO.

-- password_hash debe contener un hash seguro, nunca texto plano.

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS usuarios ( id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, telefono TEXT, correo TEXT, username TEXT NOT NULL COLLATE NOCASE UNIQUE, password_hash TEXT NOT NULL,

rol	INTEGER NOT NULL

CHECK (rol IN (1, 2, 3)), especialidad_id INTEGER,

activo	INTEGER NOT NULL DEFAULT 1

CHECK (activo IN (0, 1)), fecha_alta TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), FOREIGN KEY (especialidad_id)

REFERENCES especialidades(id)

ON UPDATE CASCADE

ON DELETE RESTRICT

);

CREATE INDEX IF NOT EXISTS idx_usuarios_rol

    ON usuarios(rol);

CREATE INDEX IF NOT EXISTS idx_usuarios_especialidad

    ON usuarios(especialidad_id);

-- ------------------------------------------------------------

-- 3. Pacientes

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS pacientes ( id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, fecha_nacimiento TEXT NOT NULL, -- Formato sugerido: YYYY-MM-DD

sexo	INTEGER NOT NULL

CHECK (sexo IN (1, 2, 3, 4)), telefono TEXT, correo TEXT,

fecha_registro	TEXT NOT NULL DEFAULT (date('now', 'localtime'))

);

CREATE INDEX IF NOT EXISTS idx_pacientes_nombre

    ON pacientes(nombre COLLATE NOCASE);

CREATE INDEX IF NOT EXISTS idx_pacientes_telefono

    ON pacientes(telefono);

-- ------------------------------------------------------------

-- 4. Citas

-- estado: 1 Programada, 2 Atendida, 3 Cancelada.

-- fecha_hora debe almacenarse en formato ISO: YYYY-MM-DD HH:MM

-- La validación de días y horario se realiza con consultorio.properties.

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS citas ( id INTEGER PRIMARY KEY AUTOINCREMENT, paciente_id INTEGER NOT NULL, medico_id INTEGER NOT NULL, asistente_id INTEGER NOT NULL, fecha_hora TEXT NOT NULL,

estado	INTEGER NOT NULL DEFAULT 1

CHECK (estado IN (1, 2, 3)), observaciones TEXT, FOREIGN KEY (paciente_id)

REFERENCES pacientes(id)

ON UPDATE CASCADE

ON DELETE RESTRICT, FOREIGN KEY (medico_id)

REFERENCES usuarios(id)

ON UPDATE CASCADE

ON DELETE RESTRICT, FOREIGN KEY (asistente_id)

REFERENCES usuarios(id)

ON UPDATE CASCADE

ON DELETE RESTRICT

);

CREATE INDEX IF NOT EXISTS idx_citas_fecha

    ON citas(fecha_hora);

CREATE INDEX IF NOT EXISTS idx_citas_paciente

    ON citas(paciente_id);

CREATE INDEX IF NOT EXISTS idx_citas_medico_fecha

    ON citas(medico_id, fecha_hora);

CREATE INDEX IF NOT EXISTS idx_citas_estado

    ON citas(estado);

-- Evita que un médico tenga dos citas en el mismo horario.

-- Las citas canceladas no bloquean el horario.

CREATE UNIQUE INDEX IF NOT EXISTS uq_citas_medico_horario_activo

ON citas(medico_id, fecha_hora)

    WHERE estado <> 'CANCELADA';

-- ------------------------------------------------------------

-- 5. Catálogo de medicamentos

-- Se proporciona como catálogo para seleccionar medicamentos

-- al elaborar una prescripción.

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS medicamentos ( id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL COLLATE NOCASE UNIQUE, descripcion TEXT,

activo	INTEGER NOT NULL DEFAULT 1

CHECK (activo IN (0, 1))

);

-- ------------------------------------------------------------

-- 6. Consultas médicas

-- Cada consulta corresponde a una cita. La restricción UNIQUE

-- impide registrar más de una consulta para la misma cita.

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS consultas ( id INTEGER PRIMARY KEY AUTOINCREMENT, cita_id INTEGER NOT NULL UNIQUE, paciente_id INTEGER NOT NULL, medico_id INTEGER NOT NULL, fecha TEXT NOT NULL DEFAULT (date('now', 'localtime')), sintomas TEXT, diagnostico TEXT NOT NULL, observaciones TEXT, tratamiento TEXT, FOREIGN KEY (cita_id)

REFERENCES citas(id)

ON UPDATE CASCADE

ON DELETE RESTRICT, FOREIGN KEY (paciente_id)

REFERENCES pacientes(id)

ON UPDATE CASCADE

ON DELETE RESTRICT, FOREIGN KEY (medico_id)

REFERENCES usuarios(id)

ON UPDATE CASCADE

ON DELETE RESTRICT

);

CREATE INDEX IF NOT EXISTS idx_consultas_paciente_fecha

    ON consultas(paciente_id, fecha);

CREATE INDEX IF NOT EXISTS idx_consultas_medico_fecha

    ON consultas(medico_id, fecha);

-- ------------------------------------------------------------

-- 7. Prescripciones

-- Una consulta puede incluir varios medicamentos.

-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS prescripciones ( id INTEGER PRIMARY KEY AUTOINCREMENT, consulta_id INTEGER NOT NULL, medicamento_id INTEGER NOT NULL, dosis TEXT NOT NULL, frecuencia TEXT NOT NULL, duracion TEXT NOT NULL, indicaciones TEXT, FOREIGN KEY (consulta_id)

REFERENCES consultas(id)

ON UPDATE CASCADE

ON DELETE RESTRICT, FOREIGN KEY (medicamento_id)

REFERENCES medicamentos(id)

ON UPDATE CASCADE

ON DELETE RESTRICT

);

CREATE INDEX IF NOT EXISTS idx_prescripciones_consulta

    ON prescripciones(consulta_id);

-- ------------------------------------------------------------

-- 8. Datos iniciales del catálogo de especialidades

-- El administrador podrá mantener este catálogo desde la app.

-- ------------------------------------------------------------

INSERT OR IGNORE INTO especialidades (nombre, descripcion) VALUES

('Medicina general', 'Atención médica general'), ('Pediatría', 'Atención médica de niñas y niños'), ('Cardiología', 'Especialidad del corazón y sistema circulatorio'), ('Dermatología', 'Especialidad de piel, cabello y uñas'), ('Ginecología', 'Salud del sistema reproductor femenino'),     ('Oftalmología', 'Salud de los ojos y la visión');

-- ------------------------------------------------------------

-- 9. Datos iniciales del catálogo de medicamentos

-- Son ejemplos para pruebas académicas; pueden modificarse.

-- ------------------------------------------------------------

INSERT OR IGNORE INTO medicamentos (nombre, descripcion) VALUES

('Paracetamol', 'Medicamento de ejemplo para pruebas'), ('Ibuprofeno', 'Medicamento de ejemplo para pruebas'), ('Loratadina', 'Medicamento de ejemplo para pruebas'),     ('Amoxicilina', 'Medicamento de ejemplo para pruebas');

COMMIT;