# Contrato de la API - LicitaSec

Grupo 14 - AA1.2
18/12/2026

## 1. Introducción

Para conectar el frontend con el backend hemos
utilizado una API REST desarrollada con Spring Boot.

Desde React realizamos las peticiones mediante
Axios y recibimos los datos en formato JSON.

Inicialmente únicamente teníamos implementada
la consulta de convocatorias.

Posteriormente hemos añadido el inicio y cierre
de sesión, la creación de convocatorias, la gestión
de expedientes y la consulta de los registros
de auditoría.

También hemos configurado los permisos de cada
endpoint para controlar las acciones que puede
realizar cada perfil de usuario.

## 2. Configuración

- URL base: http://localhost:8080/api
- Puerto del backend: 8080
- Puerto del frontend: 5173
- Formato de respuesta: JSON
- Autenticación: JWT

Hemos configurado CORS para permitir las peticiones
desde http://localhost:5173, que es donde tenemos
funcionando el frontend.

Cuando enviamos datos en el cuerpo de una petición
utilizamos la siguiente cabecera:

```http
Content-Type: application/json
```

Para acceder a los endpoints que requieren
autenticación también tenemos que enviar el
token JWT obtenido al iniciar sesión.

```http
Authorization: Bearer <token>
```

El backend comprueba el token y los permisos
del usuario antes de permitir el acceso a
los recursos protegidos.

## 3. Endpoints disponibles

Actualmente tenemos implementados los siguientes
endpoints:

| Método | Endpoint | Permisos |
|---|---|---|
| POST | /api/auth/login | Público |
| POST | /api/auth/logout | Usuario autenticado |
| GET | /api/convocatorias | Público |
| POST | /api/convocatorias | ADMIN |
| POST | /api/expedientes | CLIENTE |
| GET | /api/expedientes/mios | CLIENTE |
| GET | /api/expedientes | GESTOR y ADMIN |
| PATCH | /api/expedientes/{id}/estado | GESTOR |
| GET | /api/audit/logs | ADMIN |

Los permisos se comprueban desde el backend
mediante Spring Security.

Aunque un usuario conozca la dirección de un
endpoint, necesita disponer de los permisos
correspondientes para poder utilizarlo.

## 4. Inicio de sesión

### Endpoint

POST /api/auth/login

Este endpoint permite iniciar sesión utilizando
el correo electrónico y la contraseña de uno
de los usuarios registrados en la aplicación.

### Datos de entrada

```json
{
  "email": "empresa@licitasec.local",
  "password": "123456"
}
```

| Campo | Tipo | Descripción |
|---|---|---|
| email | String | Correo electrónico del usuario |
| password | String | Contraseña del usuario |

### Permisos

Podemos acceder a este endpoint sin estar
autenticados.

### Funcionamiento

El backend consulta la tabla usuarios de la
base de datos licitasec_app para comprobar
si existe el correo introducido.

Después comprueba que el usuario esté activo
y que la contraseña coincida con el hash
BCrypt almacenado en la base de datos.

Si las credenciales son correctas, se genera
un token JWT que utilizamos en las siguientes
peticiones.

También se registra el resultado del inicio
de sesión en la base de datos de auditoría.

### Respuesta

Código HTTP esperado: 200 OK.

Ejemplo de respuesta:

```json
{
  "token": "<token_jwt>",
  "email": "empresa@licitasec.local",
  "rol": "CLIENTE",
  "id": 1
}
```

Por seguridad hemos sustituido el contenido
del token por un valor de ejemplo.

### Campos de la respuesta

| Campo | Tipo | Descripción |
|---|---|---|
| token | String | Token JWT generado por el backend |
| email | String | Correo electrónico del usuario |
| rol | String | Perfil del usuario |
| id | Entero | Identificador del usuario |

### Gestión de errores

Si el correo no existe, la contraseña es
incorrecta o el usuario está desactivado,
el backend devuelve un código 401.

```json
{
  "error": "Credenciales inválidas"
}
```

Utilizamos el mismo mensaje para estos casos
para evitar indicar si un correo concreto
está registrado en la aplicación.

## 5. Cierre de sesión

### Endpoint

POST /api/auth/logout

Este endpoint permite cerrar la sesión
del usuario autenticado.

### Datos de entrada

No necesitamos enviar un cuerpo en la petición.

Tenemos que incluir el token JWT en la cabecera
Authorization.

### Permisos

- CLIENTE
- GESTOR
- ADMIN

El usuario tiene que estar autenticado.

### Respuesta

Código HTTP esperado: 200 OK.

```json
{
  "message": "Sesión cerrada"
}
```

Desde el frontend eliminamos la información
de la sesión del usuario y volvemos a mostrar
la pantalla de acceso.

Actualmente el backend devuelve la confirmación
del cierre de sesión, pero no invalida el token
JWT que se había generado anteriormente.

### Gestión de errores

Si intentamos cerrar sesión sin estar autenticados,
el backend devuelve un código 401.

Este endpoint lo hemos utilizado para realizar
nuestro primer ciclo TDD.

## 6. Consultar convocatorias

### Endpoint

GET /api/convocatorias

Este endpoint devuelve las convocatorias que
tenemos guardadas en la base de datos licitasec_app.

### Datos de entrada

No necesitamos enviar parámetros ni un cuerpo
en la petición, ya que únicamente estamos
consultando el listado de convocatorias.

### Permisos

Podemos consultar las convocatorias sin iniciar
sesión.

### Respuesta

Código HTTP esperado: 200 OK.

Este es un ejemplo de una de las convocatorias
que devuelve actualmente nuestra API:

```json
{
  "id": 1,
  "titulo": "Suministro de servidores seguros 2027",
  "descripcion": "Adquisición de infraestructura rack y firewalls perimetrales.",
  "presupuestoMax": 120000.00,
  "fechaLimite": "2027-02-15T23:59:59",
  "estado": "ABIERTA"
}
```

La respuesta completa del endpoint es un array
con todas las convocatorias disponibles.

### Campos de la respuesta

| Campo | Tipo | Descripción |
|---|---|---|
| id | Entero | Identificador de la convocatoria |
| titulo | String | Título de la convocatoria |
| descripcion | String | Descripción de la convocatoria |
| presupuestoMax | Decimal | Presupuesto máximo |
| fechaLimite | String | Fecha y hora límite |
| estado | String | Estado de la convocatoria |

Desde el frontend filtramos las convocatorias
que están abiertas y dentro del plazo de
presentación para mostrarlas en el formulario
del cliente.

## 7. Crear una convocatoria

### Endpoint

POST /api/convocatorias

Este endpoint permite al administrador crear
una nueva convocatoria desde su panel.

### Datos de entrada

```json
{
  "titulo": "Renovación del sistema de seguridad perimetral",
  "descripcion": "Adquisición, instalación y configuración de nuevos dispositivos de seguridad perimetral para proteger la infraestructura tecnológica municipal.",
  "presupuestoMax": 75000.00,
  "fechaLimite": "2027-02-28T23:59:00"
}
```

| Campo | Tipo | Descripción |
|---|---|---|
| titulo | String | Título de la convocatoria |
| descripcion | String | Descripción de la convocatoria |
| presupuestoMax | Decimal | Presupuesto máximo disponible |
| fechaLimite | String | Fecha y hora límite de presentación |

### Permisos

Únicamente los usuarios con el rol ADMIN
pueden crear nuevas convocatorias.

### Validaciones

Antes de guardar la convocatoria comprobamos
desde el backend que se cumplen las siguientes
condiciones:

- El título es obligatorio.
- El título no puede superar los 200 caracteres.
- La descripción es obligatoria.
- La descripción no puede superar los 2000 caracteres.
- El presupuesto tiene que ser superior a cero.
- El presupuesto no puede superar los 9999999999.99 euros.
- El presupuesto admite hasta dos decimales.
- La fecha límite tiene que ser futura.

El identificador de la convocatoria se genera
automáticamente al guardarla en PostgreSQL.

### Respuesta

Código HTTP esperado: 201 Created.

Ejemplo de respuesta:

```json
{
  "message": "Convocatoria creada correctamente",
  "id": 3
}
```

Una vez creada la convocatoria, registramos
la acción CREAR_CONVOCATORIA en la base de
datos de auditoría.

### Gestión de errores

Si alguno de los datos introducidos no es
válido, devolvemos un código 400.

Algunos ejemplos de los mensajes que puede
devolver el backend son:

```json
{
  "error": "El título no es válido"
}
```

```json
{
  "error": "El presupuesto no es válido"
}
```

```json
{
  "error": "La fecha límite debe ser futura"
}
```

## 8. Presentar un expediente

### Endpoint

POST /api/expedientes

Este endpoint permite al cliente presentar
una propuesta para una convocatoria.

### Datos de entrada

```json
{
  "convocatoriaId": 1,
  "resumen": "Prueba de trazabilidad y persistencia de expediente AA1.2",
  "importeOfertado": 98500.00
}
```

| Campo | Tipo | Descripción |
|---|---|---|
| convocatoriaId | Entero | Identificador de la convocatoria |
| resumen | String | Resumen de la propuesta |
| importeOfertado | Decimal | Importe que ofrece el cliente |

### Permisos

Únicamente los usuarios con el rol CLIENTE
pueden presentar expedientes.

### Funcionamiento

El cliente selecciona una convocatoria,
introduce el resumen de su propuesta y
el importe que quiere ofertar.

Desde el frontend enviamos estos tres datos
al backend.

El identificador de la empresa lo obtenemos
directamente del usuario autenticado.

De esta forma evitamos que el cliente pueda
indicar el identificador de otra empresa al
presentar un expediente.

### Validaciones

Antes de guardar el expediente comprobamos
las siguientes condiciones:

- El identificador de la convocatoria es válido.
- La convocatoria existe.
- La convocatoria está abierta.
- El plazo de presentación no ha finalizado.
- El resumen es obligatorio.
- El resumen no supera los 2000 caracteres.
- El importe es superior a cero.
- El importe no supera los 9999999999.99 euros.
- El importe tiene como máximo dos decimales.
- El importe no supera el presupuesto máximo.

También volvemos a comprobar el estado de
la convocatoria, el plazo y el presupuesto
en el momento de insertar el expediente.

Así evitamos guardar una propuesta si las
condiciones de la convocatoria han cambiado
durante la operación.

### Respuesta

Código HTTP esperado: 201 Created.

Ejemplo de respuesta:

```json
{
  "id": 3,
  "message": "Expediente presentado correctamente."
}
```

El expediente se guarda inicialmente con
el estado PRESENTADO.

Después registramos la acción CREAR_EXPEDIENTE
utilizando el identificador del expediente
que se acaba de crear.

### Gestión de errores

| Situación | Código HTTP |
|---|---|
| Identificador de convocatoria no válido | 400 |
| Resumen vacío | 400 |
| Resumen demasiado largo | 400 |
| Importe negativo | 400 |
| Importe igual a cero | 400 |
| Importe superior al máximo permitido | 400 |
| Importe con más de dos decimales | 400 |
| Presupuesto máximo superado | 400 |
| Convocatoria cerrada | 400 |
| Plazo de presentación finalizado | 400 |
| Convocatoria inexistente | 404 |
| Cambio de las condiciones durante la operación | 409 |

Algunos ejemplos de las respuestas obtenidas
durante las pruebas son:

```json
{
  "error": "El importe debe ser superior a cero."
}
```

```json
{
  "error": "El importe supera el presupuesto máximo."
}
```

```json
{
  "error": "El resumen de la propuesta es obligatorio."
}
```

```json
{
  "error": "La convocatoria no existe."
}
```

```json
{
  "error": "El importe solo puede tener dos decimales."
}
```

## 9. Consultar los expedientes propios

### Endpoint

GET /api/expedientes/mios

Este endpoint permite al cliente consultar
los expedientes que ha presentado.

### Datos de entrada

No necesitamos enviar parámetros ni un cuerpo
en la petición.

El backend obtiene el identificador del cliente
a partir del usuario autenticado.

### Permisos

Únicamente los usuarios con el rol CLIENTE
pueden acceder a este endpoint.

### Funcionamiento

Para consultar los expedientes utilizamos
una consulta SQL que filtra los resultados
mediante el identificador de la empresa.

```sql
SELECT id, convocatoria_id, empresa_id, gestor_id,
       resumen, importe_ofertado, estado, fecha_creacion
FROM expedientes
WHERE empresa_id = ?
ORDER BY id DESC;
```

El valor del identificador se introduce
mediante una consulta parametrizada.

De esta forma el cliente únicamente recibe
los expedientes asociados a su usuario.

### Respuesta

Código HTTP esperado: 200 OK.

Ejemplo de respuesta con uno de los
expedientes presentados:

```json
[
  {
    "id": 3,
    "convocatoria_id": 1,
    "empresa_id": 1,
    "gestor_id": 2,
    "resumen": "Prueba de trazabilidad y persistencia de expediente AA1.2",
    "importe_ofertado": 98500.00,
    "estado": "DENEGADO",
    "fecha_creacion": "2026-12-18T22:06:35"
  }
]
```

La fecha del ejemplo es orientativa.

### Campos de la respuesta

| Campo | Tipo | Descripción |
|---|---|---|
| id | Entero | Identificador del expediente |
| convocatoria_id | Entero | Convocatoria asociada |
| empresa_id | Entero | Cliente que presenta la propuesta |
| gestor_id | Entero o null | Gestor asignado al expediente |
| resumen | String | Resumen de la propuesta |
| importe_ofertado | Decimal | Importe ofertado |
| estado | String | Estado actual del expediente |
| fecha_creacion | String | Fecha de presentación |

Los expedientes se muestran ordenados por
identificador de mayor a menor.

Si el cliente todavía no ha presentado ningún
expediente, el backend devuelve un array vacío.

```json
[]
```

## 10. Consultar todos los expedientes

### Endpoint

GET /api/expedientes

Este endpoint permite consultar el listado
completo de expedientes de la aplicación.

### Datos de entrada

No necesitamos enviar parámetros ni un cuerpo
en la petición.

### Permisos

- GESTOR
- ADMIN

Los usuarios con el rol CLIENTE no pueden
acceder a este listado.

### Funcionamiento

En este caso realizamos la consulta sin filtrar
por el identificador de la empresa.

```sql
SELECT id, convocatoria_id, empresa_id, gestor_id,
       resumen, importe_ofertado, estado, fecha_creacion
FROM expedientes
ORDER BY id DESC;
```

### Respuesta

Código HTTP esperado: 200 OK.

La respuesta tiene los mismos campos que
el endpoint /api/expedientes/mios, pero incluye
los expedientes de todas las empresas.

El gestor puede utilizar este listado para
consultar y evaluar las propuestas presentadas.

El administrador puede consultar los expedientes,
pero no tiene permisos para modificar su estado.

### Gestión de errores

Si un cliente autenticado intenta consultar
este endpoint, el backend devuelve un código 403.

Si realizamos la petición sin estar autenticados,
el backend devuelve un código 401.

## 11. Modificar el estado de un expediente

### Endpoint

PATCH /api/expedientes/{id}/estado

Este endpoint permite al gestor modificar
el estado de un expediente.

El parámetro id corresponde al identificador
del expediente que queremos modificar.

### Ejemplo de petición

PATCH /api/expedientes/3/estado

```json
{
  "estado": "EN_EVALUACION"
}
```

### Datos de entrada

| Campo | Tipo | Descripción |
|---|---|---|
| id | Entero | Identificador incluido en la URL |
| estado | String | Nuevo estado del expediente |

### Permisos

Únicamente los usuarios con el rol GESTOR
pueden modificar el estado de los expedientes.

Además de comprobar el rol, el backend comprueba
si el expediente ya está asignado a otro gestor.

### Funcionamiento

Primero consultamos el estado actual del
expediente y el identificador del gestor
que tiene asignado.

Después comprobamos si el cambio solicitado
está permitido.

Los cambios de estado que hemos definido
son los siguientes:

| Estado actual | Nuevo estado permitido |
|---|---|
| PRESENTADO | EN_EVALUACION |
| EN_EVALUACION | ADJUDICADO |
| EN_EVALUACION | DENEGADO |
| ADJUDICADO | Ninguno |
| DENEGADO | Ninguno |

Cuando un gestor inicia la evaluación de
un expediente que no tiene gestor asignado,
guardamos su identificador en la base de datos.

También comprobamos que el estado y la asignación
del expediente sigan siendo los mismos en el
momento de realizar la actualización.

### Respuesta

Código HTTP esperado: 200 OK.

Durante las pruebas hemos iniciado la evaluación
del expediente número 3 y hemos obtenido la
siguiente respuesta:

```json
{
  "estado": "EN_EVALUACION",
  "id": 3
}
```

Después hemos enviado la siguiente petición:

```json
{
  "estado": "DENEGADO"
}
```

La respuesta obtenida ha sido:

```json
{
  "estado": "DENEGADO",
  "id": 3
}
```

### Gestión de errores

| Situación | Código HTTP |
|---|---|
| Identificador no válido | 400 |
| Estado vacío | 400 |
| Cambio de estado no permitido | 400 |
| Usuario sin permisos | 403 |
| Expediente asignado a otro gestor | 403 |
| Expediente inexistente | 404 |
| Expediente modificado durante la operación | 409 |

También hemos probado a pasar directamente
un expediente del estado PRESENTADO al estado
ADJUDICADO.

El backend ha rechazado la petición con un
código 400 y el siguiente mensaje:

```json
{
  "error": "La transición de estado no está permitida."
}
```

Después hemos consultado PostgreSQL para
comprobar que el estado del expediente no
había cambiado.

El intento también ha quedado registrado
en la base de datos de auditoría con el
resultado DENIED.

## 12. Consultar los registros de auditoría

### Endpoint

GET /api/audit/logs

Este endpoint permite al administrador consultar
los registros de auditoría de la aplicación.

### Datos de entrada

No necesitamos enviar parámetros ni un cuerpo
en la petición.

### Permisos

Únicamente los usuarios con el rol ADMIN
pueden consultar los registros de auditoría.

### Funcionamiento

El controlador AuditController llama al
servicio AuditService, que se encarga de
consultar los registros almacenados en la
base de datos licitasec_audit.

Desde el panel del administrador podemos
consultar las acciones realizadas por los
usuarios y el resultado de cada operación.

### Respuesta

Código HTTP esperado: 200 OK.

La respuesta es un array con los registros
de auditoría.

Ejemplo de uno de los registros que hemos
consultado en PostgreSQL durante las pruebas:

```json
{
  "id": 23,
  "fecha_hora": "2026-12-18T22:06:35.88516",
  "accion": "CREAR_EXPEDIENTE",
  "resultado": "OK",
  "actor_id": "1",
  "recurso_id": "3",
  "request_id": "78a144b4-102a-4e65-95db-c23c52416c0a"
}
```

### Campos de la respuesta

| Campo | Tipo | Descripción |
|---|---|---|
| id | Entero | Identificador del registro |
| fecha_hora | String | Fecha y hora del evento |
| accion | String | Acción realizada |
| resultado | String | Resultado de la operación |
| actor_id | String o null | Identificador del usuario o dato asociado al intento |
| recurso_id | String o null | Identificador del recurso afectado |
| request_id | String | Identificador asociado al evento |

### Eventos registrados

Algunas de las acciones que registramos
actualmente son:

- LOGIN
- CREAR_CONVOCATORIA
- CREAR_EXPEDIENTE
- CAMBIO_ESTADO
- CAMBIO_ESTADO_EN_EVALUACION
- CAMBIO_ESTADO_ADJUDICADO
- CAMBIO_ESTADO_DENEGADO

Los resultados que hemos definido son:

| Resultado | Descripción |
|---|---|
| OK | Operación realizada correctamente |
| FAIL | Operación fallida |
| DENIED | Operación rechazada |
| CONFLICT | Conflicto durante una modificación |

### Gestión de errores

Si intentamos consultar los registros sin
iniciar sesión, obtenemos un código 401.

Si realizamos la petición con un cliente
o un gestor autenticado, obtenemos un
código 403.

## 13. Códigos de respuesta HTTP

Para gestionar las respuestas de la API
hemos utilizado los siguientes códigos:

| Código | Descripción | Utilización |
|---|---|---|
| 200 | OK | Consulta u operación correcta |
| 201 | Created | Creación de un recurso |
| 400 | Bad Request | Datos incorrectos o operación no válida |
| 401 | Unauthorized | Autenticación incorrecta o inexistente |
| 403 | Forbidden | Usuario autenticado sin permisos |
| 404 | Not Found | Recurso inexistente |
| 409 | Conflict | Conflicto durante la operación |

En los errores de validación devolvemos
un mensaje en formato JSON indicando el
motivo del error.

Por ejemplo:

```json
{
  "error": "El importe supera el presupuesto máximo."
}
```

En los errores gestionados directamente por
Spring Security podemos recibir únicamente
el código HTTP sin un cuerpo en la respuesta.

Desde el frontend utilizamos esta información
para mostrar un mensaje al usuario.

## 14. Funcionamiento interno

Cuando el frontend realiza una petición,
esta llega al backend mediante la API REST.

Spring Security comprueba si el endpoint
requiere autenticación y si el usuario tiene
los permisos necesarios.

Después se ejecuta el controlador correspondiente
y se realizan las validaciones de los datos
recibidos.

Para comunicarnos con PostgreSQL utilizamos
JdbcTemplate.

Los principales archivos que intervienen
en este proceso son los siguientes.

### 14.1. Backend

- AuthController.java
- ConvocatoriaController.java
- ExpedienteController.java
- AuditController.java
- ConvocatoriaRepository.java
- Convocatoria.java
- AuditService.java
- JwtService.java
- JwtAuthFilter.java
- SecurityConfig.java
- DataSourceConfig.java

### 14.2. Frontend

- frontend/src/App.jsx
- frontend/src/services/api.js
- frontend/src/services/authService.js
- frontend/src/services/expedienteService.js
- frontend/src/components/Login.jsx
- frontend/src/components/ClientePanel.jsx
- frontend/src/components/GestorPanel.jsx
- frontend/src/components/AdminPanel.jsx

### 14.3. Comunicación entre los componentes

De forma general, el proceso que seguimos
es el siguiente:

React -> Axios -> Spring Security -> Controlador
-> PostgreSQL

Cuando realizamos una operación que requiere
un registro de auditoría, también utilizamos
el servicio AuditService para guardar el evento
en la base de datos licitasec_audit.

Una vez obtenidos los datos, el backend devuelve
la respuesta y React actualiza la información
que mostramos en pantalla.

## 15. Seguridad

Para proteger la comunicación entre el frontend
y el backend hemos implementado las siguientes
medidas:

- Autenticación mediante JWT.
- Almacenamiento de contraseñas mediante BCrypt.
- Control de acceso según el rol del usuario.
- Comprobación de la propiedad de los expedientes.
- Comprobación del gestor asignado.
- Validación de los datos recibidos.
- Consultas SQL parametrizadas.
- Control de los cambios de estado.
- Separación de las bases de datos.
- Registro de eventos de auditoría.
- Configuración de CORS.

El frontend no accede directamente a PostgreSQL
y las credenciales de las bases de datos no
se encuentran en el código de React.

Tampoco enviamos al frontend los hashes de
las contraseñas almacenadas en PostgreSQL.

Las validaciones realizadas desde React ayudan
al usuario a introducir los datos correctamente,
pero también realizamos las comprobaciones
desde el backend.

De esta forma, aunque se envíe una petición
directamente a la API sin utilizar el formulario,
se siguen aplicando las validaciones y los
permisos correspondientes.

## 16. Comprobaciones realizadas

Hemos realizado diferentes pruebas desde el
navegador, desde la terminal mediante curl
y directamente desde PostgreSQL.

### 16.1. Comprobación de permisos

Hemos comprobado los siguientes casos:

| Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|
| Consultar convocatorias sin iniciar sesión | 200 | 200 |
| Consultar expedientes sin iniciar sesión | 401 | 401 |
| Consultar auditoría sin iniciar sesión | 401 | 401 |
| Cerrar sesión sin estar autenticado | 401 | 401 |
| Consultar expedientes propios como cliente | 200 | 200 |
| Consultar todos los expedientes como cliente | 403 | 403 |
| Consultar auditoría como cliente | 403 | 403 |

Durante estas pruebas hemos detectado que
inicialmente el backend devolvía un código
401 cuando un usuario autenticado intentaba
realizar una operación para la que no tenía
permisos.

Después de modificar la configuración de
Spring Security hemos repetido las pruebas
y hemos obtenido los códigos esperados.

### 16.2. Comprobación de las validaciones

Hemos enviado diferentes peticiones incorrectas
para comprobar que el backend rechaza los datos
que no cumplen las condiciones establecidas.

| Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|
| Importe negativo | 400 | 400 |
| Importe igual a cero | 400 | 400 |
| Presupuesto superado | 400 | 400 |
| Resumen vacío | 400 | 400 |
| Convocatoria inexistente | 404 | 404 |
| Exceso de decimales | 400 | 400 |

### 16.3. Comprobación de los cambios de estado

Hemos utilizado el expediente número 3 para
realizar las siguientes comprobaciones:

| Cambio de estado | Resultado esperado | Resultado obtenido |
|---|---|---|
| PRESENTADO a ADJUDICADO | 400 | 400 |
| PRESENTADO a EN_EVALUACION | 200 | 200 |
| EN_EVALUACION a DENEGADO | 200 | 200 |

Después hemos consultado las dos bases de datos
para comprobar que los cambios se habían
guardado correctamente y que las operaciones
habían quedado registradas en auditoría.

Por último hemos accedido al panel del cliente
y hemos comprobado que el estado del expediente
coincide con el almacenado en PostgreSQL.

### 16.4. Pruebas automáticas

También hemos realizado pruebas automáticas
desde el backend mediante el siguiente comando:

```bash
bash mvnw clean test
```

Los resultados obtenidos han sido:

| Archivo | Pruebas | Fallos | Errores |
|---|---|---|---|
| SecurityPermissionsTest.java | 4 | 0 | 0 |
| ExpedienteValidacionTest.java | 12 | 0 | 0 |
| Total | 16 | 0 | 0 |

El resultado final ha sido BUILD SUCCESS.

## 17. Tareas pendientes

Para las siguientes fases del proyecto nos
queda completar los siguientes apartados:

- Implementar los endpoints de gestión de archivos.
- Implementar los controles criptográficos.
- Ampliar las pruebas entre usuarios del mismo rol.
- Comprobar las modificaciones simultáneas de expedientes.
- Revisar la invalidación de los tokens al cerrar sesión.
- Ampliar las pruebas automáticas.
- Actualizar el contrato de la API cuando añadamos nuevas funcionalidades.