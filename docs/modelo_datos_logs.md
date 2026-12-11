
# Modelo de datos y logs - LicitaSec

Grupo 14 - AA1.2
11/12/2026

## 1. Bases de datos

Para esta segunda entrega hemos separado los datos de
la aplicación de los registros de auditoría, tal y
como se pide en el requisito R07.

Estamos utilizando PostgreSQL 16.4 con Docker y
hemos creado dos bases de datos:

- licitasec_app: guarda los datos de la aplicación.
- licitasec_audit: guarda los registros de auditoría.

Cada base de datos tiene su propio usuario SQL y
sus propios permisos.

El frontend no tiene acceso directo a ninguna de
las dos bases de datos, sino que realiza las
peticiones a través de la API de Spring Boot.

## 2. Base de datos de la aplicación (D1)

Nombre: licitasec_app
Usuario: app_user

De momento tenemos dos tablas, una para los usuarios
y otra para las convocatorias.

### Tabla usuarios

En esta tabla guardamos la información de los
usuarios y el rol que tiene cada uno dentro de
la aplicación.

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Clave primaria |
| nif_cif | VARCHAR(20) | Identificador único del usuario |
| email | VARCHAR(100) | Correo electrónico único |
| password_hash | VARCHAR(255) | Hash de la contraseña |
| rol | VARCHAR(20) | CLIENTE, GESTOR o ADMIN |
| activo | BOOLEAN | Indica si la cuenta está activa |

Actualmente tenemos un usuario ficticio de cada rol.
Los hashes que hemos introducido son de prueba,
por lo que todavía no se puede iniciar sesión.

### Tabla convocatorias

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

Hemos introducido dos convocatorias de prueba para
poder comprobar la conexión entre el frontend,
el backend y la base de datos.

## 3. Base de datos de auditoría (D3)

Nombre: licitasec_audit
Usuario: audit_user

Esta base de datos la utilizaremos para guardar
los eventos que ocurran dentro de la aplicación.

### Tabla logs_auditoria

| Campo | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Identificador del registro |
| fecha_hora | TIMESTAMP | Fecha y hora del evento |
| accion | VARCHAR(100) | Acción que se ha realizado |
| resultado | VARCHAR(30) | Resultado de la acción |
| request_id | VARCHAR(64) | Identificador de la petición |
| actor_id | VARCHAR(50) | Usuario que realiza la acción |
| recurso_id | VARCHAR(50) | Recurso afectado |

Los campos actor_id y recurso_id pueden ser nulos,
ya que no todas las acciones tienen necesariamente
un usuario identificado o un recurso asociado.

El resto de campos son obligatorios. El identificador
se genera automáticamente y la fecha y hora se
establece por defecto mediante CURRENT_TIMESTAMP.

## 4. Permisos de las bases de datos

Hemos configurado los permisos para que cada
usuario SQL solo pueda conectarse a su propia
base de datos dentro de las dos que hemos creado
para LicitaSec.

Para ello, en el archivo database/init.sql hemos
revocado los permisos de PUBLIC sobre ambas bases
y después hemos asignado los permisos correspondientes.

| Permiso | app_user | audit_user |
|---|---|---|
| Acceso a licitasec_app | Sí | No |
| Acceso a licitasec_audit | No | Sí |
| SELECT en su base | Sí | Sí |
| INSERT en su base | Sí | Sí |
| UPDATE en su base | Sí | No |
| DELETE en su base | Sí | No |

También hemos asignado los permisos necesarios
sobre los esquemas y las secuencias.

El usuario de auditoría puede consultar e insertar
registros, pero no modificarlos ni eliminarlos
con los permisos que tiene asignados.

Esto nos permite reducir el riesgo de que se
modifiquen o eliminen los registros de auditoría
desde la aplicación.

Esto no significa que los logs sean completamente
inmutables, ya que un administrador de PostgreSQL
podría modificarlos.

## 5. Formato de los logs

Para las siguientes entregas tenemos previsto
registrar como mínimo dos tipos de eventos:

- Intentos fallidos de inicio de sesión.
- Cambios de estado de un recurso.

Un ejemplo de cómo podría quedar un registro de
un inicio de sesión fallido sería:

| Campo | Valor |
|---|---|
| fecha_hora | 2026-12-11 17:00:00 |
| accion | LOGIN_FALLIDO |
| resultado | ERROR |
| request_id | req-ejemplo-001 |
| actor_id | NULL |
| recurso_id | NULL |

Un ejemplo de un cambio de estado sería:

| Campo | Valor |
|---|---|
| fecha_hora | 2026-12-11 17:05:00 |
| accion | CAMBIO_ESTADO |
| resultado | OK |
| request_id | req-ejemplo-002 |
| actor_id | 2 |
| recurso_id | 1 |

Estos dos registros son ejemplos del formato que
queremos utilizar. Todavía no hemos implementado
la generación automática de estos eventos.

También nos falta acordar los valores definitivos
de accion y resultado.

## 6. Información que no guardaremos en los logs

Para evitar almacenar información sensible,
los registros de auditoría no incluirán:

- Contraseñas.
- Hashes de contraseñas.
- Tokens de autenticación.
- Credenciales de las bases de datos.
- Cuerpos completos de las peticiones HTTP.

Utilizaremos los identificadores de las peticiones,
usuarios y recursos para poder relacionar los
eventos sin guardar información innecesaria.

## 7. Pruebas realizadas

Hemos realizado las pruebas desde Ubuntu utilizando
WSL 2 en Windows, Docker Desktop y Visual Studio Code.

### Conexión a las bases de datos

Hemos comprobado que app_user puede conectarse a
licitasec_app y que audit_user puede conectarse
a licitasec_audit.

Las dos conexiones se han realizado correctamente.

Evidencia: [Conexión a las bases de datos](evidencias/01_bases_datos.png).

### Aislamiento de las bases de datos

Para comprobar que los permisos están bien
configurados, hemos intentado acceder a la base
de datos contraria con cada usuario.

Hemos obtenido los siguientes resultados:

| Usuario | Base de datos | Resultado |
|---|---|---|
| app_user | licitasec_app | Acceso permitido |
| app_user | licitasec_audit | Acceso denegado |
| audit_user | licitasec_audit | Acceso permitido |
| audit_user | licitasec_app | Acceso denegado |

PostgreSQL ha rechazado las conexiones cruzadas
por falta del permiso CONNECT.

Con esta prueba hemos comprobado que los usuarios
no pueden acceder a la otra base de datos.

Evidencia: [Aislamiento SQL](evidencias/02_aislamiento_sql.png).

### Permisos de auditoría

También hemos querido comprobar que el usuario
audit_user tiene los permisos que hemos definido
en el script de inicialización de PostgreSQL.

Para ello hemos utilizado la función
has_table_privilege sobre la tabla logs_auditoria.

La consulta que hemos realizado es la siguiente:

```sql
SELECT
    has_table_privilege('logs_auditoria', 'SELECT') AS lectura,
    has_table_privilege('logs_auditoria', 'INSERT') AS insercion,
    has_table_privilege('logs_auditoria', 'UPDATE') AS modificacion,
    has_table_privilege('logs_auditoria', 'DELETE') AS borrado;
```

Los resultados obtenidos han sido:

| Operación | Resultado esperado | Resultado obtenido |
|---|---|---|
| SELECT | Permitido | Permitido (t) |
| INSERT | Permitido | Permitido (t) |
| UPDATE | Denegado | Denegado (f) |
| DELETE | Denegado | Denegado (f) |

El resultado ha sido el esperado. El usuario de
auditoría tiene permisos para consultar e insertar
registros, pero no para modificarlos ni eliminarlos.

Con esta prueba hemos comprobado que los permisos
efectivos de audit_user coinciden con los que
habíamos definido en el script SQL.

Esta consulta no modifica ningún dato. Para las
siguientes entregas nos queda comprobar estos
permisos mediante operaciones reales sobre los
registros de auditoría.

Evidencia: [Permisos de auditoría](evidencias/09_permisos_auditoria.png).

### Conexión entre React, Spring Boot y PostgreSQL

Hemos comprobado que el endpoint
GET /api/convocatorias devuelve las dos
convocatorias que tenemos en la base de datos.

El controlador ConvocatoriaController utiliza
ConvocatoriaRepository para obtener los datos.

El repositorio realiza una consulta SQL mediante
JdbcTemplate utilizando appJdbcTemplate.

La consulta que utiliza el repositorio es:

```sql
SELECT id, titulo, descripcion, presupuesto_max,
       fecha_limite, estado
FROM convocatorias;
```

También hemos comprobado directamente los datos
desde PostgreSQL y coinciden con los que aparecen
en el frontend.

Las dos convocatorias que tenemos actualmente son:

| Convocatoria | Presupuesto | Fecha límite | Estado |
|---|---|---|---|
| Suministro de servidores seguros 2027 | 120.000 € | 15/02/2027 | ABIERTA |
| Auditoría de seguridad red municipal | 45.000 € | 30/01/2027 | ABIERTA |

Con esto hemos comprobado que el frontend está
mostrando los datos que tenemos guardados en
PostgreSQL y no datos introducidos manualmente
en React.

Evidencias:

- [Consulta SQL](evidencias/03_consulta_sql.png).
- [Respuesta de la API](evidencias/04_api_rest.png).
- [Funcionamiento del frontend](evidencias/05_frontend.png).

### Gestión de errores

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

### Comprobación y compilación del frontend

Por último, hemos ejecutado npm run lint y
npm run build para comprobar que no tenemos
errores de análisis estático ni de compilación.

Los dos comandos se han ejecutado correctamente.

Evidencia: [Compilación del frontend](evidencias/08_compilacion.png).

## 8. Problemas encontrados

Durante la configuración del entorno hemos tenido
algunos problemas con los permisos de Docker en
Ubuntu y con los saltos de línea de Windows.

Hemos solucionado el acceso a Docker añadiendo
nuestro usuario al grupo correspondiente.

También hemos convertido los saltos de línea
del archivo mvnw a LF para poder ejecutar el
backend desde Linux.

La corrección definitiva de los saltos de línea
queda pendiente de coordinar entre los dos.

Otro problema que hemos encontrado durante el
desarrollo del frontend ha sido el nombre del
campo del presupuesto.

Inicialmente utilizábamos presupuestoMaximo,
pero al consultar la respuesta real de la API
hemos visto que el campo se llamaba presupuestoMax.

Hemos adaptado el frontend para que utilice
los mismos nombres que devuelve el backend.

## 9. Estado actual del proyecto

Para el hito del 11 de diciembre hemos conseguido:

- Crear las dos bases de datos SQL.
- Crear usuarios SQL independientes.
- Configurar los permisos de cada usuario.
- Comprobar el aislamiento entre las bases de datos.
- Comprobar los permisos del usuario de auditoría.
- Definir la estructura de los registros de auditoría.
- Crear la API REST para consultar las convocatorias.
- Conectar el frontend con el backend.
- Mostrar los datos de PostgreSQL en React.
- Comprobar la gestión de errores de conexión.
- Compilar el frontend sin errores.

Con estas comprobaciones tenemos una primera
versión funcional de la aplicación sobre la
que podremos seguir trabajando.

## 10. Tareas pendientes

Para las siguientes entregas nos queda:

- Implementar el inicio y cierre de sesión.
- Implementar los permisos según el rol del usuario.
- Sustituir los hashes ficticios por hashes válidos.
- Sacar las credenciales SQL del código fuente.
- Implementar el registro automático de eventos.
- Definir los valores definitivos de los logs.
- Definir la zona horaria de los registros.
- Completar las tablas y relaciones necesarias.
- Comprobar los permisos de auditoría mediante
  operaciones reales de inserción, modificación
  y borrado.
- Revisar la exposición del puerto de PostgreSQL.
- Implementar el control criptográfico.
- Realizar las pruebas defensivas y los ciclos TDD.
- Comprobar la ejecución desde un clon limpio
  del repositorio.
