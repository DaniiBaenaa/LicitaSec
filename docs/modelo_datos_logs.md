# Modelo de datos y logs - LicitaSec

Grupo 14 - AA1.2
18/12/2026

## 1. Bases de datos

Para esta segunda entrega hemos separado los datos
de la aplicación de los registros de auditoría,
tal y como se pide en el requisito R07.

Estamos utilizando PostgreSQL 16.4 con Docker y
hemos creado dos bases de datos:

- licitasec_app: guarda los datos de la aplicación.
- licitasec_audit: guarda los registros de auditoría.

Cada base de datos tiene su propio usuario SQL
y sus propios permisos.

El frontend no tiene acceso directo a ninguna
de las dos bases de datos, sino que realiza
las peticiones a través de la API de Spring Boot.

Para crear las bases de datos, los usuarios SQL,
las tablas y los datos de prueba utilizamos
el archivo database/init.sql.

Este archivo se ejecuta la primera vez que se
inicializa el volumen de PostgreSQL.

### 1.1. Conexión desde el backend

Para gestionar las conexiones a las dos bases
de datos hemos utilizado el archivo
DataSourceConfig.java.

Dentro de este archivo hemos configurado dos
DataSource y dos JdbcTemplate independientes.

| Base de datos | DataSource | JdbcTemplate |
|---|---|---|
| licitasec_app | appDataSource | appJdbcTemplate |
| licitasec_audit | auditDataSource | auditJdbcTemplate |

Utilizamos appJdbcTemplate para consultar y
modificar los datos de la aplicación.

Para insertar y consultar los registros de
auditoría utilizamos auditJdbcTemplate.

De esta forma cada operación se realiza
utilizando la conexión y los permisos que
le corresponden.

## 2. Base de datos de la aplicación (D1)

Nombre: licitasec_app

Usuario: app_user

Actualmente tenemos tres tablas:

- usuarios
- convocatorias
- expedientes

### 2.1. Tabla usuarios

En esta tabla guardamos la información de los
usuarios y el rol que tiene cada uno dentro
de la aplicación.

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Clave primaria |
| nif_cif | VARCHAR(20) | Identificador único del usuario |
| email | VARCHAR(100) | Correo electrónico único |
| password_hash | VARCHAR(255) | Hash de la contraseña |
| rol | VARCHAR(20) | CLIENTE, GESTOR o ADMIN |
| activo | BOOLEAN | Indica si la cuenta está activa |

Los campos nif_cif y email tienen una restricción
UNIQUE para evitar que se puedan registrar
dos usuarios con el mismo identificador o
correo electrónico.

También hemos utilizado una restricción CHECK
para limitar los valores que puede tener el
campo rol.

```sql
CHECK (rol IN ('CLIENTE', 'GESTOR', 'ADMIN'))
```

El campo activo tiene el valor TRUE por defecto.

Durante el inicio de sesión comprobamos que
el usuario esté activo antes de permitirle
acceder a la aplicación.

Las contraseñas se almacenan mediante hashes
BCrypt y no se guardan en texto plano dentro
de la tabla usuarios.

Actualmente tenemos un usuario ficticio de
cada rol para realizar las pruebas.

| ID | Correo electrónico | Rol |
|---|---|---|
| 1 | empresa@licitasec.local | CLIENTE |
| 2 | tecnico@licitasec.local | GESTOR |
| 3 | admin@licitasec.local | ADMIN |

### 2.2. Tabla convocatorias

En esta tabla guardamos las convocatorias que
posteriormente mostramos en el frontend.

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Clave primaria |
| titulo | VARCHAR(200) | Título de la convocatoria |
| descripcion | TEXT | Descripción de la convocatoria |
| presupuesto_max | NUMERIC(12,2) | Presupuesto máximo |
| fecha_limite | TIMESTAMP | Fecha y hora límite |
| estado | VARCHAR(30) | Estado de la convocatoria |

El campo estado tiene el valor ABIERTA por
defecto.

Para almacenar el presupuesto hemos utilizado
NUMERIC(12,2), ya que estamos trabajando con
importes económicos y necesitamos guardar
los valores con dos decimales.

Inicialmente hemos introducido dos convocatorias
de prueba mediante el archivo init.sql.

Posteriormente hemos creado una tercera
convocatoria desde el panel del administrador
para comprobar que se guarda correctamente
en PostgreSQL.

Las convocatorias que tenemos en nuestro entorno
de pruebas son las siguientes:

| ID | Convocatoria | Presupuesto | Fecha límite |
|---|---|---|---|
| 1 | Suministro de servidores seguros 2027 | 120.000 € | 15/02/2027 |
| 2 | Auditoría de seguridad red municipal | 45.000 € | 30/01/2027 |
| 3 | Renovación del sistema de seguridad perimetral | 75.000 € | 28/02/2027 |

### 2.3. Tabla expedientes

En esta tabla guardamos las propuestas que
presentan los clientes para las diferentes
convocatorias.

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Clave primaria |
| convocatoria_id | INT | Identificador de la convocatoria |
| empresa_id | INT | Identificador del cliente |
| gestor_id | INT | Identificador del gestor asignado |
| resumen | TEXT | Resumen de la propuesta |
| importe_ofertado | NUMERIC(12,2) | Importe ofertado por el cliente |
| estado | VARCHAR(30) | Estado actual del expediente |
| fecha_creacion | TIMESTAMP | Fecha y hora de presentación |

El campo gestor_id puede ser nulo, ya que
cuando un cliente presenta un expediente
todavía puede no tener un gestor asignado.

El campo estado tiene el valor PRESENTADO
por defecto.

La fecha de creación se establece automáticamente
mediante CURRENT_TIMESTAMP.

También hemos utilizado una restricción CHECK
para limitar los estados que puede tener
un expediente.

```sql
CHECK (
    estado IN (
        'PRESENTADO',
        'EN_EVALUACION',
        'ADJUDICADO',
        'DENEGADO'
    )
)
```

De esta forma evitamos que se pueda guardar
en PostgreSQL un estado diferente de los que
hemos definido.

### 2.4. Relaciones entre las tablas

Para relacionar las diferentes tablas hemos
utilizado claves foráneas.

| Tabla | Campo | Referencia |
|---|---|---|
| expedientes | convocatoria_id | convocatorias(id) |
| expedientes | empresa_id | usuarios(id) |
| expedientes | gestor_id | usuarios(id) |

Las relaciones que tenemos actualmente son
las siguientes:

- Una convocatoria puede tener varios expedientes.
- Un cliente puede presentar varios expedientes.
- Un gestor puede tener varios expedientes asignados.
- Cada expediente pertenece a una convocatoria.
- Cada expediente pertenece a un cliente.
- Cada expediente puede tener un gestor asignado.

Las claves foráneas que hemos definido en
el archivo init.sql son:

```sql
convocatoria_id INT NOT NULL
    REFERENCES convocatorias(id),

empresa_id INT NOT NULL
    REFERENCES usuarios(id),

gestor_id INT
    REFERENCES usuarios(id)
```

Con estas relaciones evitamos que se pueda
guardar un expediente asociado a una convocatoria
o a un usuario que no existe.

Las comprobaciones relacionadas con el rol
de cada usuario las realizamos desde el backend.

### 2.5. Estados de los expedientes

Para gestionar los expedientes hemos definido
cuatro estados.

| Estado | Descripción |
|---|---|
| PRESENTADO | El cliente ha presentado la propuesta |
| EN_EVALUACION | El gestor ha iniciado la evaluación |
| ADJUDICADO | La propuesta ha sido adjudicada |
| DENEGADO | La propuesta ha sido denegada |

Los cambios de estado permitidos son:

| Estado inicial | Nuevo estado |
|---|---|
| PRESENTADO | EN_EVALUACION |
| EN_EVALUACION | ADJUDICADO |
| EN_EVALUACION | DENEGADO |

Una vez que un expediente se encuentra en
estado ADJUDICADO o DENEGADO, no permitimos
realizar más cambios de estado.

La restricción CHECK de PostgreSQL comprueba
que el estado introducido sea válido.

Para comprobar que se respetan los cambios
de estado permitidos hemos implementado
también las validaciones correspondientes
en ExpedienteController.java.

## 3. Base de datos de auditoría (D3)

Nombre: licitasec_audit

Usuario: audit_user

Esta base de datos la utilizamos para guardar
los eventos que ocurren dentro de la aplicación.

Actualmente tenemos una tabla llamada
logs_auditoria.

### 3.1. Tabla logs_auditoria

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Identificador del registro |
| fecha_hora | TIMESTAMP | Fecha y hora del evento |
| accion | VARCHAR(100) | Acción que se ha realizado |
| resultado | VARCHAR(30) | Resultado de la acción |
| request_id | VARCHAR(64) | Identificador asociado al evento |
| actor_id | VARCHAR(50) | Usuario que realiza la acción |
| recurso_id | VARCHAR(50) | Recurso afectado |

Los campos actor_id y recurso_id pueden ser
nulos, ya que no todas las acciones tienen
necesariamente un usuario identificado o
un recurso asociado.

El resto de campos son obligatorios.

El identificador se genera automáticamente
y la fecha y hora se establecen por defecto
mediante CURRENT_TIMESTAMP.

### 3.2. Relación con la base de datos de la aplicación

Como los registros de auditoría se encuentran
en una base de datos diferente, no hemos
utilizado claves foráneas entre las tablas
de licitasec_app y licitasec_audit.

Para relacionar los eventos utilizamos los
campos actor_id, recurso_id y accion.

Por ejemplo, cuando un cliente presenta
un expediente guardamos el identificador
del cliente en actor_id y el identificador
del expediente creado en recurso_id.

También tenemos que tener en cuenta el tipo
de acción, ya que una convocatoria y un
expediente pueden tener el mismo identificador.

### 3.3. Generación de los registros

Para generar los registros de auditoría hemos
creado el archivo AuditService.java.

Cuando realizamos una operación que queremos
registrar, llamamos al método registrar con
los siguientes parámetros:

- accion
- resultado
- actorId
- recursoId

Dentro de este método generamos un identificador
mediante UUID.

```java
String requestId = UUID.randomUUID().toString();
```

Después realizamos la siguiente consulta
mediante auditJdbcTemplate:

```sql
INSERT INTO logs_auditoria (
    accion,
    resultado,
    request_id,
    actor_id,
    recurso_id
)
VALUES (?, ?, ?, ?, ?);
```

Utilizamos una consulta parametrizada para
introducir los valores correspondientes
a cada evento.

Actualmente generamos un UUID nuevo cada vez
que llamamos al método registrar.

Por este motivo, si una misma petición genera
varios eventos, cada uno puede tener un
request_id diferente.

### 3.4. Consulta de los registros

Para consultar los registros utilizamos el
método listarLogs de AuditService.java.

La consulta que realizamos es la siguiente:

```sql
SELECT id, fecha_hora, accion, resultado,
       request_id, actor_id, recurso_id
FROM logs_auditoria
ORDER BY fecha_hora DESC
LIMIT 100;
```

Actualmente mostramos los últimos 100 registros
ordenados desde el más reciente al más antiguo.

Desde el frontend podemos consultar estos
registros mediante el panel del administrador.

El endpoint que utilizamos es:

GET /api/audit/logs

Únicamente los usuarios con el rol ADMIN
tienen permiso para realizar esta consulta
desde la API.

## 4. Permisos de las bases de datos

Hemos configurado los permisos para que cada
usuario SQL solo pueda conectarse a su propia
base de datos dentro de las dos que hemos
creado para LicitaSec.

Para ello, en el archivo database/init.sql
hemos revocado los permisos de PUBLIC sobre
ambas bases de datos.

```sql
REVOKE ALL ON DATABASE licitasec_app FROM PUBLIC;
REVOKE ALL ON DATABASE licitasec_audit FROM PUBLIC;
```

Después hemos asignado los permisos de conexión
correspondientes a cada usuario.

```sql
GRANT CONNECT ON DATABASE licitasec_app TO app_user;
GRANT CONNECT ON DATABASE licitasec_audit TO audit_user;
```

Los permisos que hemos configurado son los
siguientes:

| Permiso | app_user | audit_user |
|---|---|---|
| Acceso a licitasec_app | Sí | No |
| Acceso a licitasec_audit | No | Sí |
| SELECT en sus tablas | Sí | Sí |
| INSERT en sus tablas | Sí | Sí |
| UPDATE en sus tablas | Sí | No |
| DELETE en sus tablas | Sí | No |

También hemos asignado los permisos necesarios
sobre los esquemas y las secuencias.

### 4.1. Permisos de app_user

El usuario app_user puede realizar las siguientes
operaciones sobre las tablas de licitasec_app:

- SELECT
- INSERT
- UPDATE
- DELETE

Estos permisos permiten al backend consultar
y gestionar los datos de la aplicación.

El usuario app_user no tiene permiso para
conectarse a licitasec_audit.

### 4.2. Permisos de audit_user

El usuario audit_user puede realizar las
siguientes operaciones sobre logs_auditoria:

- SELECT
- INSERT

No hemos concedido permisos de UPDATE ni
DELETE sobre esta tabla.

Esto nos permite reducir el riesgo de que
se modifiquen o eliminen los registros de
auditoría desde la aplicación.

También hemos comprobado que audit_user no
puede conectarse a licitasec_app.

Esto no significa que los logs sean completamente
inmutables, ya que un administrador de PostgreSQL
podría modificarlos.

### 4.3. Permisos por defecto

También hemos utilizado ALTER DEFAULT PRIVILEGES
para que las nuevas tablas y secuencias creadas
por el usuario que ejecuta el script reciban
los permisos correspondientes.

De esta forma podemos mantener la configuración
de permisos cuando añadamos nuevas tablas
utilizando el mismo usuario SQL de creación.

## 5. Formato de los logs

Actualmente hemos implementado el registro
automático de diferentes eventos de la aplicación.

Los valores que utilizamos en el campo accion
son los siguientes:

| Acción | Descripción |
|---|---|
| LOGIN | Intento de inicio de sesión |
| CREAR_CONVOCATORIA | Creación de una convocatoria |
| CREAR_EXPEDIENTE | Presentación de un expediente |
| CAMBIO_ESTADO | Cambio de estado rechazado o con conflicto |
| CAMBIO_ESTADO_EN_EVALUACION | Inicio de la evaluación |
| CAMBIO_ESTADO_ADJUDICADO | Adjudicación del expediente |
| CAMBIO_ESTADO_DENEGADO | Denegación del expediente |

Para el campo resultado utilizamos los
siguientes valores:

| Resultado | Descripción |
|---|---|
| OK | Operación realizada correctamente |
| FAIL | Operación fallida |
| DENIED | Operación rechazada |
| CONFLICT | Conflicto durante una modificación |

Estos valores los asignamos desde el backend
dependiendo del resultado de cada operación.

### 5.1. Inicio de sesión

Cuando un usuario intenta iniciar sesión,
registramos el resultado de la operación.

Si las credenciales son correctas utilizamos:

- accion: LOGIN
- resultado: OK

Si las credenciales son incorrectas o la
cuenta está desactivada utilizamos:

- accion: LOGIN
- resultado: FAIL

Cuando el usuario existe guardamos su
identificador en actor_id.

Si el correo introducido no pertenece a
ningún usuario registrado, actualmente
guardamos el correo introducido en actor_id.

En ambos casos recurso_id tiene el valor NULL.

### 5.2. Creación de convocatorias

Cuando un administrador crea una convocatoria,
guardamos su identificador y el identificador
de la convocatoria que se acaba de crear.

Durante las pruebas hemos obtenido el
siguiente registro:

| Campo | Valor |
|---|---|
| id | 16 |
| accion | CREAR_CONVOCATORIA |
| resultado | OK |
| actor_id | 3 |
| recurso_id | 3 |

En este caso el administrador con identificador
3 ha creado la convocatoria número 3.

### 5.3. Presentación de expedientes

Cuando un cliente presenta un expediente,
guardamos el identificador del cliente y
el identificador del expediente creado.

Uno de los registros obtenidos durante las
pruebas ha sido el siguiente:

| Campo | Valor |
|---|---|
| id | 23 |
| fecha_hora | 2026-12-18 22:06:35.88516 |
| accion | CREAR_EXPEDIENTE |
| resultado | OK |
| request_id | 78a144b4-102a-4e65-95db-c23c52416c0a |
| actor_id | 1 |
| recurso_id | 3 |

En este caso el cliente con identificador 1
ha presentado el expediente número 3.

### 5.4. Cambios de estado

Cuando un gestor modifica el estado de un
expediente, guardamos el identificador del
gestor y el identificador del expediente.

También registramos los intentos de realizar
transiciones de estado que no están permitidas
y los intentos de modificar un expediente
asignado a otro gestor.

Durante las pruebas hemos obtenido los
siguientes registros:

| ID | Acción | Resultado | Actor | Recurso |
|---|---|---|---|---|
| 25 | CAMBIO_ESTADO | DENIED | 2 | 3 |
| 26 | CAMBIO_ESTADO_EN_EVALUACION | OK | 2 | 3 |
| 27 | CAMBIO_ESTADO_DENEGADO | OK | 2 | 3 |

El primer registro corresponde al intento
de pasar directamente del estado PRESENTADO
al estado ADJUDICADO.

El segundo corresponde al inicio de la
evaluación del expediente.

El último corresponde a la denegación
del expediente por parte del gestor.

En este último caso el resultado es OK,
ya que el gestor ha podido realizar correctamente
la operación de denegar la propuesta.

## 6. Información sensible en los logs

Para evitar almacenar información innecesaria
en los registros de auditoría, no incluimos
los siguientes datos en las llamadas que
realizamos desde los controladores:

- Contraseñas.
- Hashes de contraseñas.
- Tokens de autenticación.
- Credenciales de las bases de datos.
- Cuerpos completos de las peticiones HTTP.
- Contenido completo de las propuestas.

Utilizamos los identificadores de los usuarios
y de los recursos para poder relacionar
los diferentes eventos.

Actualmente, cuando se intenta iniciar sesión
con un correo que no existe, se registra el
correo introducido.

Nos queda revisar si es necesario almacenar
este dato o si podemos sustituirlo por un
identificador que permita realizar las
comprobaciones sin guardar el correo completo.

## 7. Pruebas realizadas

Hemos realizado las pruebas desde Ubuntu
utilizando WSL 2 en Windows, Docker Desktop
y Visual Studio Code.

### 7.1. Conexión a las bases de datos

Hemos comprobado que app_user puede conectarse
a licitasec_app y que audit_user puede conectarse
a licitasec_audit.

Las dos conexiones se han realizado correctamente.

Evidencia: [Conexión a las bases de datos](evidencias/01_bases_datos.png).

### 7.2. Aislamiento de las bases de datos

Para comprobar que los permisos están bien
configurados, hemos intentado acceder a la base
de datos contraria con cada usuario.

Primero hemos intentado acceder a la base de
datos de auditoría mediante app_user.

```bash
docker compose exec -T postgres psql -U app_user -d licitasec_audit -c "SELECT COUNT(*) FROM logs_auditoria;"
```

Después hemos intentado acceder a la base de
datos de la aplicación mediante audit_user.

```bash
docker compose exec -T postgres psql -U audit_user -d licitasec_app -c "SELECT COUNT(*) FROM usuarios;"
```

Hemos obtenido los siguientes resultados:

| Usuario | Base de datos | Resultado |
|---|---|---|
| app_user | licitasec_app | Acceso permitido |
| app_user | licitasec_audit | Acceso denegado |
| audit_user | licitasec_audit | Acceso permitido |
| audit_user | licitasec_app | Acceso denegado |

PostgreSQL ha rechazado las conexiones cruzadas
por falta del permiso CONNECT.

El mensaje que hemos obtenido ha sido:

```text
DETAIL: User does not have CONNECT privilege.
```

Con esta prueba hemos comprobado que los usuarios
no pueden acceder a la otra base de datos.

Evidencia: [Aislamiento SQL](evidencias/02_aislamiento_sql.png).

### 7.3. Permisos de auditoría

También hemos querido comprobar que el usuario
audit_user tiene los permisos que hemos definido
en el script de inicialización de PostgreSQL.

Para ello hemos utilizado la función
has_table_privilege sobre la tabla logs_auditoria.

La consulta que hemos realizado es la siguiente:

```sql
SELECT
    has_table_privilege(
        'audit_user',
        'logs_auditoria',
        'SELECT'
    ) AS lectura,
    has_table_privilege(
        'audit_user',
        'logs_auditoria',
        'INSERT'
    ) AS insercion,
    has_table_privilege(
        'audit_user',
        'logs_auditoria',
        'UPDATE'
    ) AS modificacion,
    has_table_privilege(
        'audit_user',
        'logs_auditoria',
        'DELETE'
    ) AS eliminacion;
```

Los resultados obtenidos han sido:

| Operación | Resultado esperado | Resultado obtenido |
|---|---|---|
| SELECT | Permitido | Permitido (t) |
| INSERT | Permitido | Permitido (t) |
| UPDATE | Denegado | Denegado (f) |
| DELETE | Denegado | Denegado (f) |

El resultado ha sido el esperado.

El usuario de auditoría tiene permisos para
consultar e insertar registros, pero no para
modificarlos ni eliminarlos mediante UPDATE
o DELETE.

También hemos comprobado las operaciones de
inserción y consulta mediante el funcionamiento
de la aplicación.

Nos queda realizar las comprobaciones de
modificación y eliminación mediante operaciones
SQL controladas.

Evidencia: [Permisos de auditoría](evidencias/09_permisos_auditoria.png).

### 7.4. Conexión entre React, Spring Boot y PostgreSQL

Hemos comprobado que el endpoint
GET /api/convocatorias devuelve las convocatorias
que tenemos guardadas en la base de datos.

El controlador ConvocatoriaController utiliza
ConvocatoriaRepository para obtener los datos.

El repositorio realiza una consulta SQL mediante
JdbcTemplate utilizando appJdbcTemplate.

Para comprobar directamente los datos desde
PostgreSQL hemos utilizado la siguiente consulta:

```sql
SELECT id, titulo, descripcion, presupuesto_max,
       fecha_limite, estado
FROM convocatorias
ORDER BY id;
```

Inicialmente hemos realizado esta comprobación
con las dos convocatorias de prueba.

Posteriormente hemos repetido la consulta
después de crear una nueva convocatoria desde
el panel del administrador.

Los datos obtenidos coinciden con los que
aparecen en el frontend y con los que devuelve
la API.

Evidencias:

- [Consulta SQL](evidencias/03_consulta_sql.png).
- [Respuesta de la API](evidencias/04_api_rest.png).
- [Funcionamiento del frontend](evidencias/05_frontend.png).

### 7.5. Gestión de errores

Para comprobar qué ocurre cuando falla la conexión,
hemos detenido el backend y hemos intentado
actualizar las convocatorias desde la web.

La aplicación ha mostrado un mensaje de error
sin mostrar detalles internos del servidor.

Después hemos vuelto a arrancar Spring Boot y
hemos comprobado que las convocatorias vuelven
a aparecer correctamente sin tener que reiniciar
el frontend.

Evidencias:

- [Error de conexión](evidencias/06_error_conexion.png).
- [Recuperación de la conexión](evidencias/07_recuperacion.png).

### 7.6. Comprobación y compilación del frontend

Hemos ejecutado npm run lint y npm run build
para comprobar que no tenemos errores de
análisis estático ni de compilación.

Los dos comandos se han ejecutado correctamente.

Evidencia: [Compilación del frontend](evidencias/08_compilacion.png).

### 7.7. Persistencia de los expedientes

Antes de presentar un nuevo expediente hemos
consultado los registros que teníamos guardados
en la base de datos licitasec_app.

```sql
SELECT id, convocatoria_id, empresa_id,
       importe_ofertado, estado
FROM expedientes
ORDER BY id;
```

Inicialmente hemos obtenido los siguientes
resultados:

| ID | Convocatoria | Empresa | Importe | Estado |
|---|---|---|---|---|
| 1 | 1 | 1 | 110.000 € | ADJUDICADO |
| 2 | 2 | 1 | 38.500 € | PRESENTADO |

Después hemos presentado un nuevo expediente
con un importe de 98.500 euros para la
convocatoria número 1.

Al volver a realizar la consulta hemos obtenido
los siguientes resultados:

| ID | Convocatoria | Empresa | Importe | Estado |
|---|---|---|---|---|
| 1 | 1 | 1 | 110.000 € | ADJUDICADO |
| 2 | 2 | 1 | 38.500 € | PRESENTADO |
| 3 | 1 | 1 | 98.500 € | PRESENTADO |

De esta forma hemos comprobado que el nuevo
expediente se ha guardado correctamente y
que se mantienen los expedientes anteriores.

### 7.8. Comprobación de la trazabilidad

Una vez creado el expediente número 3 hemos
consultado la base de datos licitasec_audit
para comprobar que también se había generado
el registro correspondiente.

```sql
SELECT id, fecha_hora, accion, resultado,
       actor_id, recurso_id, request_id
FROM logs_auditoria
WHERE accion = 'CREAR_EXPEDIENTE'
ORDER BY id DESC;
```

Hemos comprobado que el último registro
correspondía al expediente que acabábamos
de presentar.

| Campo | Resultado obtenido |
|---|---|
| accion | CREAR_EXPEDIENTE |
| resultado | OK |
| actor_id | 1 |
| recurso_id | 3 |

El identificador del recurso coincide con
el identificador del expediente almacenado
en licitasec_app.

### 7.9. Comprobación de una transición no permitida

Hemos intentado modificar directamente el
estado del expediente número 3 de PRESENTADO
a ADJUDICADO.

El backend ha devuelto un código HTTP 400
con el siguiente mensaje:

```json
{
  "error": "La transición de estado no está permitida."
}
```

Después hemos consultado el expediente
directamente desde PostgreSQL.

```sql
SELECT id, estado, gestor_id
FROM expedientes
WHERE id = 3;
```

El resultado obtenido ha sido:

| ID | Estado | Gestor |
|---|---|---|
| 3 | PRESENTADO | NULL |

Hemos comprobado que el estado no ha cambiado
y que tampoco se ha asignado ningún gestor.

Después hemos consultado los registros de
auditoría.

```sql
SELECT id, fecha_hora, accion, resultado,
       actor_id, recurso_id
FROM logs_auditoria
WHERE resultado = 'DENIED'
ORDER BY id DESC
LIMIT 3;
```

El resultado obtenido ha sido:

| ID | Acción | Resultado | Actor | Recurso |
|---|---|---|---|---|
| 25 | CAMBIO_ESTADO | DENIED | 2 | 3 |

Con esta prueba hemos comprobado que el
intento rechazado también queda registrado
en la base de datos de auditoría.

### 7.10. Comprobación de los cambios de estado permitidos

Después de realizar la prueba anterior hemos
iniciado la evaluación del expediente número 3.

El backend ha devuelto un código HTTP 200.

```json
{
  "estado": "EN_EVALUACION",
  "id": 3
}
```

Posteriormente hemos denegado el expediente
y hemos obtenido la siguiente respuesta:

```json
{
  "estado": "DENEGADO",
  "id": 3
}
```

Para comprobar los datos finales hemos
realizado la siguiente consulta:

```sql
SELECT id, convocatoria_id, empresa_id,
       gestor_id, importe_ofertado, estado
FROM expedientes
ORDER BY id;
```

Los resultados obtenidos han sido:

| ID | Convocatoria | Empresa | Gestor | Importe | Estado |
|---|---|---|---|---|---|
| 1 | 1 | 1 | 2 | 110.000 € | ADJUDICADO |
| 2 | 2 | 1 | NULL | 38.500 € | PRESENTADO |
| 3 | 1 | 1 | 2 | 98.500 € | DENEGADO |

También hemos consultado los registros de
auditoría relacionados con el expediente.

```sql
SELECT id, fecha_hora, accion, resultado,
       actor_id, recurso_id
FROM logs_auditoria
WHERE recurso_id = '3'
AND (
    accion = 'CREAR_EXPEDIENTE'
    OR accion LIKE 'CAMBIO_ESTADO%'
)
ORDER BY id;
```

Los eventos correspondientes a este expediente
son los siguientes:

| ID | Acción | Resultado | Actor | Recurso |
|---|---|---|---|---|
| 23 | CREAR_EXPEDIENTE | OK | 1 | 3 |
| 25 | CAMBIO_ESTADO | DENIED | 2 | 3 |
| 26 | CAMBIO_ESTADO_EN_EVALUACION | OK | 2 | 3 |
| 27 | CAMBIO_ESTADO_DENEGADO | OK | 2 | 3 |

Finalmente hemos iniciado sesión como cliente
y hemos comprobado que el expediente aparece
en el apartado Mis expedientes con el estado
DENEGADO.

De esta forma hemos comprobado que los datos
coinciden entre la aplicación, la base de datos
principal y los registros de auditoría.

## 8. Problemas encontrados

### 8.1. Configuración del entorno

Durante la configuración del entorno hemos
tenido algunos problemas con los permisos
de Docker en Ubuntu y con los saltos de línea
de Windows.

Hemos solucionado el acceso a Docker añadiendo
nuestro usuario al grupo correspondiente.

También hemos convertido los saltos de línea
del archivo mvnw a LF para poder ejecutar
el backend desde Linux.

La corrección definitiva de los saltos de
línea queda pendiente de coordinar entre
los dos.

### 8.2. Nombre de los campos

Otro problema que hemos encontrado durante
el desarrollo del frontend ha sido el nombre
del campo del presupuesto.

Inicialmente utilizábamos presupuestoMaximo,
pero al consultar la respuesta real de la API
hemos visto que el campo se llamaba presupuestoMax.

Hemos adaptado el frontend para que utilice
los mismos nombres que devuelve el backend.

También hemos tenido en cuenta que los campos
de los expedientes mantienen los nombres
utilizados en PostgreSQL, como convocatoria_id
e importe_ofertado.

### 8.3. Contraseñas de los usuarios de prueba

Inicialmente habíamos introducido hashes
ficticios en la tabla usuarios.

Al implementar el inicio de sesión hemos
tenido que sustituirlos por hashes BCrypt
válidos para poder realizar las pruebas
con los tres perfiles.

También hemos actualizado el archivo init.sql
para que los usuarios de demostración se creen
con los hashes correspondientes.

Nos queda comprobar el funcionamiento de este
script desde una instalación limpia.

### 8.4. Identificador del recurso de auditoría

Durante la revisión del código hemos detectado
que al presentar un expediente se estaba
registrando el identificador de la convocatoria
en lugar del identificador del expediente
que se acababa de crear.

Para solucionarlo hemos modificado la consulta
de inserción utilizando RETURNING id.

De esta forma obtenemos el identificador
generado por PostgreSQL y podemos utilizarlo
al registrar el evento de auditoría.

Después hemos comprobado que el identificador
del expediente número 3 coincide en las dos
bases de datos.

## 9. Estado actual del proyecto

Para el hito del 18 de diciembre hemos conseguido:

- Crear las dos bases de datos SQL.
- Crear usuarios SQL independientes.
- Configurar los permisos de cada usuario.
- Comprobar el aislamiento entre las bases de datos.
- Comprobar los permisos del usuario de auditoría.
- Configurar las dos conexiones desde Spring Boot.
- Crear la tabla usuarios.
- Crear la tabla convocatorias.
- Crear la tabla expedientes.
- Crear la tabla logs_auditoria.
- Configurar las claves primarias y foráneas.
- Configurar las restricciones de los estados.
- Almacenar las contraseñas mediante BCrypt.
- Implementar el inicio y cierre de sesión.
- Implementar los permisos según el rol.
- Registrar automáticamente eventos de auditoría.
- Comprobar la persistencia de los expedientes.
- Comprobar los cambios de estado.
- Comprobar el registro de operaciones rechazadas.
- Comprobar la trazabilidad de un expediente.
- Conectar el frontend con el backend.
- Mostrar los datos de PostgreSQL en React.
- Comprobar la gestión de errores de conexión.
- Compilar el frontend sin errores.
- Completar el primer ciclo TDD.
- Ejecutar las 16 pruebas automáticas del backend.

## 10. Tareas pendientes

Para las siguientes entregas nos queda:

- Sacar las credenciales SQL del código fuente.
- Revisar los permisos necesarios para cada tabla.
- Revisar la exposición del puerto de PostgreSQL.
- Definir la zona horaria de los registros.
- Revisar los datos personales almacenados en los logs.
- Revisar la utilización de request_id para relacionar
  diferentes eventos de una misma petición.
- Comprobar los permisos de auditoría mediante
  operaciones controladas de modificación y borrado.
- Realizar pruebas con diferentes clientes y gestores.
- Comprobar las modificaciones simultáneas de expedientes.
- Completar el modelo de datos para la gestión de archivos.
- Implementar el control criptográfico.
- Realizar el segundo ciclo TDD.
- Ampliar las pruebas de seguridad.
- Comprobar la ejecución desde un clon limpio
  del repositorio.