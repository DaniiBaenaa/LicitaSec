
# Contrato de la API - LicitaSec

Grupo 14 - AA1.2
11/12/2026

## 1. Introducción

Para conectar el frontend con el backend hemos
utilizado una API REST desarrollada con Spring Boot.

Desde React realizamos las peticiones mediante
Axios y recibimos los datos en formato JSON.

Actualmente tenemos implementado un endpoint
que nos permite consultar las convocatorias
guardadas en PostgreSQL.

## 2. Configuración

- URL base: http://localhost:8080/api
- Puerto del backend: 8080
- Puerto del frontend: 5173
- Formato de respuesta: JSON

Hemos configurado CORS para permitir las peticiones
desde http://localhost:5173, que es donde tenemos
funcionando el frontend.

## 3. Consultar convocatorias

### Endpoint

GET /api/convocatorias

Este endpoint devuelve las convocatorias que
tenemos guardadas en la base de datos licitasec_app.

### Datos de entrada

No necesitamos enviar parámetros ni un cuerpo
en la petición, ya que únicamente estamos
consultando el listado de convocatorias.

### Permisos

Actualmente podemos consultar las convocatorias
sin iniciar sesión.

Todavía nos falta implementar los controles de
autenticación y autorización de la aplicación.

### Respuesta

Código HTTP esperado: 200 OK.

Este es un ejemplo de una de las convocatorias
que devuelve actualmente nuestra API:

```json
{
  "id": 1,
  "titulo": "Suministro de servidores seguros 2027",
  "descripcion": "Adquisición de infraestructura rack y firewalls perimetrales.",
  "presupuestoMax": 120000,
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

## 4. Funcionamiento interno

Cuando el frontend realiza una petición, esta
llega al controlador ConvocatoriaController.

El controlador llama a ConvocatoriaRepository,
que utiliza JdbcTemplate para realizar la
consulta SQL a la base de datos.

Los archivos que intervienen en este proceso son:

- ConvocatoriaController.java
- ConvocatoriaRepository.java
- Convocatoria.java
- frontend/src/services/api.js
- frontend/src/App.jsx
- frontend/src/components/ConvocatoriaCard.jsx

El proceso completo es:

React -> Axios -> Controlador -> Repositorio
-> PostgreSQL

Una vez obtenidos los datos, el backend devuelve
la respuesta JSON y React muestra las convocatorias
en pantalla.

## 5. Gestión de errores

En el frontend hemos implementado un control
de errores para los casos en los que no se
pueda establecer conexión con la API.

Si ocurre algún problema, mostramos el mensaje:

"No se han podido cargar las convocatorias."

De esta forma evitamos mostrar al usuario
información técnica innecesaria.

Todavía nos falta definir y comprobar los
diferentes códigos de error HTTP del backend.

## 6. Seguridad

En esta primera fase hemos aplicado los
siguientes aspectos:

- El frontend no accede directamente a PostgreSQL.
- Las credenciales SQL no están en el frontend.
- La consulta SQL actual no recibe parámetros
  introducidos por el usuario.
- Los datos se muestran mediante JSX sin insertar
  directamente código HTML recibido de la API.
- CORS permite el origen del frontend.
- Los errores de conexión se gestionan desde React.

CORS no sustituye a los controles de autenticación
y autorización, que todavía tenemos pendientes.

## 7. Comprobaciones realizadas

Hemos accedido al endpoint desde el navegador
para comprobar que devuelve correctamente
las convocatorias.

Después hemos comprobado que estos mismos
datos aparecen en la interfaz de React.

También hemos realizado una consulta directa
a PostgreSQL y hemos verificado que los datos
coinciden.

Por último, hemos detenido el backend para
comprobar que el frontend muestra un error
y hemos vuelto a arrancarlo para verificar
que se recupera la conexión.

Todas estas comprobaciones se han realizado
desde nuestro entorno Ubuntu mediante WSL 2.
