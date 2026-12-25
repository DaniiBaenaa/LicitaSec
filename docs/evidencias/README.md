# Evidencias de funcionamiento - LicitaSec

Grupo 14 - AA1.2
18/12/2026

## Introducción

En este apartado hemos recogido las capturas
de las pruebas que hemos realizado para comprobar
que nuestra aplicación funciona correctamente.

Inicialmente hemos comprobado la conexión entre
el frontend, el backend y las bases de datos.

Posteriormente hemos realizado pruebas relacionadas
con la autenticación, los permisos de los usuarios,
la gestión de expedientes y el funcionamiento
de los registros de auditoría.

También hemos incluido los resultados de las
pruebas automáticas y del primer ciclo TDD.

Las pruebas se han realizado desde nuestro
entorno de desarrollo utilizando Visual Studio
Code, Ubuntu mediante WSL 2, PowerShell,
Docker Desktop y el navegador.

En los casos en los que hemos conservado
la salida de la terminal en formato de texto,
hemos incluido una imagen con la transcripción
de los resultados.

## 1. Conexión a las bases de datos

Hemos comprobado que podemos acceder a las dos
bases de datos de PostgreSQL utilizando el
usuario que corresponde a cada una.

![Conexión a las bases de datos](01_bases_datos.png)

## 2. Aislamiento de las bases de datos

Para comprobar los permisos, hemos intentado
acceder a la base de datos de auditoría con
el usuario de aplicación y al revés.

PostgreSQL ha denegado estas conexiones, ya
que cada usuario tiene permisos de conexión
sobre su propia base de datos.

![Aislamiento de las bases de datos](02_aislamiento_sql.png)

## 3. Consulta de las convocatorias

Hemos realizado una consulta SQL para comprobar
que las dos convocatorias de prueba están
guardadas correctamente en la base de datos
de la aplicación.

![Consulta SQL](03_consulta_sql.png)

## 4. Funcionamiento de la API REST

Hemos accedido al endpoint GET /api/convocatorias
desde el navegador para comprobar que el backend
devuelve correctamente los datos en formato JSON.

![Respuesta de la API REST](04_api_rest.png)

## 5. Funcionamiento de la aplicación

Una vez conectado el frontend con el backend,
hemos comprobado que nuestra aplicación muestra
las dos convocatorias guardadas en PostgreSQL.

En cada convocatoria mostramos el título, la
descripción, el presupuesto máximo, la fecha
límite y su estado.

![Frontend de LicitaSec](05_frontend.png)

## 6. Gestión de errores

Para comprobar cómo responde nuestra aplicación
cuando falla la conexión, hemos detenido el
backend y hemos pulsado el botón Actualizar.

Como podemos ver en la captura, la aplicación
muestra un mensaje de error sin mostrar
información interna del servidor.

![Error de conexión](06_error_conexion.png)

## 7. Recuperación de la conexión

Después hemos vuelto a arrancar el backend y
hemos pulsado otra vez el botón Actualizar.

Hemos comprobado que las dos convocatorias
vuelven a aparecer sin necesidad de reiniciar
el frontend.

![Recuperación de la conexión](07_recuperacion.png)

## 8. Comprobación y compilación del frontend

Hemos ejecutado npm run lint y npm run build
para comprobar que no tenemos errores de
análisis estático ni de compilación.

Los dos comandos se han ejecutado correctamente.

![Compilación del frontend](08_compilacion.png)

## 9. Permisos del usuario de auditoría

Hemos comprobado los permisos que tiene el usuario
audit_user sobre la tabla logs_auditoria utilizando
la función has_table_privilege de PostgreSQL.

El resultado ha sido el esperado. El usuario tiene
permisos para consultar e insertar registros, pero
no para modificarlos ni eliminarlos mediante
UPDATE o DELETE.

De esta manera limitamos las operaciones que se
pueden realizar sobre los registros de auditoría.

![Permisos de auditoría](09_permisos_auditoria.png)

## 10. Primer ciclo TDD - RED

Para realizar el primer ciclo TDD hemos utilizado
el cierre de sesión de la aplicación.

Primero hemos creado una prueba automática para
comprobar que un usuario sin autenticar no pueda
cerrar sesión mediante una petición al endpoint
POST /api/auth/logout.

El resultado esperado era un código HTTP 401.

Al ejecutar la prueba hemos obtenido un código
HTTP 200, por lo que la prueba ha fallado.

![Resultado de la fase RED](10_tdd_red.png)



## 11. Primer ciclo TDD - GREEN

Después de comprobar que la prueba fallaba,
hemos modificado la configuración de Spring
Security para exigir autenticación al cerrar
sesión.

Hemos vuelto a ejecutar las pruebas automáticas
y las cuatro se han completado correctamente.

![Resultado de la fase GREEN](11_tdd_green.png)

También hemos comprobado que tenemos guardados
los informes correspondientes a las dos
primeras fases del ciclo TDD.

![Informes de las pruebas](11a_informes.png)


## 12. Primer ciclo TDD - REFACTOR

Una vez comprobado que las pruebas funcionaban,
hemos reorganizado parte del código de
SecurityConfig.java.

Hemos separado la configuración de CORS,
definido constantes para los diferentes roles
y organizado los permisos de los endpoints.

Después hemos vuelto a ejecutar las pruebas
para comprobar que los cambios realizados no
afectaban al funcionamiento anterior.

El resultado ha sido de cuatro pruebas
superadas sin errores ni fallos.

Transcripción del resultado de Maven:

![Resultado de la fase REFACTOR](12_tdd_refactor_transcripcion.png)


## 13. Comprobación de los permisos después de los cambios

Después de realizar modificaciones en
ExpedienteController.java hemos vuelto a
ejecutar las pruebas de permisos que ya
teníamos implementadas.

El objetivo era comprobar que los cambios
realizados no afectaban al funcionamiento
de los controles de acceso anteriores.

Las cuatro pruebas se han ejecutado correctamente.

Transcripción del resultado de Maven:

![Pruebas de permisos](13_regresion_permisos_transcripcion.png)

## 14. Pruebas automáticas de los expedientes

Hemos añadido el archivo ExpedienteValidacionTest.java
para comprobar diferentes situaciones relacionadas
con la presentación y gestión de los expedientes.

Después hemos ejecutado todas las pruebas
desde la carpeta backend mediante:

```bash
bash mvnw clean test
```

Los resultados obtenidos han sido:

| Archivo | Pruebas | Fallos | Errores |
|---|---|---|---|
| ExpedienteValidacionTest.java | 12 | 0 | 0 |
| SecurityPermissionsTest.java | 4 | 0 | 0 |
| Total | 16 | 0 | 0 |

El resultado final ha sido BUILD SUCCESS.

Transcripción del resultado de Maven:

![Pruebas automáticas de expedientes](14_validacion_expedientes_transcripcion.png)

## 15. Acceso a la API sin iniciar sesión

Para comprobar que los endpoints están
protegidos hemos realizado diferentes
peticiones mediante curl sin enviar ningún
token de autenticación.

Primero hemos intentado cerrar sesión y
consultar los registros de auditoría.

En ambos casos hemos obtenido un código 401.

![Acceso sin autenticación](15a_sin_sesion.png)

Después hemos consultado las convocatorias
públicas y el listado de expedientes.

La consulta de convocatorias ha devuelto
un código 200, mientras que la consulta de
expedientes ha devuelto un código 401.

![Consulta de endpoints públicos y privados](15b_sin_sesion.png)

Los resultados obtenidos han sido los siguientes:

| Endpoint | Resultado esperado | Resultado obtenido |
|---|---|---|
| POST /api/auth/logout | 401 | 401 |
| GET /api/audit/logs | 401 | 401 |
| GET /api/convocatorias | 200 | 200 |
| GET /api/expedientes | 401 | 401 |

## 16. Comprobación de permisos del cliente

Hemos iniciado sesión con el usuario CLIENTE
y hemos utilizado el token JWT obtenido para
realizar diferentes peticiones a la API.

El cliente ha podido consultar sus propios
expedientes correctamente.

Al intentar consultar todos los expedientes
y los registros de auditoría hemos obtenido
un código 401.

Aunque el backend ha rechazado las peticiones,
esperábamos obtener un código 403 porque
el usuario ya estaba autenticado.

Transcripción de los resultados obtenidos:

![Primera comprobación de permisos](16_cliente_401_transcripcion.png)

## 17. Comprobación del token JWT

Para comprobar si el problema anterior estaba
relacionado con el token, hemos repetido las
peticiones utilizando el mismo JWT.

Hemos consultado los expedientes propios antes
y después de acceder a los endpoints para los
que el cliente no tiene permisos.

Los resultados obtenidos han sido:

| Petición | Código HTTP |
|---|---|
| Mis expedientes | 200 |
| Todos los expedientes | 401 |
| Registros de auditoría | 401 |
| Mis expedientes | 200 |

Como hemos podido volver a consultar los
expedientes propios, hemos comprobado que
el token seguía siendo válido.

Transcripción de los resultados obtenidos:

![Comprobación del token JWT](17_cliente_401_transcripcion.png)

## 18. Corrección de los errores de autorización

Después de localizar el problema hemos modificado
la configuración de Spring Security para
diferenciar los errores de autenticación de
los errores de autorización.

Hemos configurado los siguientes códigos:

- 401 para los usuarios sin autenticar.
- 403 para los usuarios autenticados sin permisos.

Antes de repetir las peticiones desde la
terminal hemos vuelto a ejecutar las pruebas
automáticas del backend.

Las 16 pruebas se han completado correctamente.

Transcripción del resultado de Maven:

![Pruebas después de corregir los permisos](18_regresion_403_transcripcion.png)

## 19. Comprobación de los permisos corregidos

Una vez realizados los cambios hemos vuelto
a iniciar sesión como cliente y hemos repetido
las mismas peticiones.

Los resultados obtenidos han sido:

| Petición | Resultado esperado | Resultado obtenido |
|---|---|---|
| Mis expedientes | 200 | 200 |
| Todos los expedientes | 403 | 403 |
| Registros de auditoría | 403 | 403 |
| Mis expedientes | 200 | 200 |

Hemos comprobado que el cliente puede consultar
sus propios expedientes y que el backend
rechaza las operaciones para las que no
tiene permisos.

También hemos comprobado que puede seguir
utilizando el mismo token después de recibir
un error 403.

![Permisos del cliente corregidos](19_cliente_403.png)

## 20. Validación de los expedientes

Para comprobar las validaciones del backend
hemos enviado diferentes peticiones directamente
a la API sin utilizar el formulario de React.

Hemos realizado las siguientes pruebas:

| Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|
| Importe negativo | 400 | 400 |
| Importe igual a cero | 400 | 400 |
| Presupuesto superado | 400 | 400 |
| Resumen vacío | 400 | 400 |
| Convocatoria inexistente | 404 | 404 |
| Exceso de decimales | 400 | 400 |

En todos los casos el backend ha rechazado
la petición y ha devuelto un mensaje indicando
el motivo del error.

![Validaciones de los expedientes](20_validacion.png)

Con esta prueba hemos comprobado que las
validaciones también se aplican cuando
realizamos las peticiones directamente
desde la terminal.

## 21. Persistencia y trazabilidad de los expedientes

### 21.1. Consulta antes de presentar el expediente

Antes de presentar una nueva propuesta hemos
consultado directamente la tabla expedientes
de la base de datos licitasec_app.

Inicialmente teníamos dos expedientes guardados.

![Expedientes antes de la prueba](21a_antes.png)

### 21.2. Consulta después de presentar el expediente

Después hemos presentado un nuevo expediente
para la convocatoria número 1 con un importe
de 98.500 euros.

Al volver a consultar PostgreSQL hemos comprobado
que aparece un tercer expediente con el estado
PRESENTADO.

También hemos comprobado que se mantiene la
información de los dos expedientes anteriores.

![Expedientes después de la prueba](21b_despues.png)

### 21.3. Comprobación del registro de auditoría

Una vez creado el expediente hemos consultado
la base de datos licitasec_audit.

Hemos comprobado que se ha generado un registro
con los siguientes datos:

| Campo | Resultado |
|---|---|
| accion | CREAR_EXPEDIENTE |
| resultado | OK |
| actor_id | 1 |
| recurso_id | 3 |

El identificador del recurso coincide con
el identificador del expediente que acabamos
de crear.

![Registro de creación del expediente](21c_auditoria.png)

## 22. Comprobación del aislamiento y los permisos SQL

Después de implementar las nuevas funcionalidades
hemos vuelto a comprobar los permisos de las
dos bases de datos.

Primero hemos intentado acceder a licitasec_audit
utilizando app_user.

Después hemos intentado acceder a licitasec_app
utilizando audit_user.

PostgreSQL ha rechazado las dos conexiones
por falta del permiso CONNECT.

También hemos vuelto a comprobar los permisos
del usuario audit_user sobre logs_auditoria.

| Operación | Resultado |
|---|---|
| SELECT | Permitido |
| INSERT | Permitido |
| UPDATE | Denegado |
| DELETE | Denegado |

![Aislamiento y permisos SQL](22_aislamiento.png)

De esta forma hemos comprobado que se mantienen
los permisos que habíamos configurado inicialmente.

## 23. Cambio de estado no permitido

Hemos iniciado sesión como gestor y hemos
intentado modificar directamente el expediente
número 3 del estado PRESENTADO al estado
ADJUDICADO.

El backend ha rechazado la petición con un
código HTTP 400.

Después hemos consultado la base de datos
de la aplicación y hemos comprobado que
el expediente mantiene el estado PRESENTADO.

También hemos comprobado que el identificador
del gestor sigue teniendo el valor NULL.

Finalmente hemos consultado la base de datos
de auditoría y hemos comprobado que el intento
ha quedado registrado con el resultado DENIED.

![Cambio de estado no permitido](23_transicion.png)

## 24. Cambios de estado permitidos

### 24.1. Inicio de la evaluación

Después de realizar la prueba anterior hemos
iniciado la evaluación del expediente número 3.

El backend ha devuelto un código HTTP 200
y el nuevo estado EN_EVALUACION.

![Inicio de la evaluación](24a_evaluacion.png)

### 24.2. Denegación del expediente

Una vez iniciada la evaluación hemos cambiado
el estado del expediente a DENEGADO.

El backend ha devuelto un código HTTP 200.

Después hemos consultado PostgreSQL para
comprobar que el expediente tiene el nuevo
estado y el identificador del gestor que
ha realizado la operación.

También hemos consultado los registros de
auditoría relacionados con el expediente.

![Denegación y registros de auditoría](24b_denegacion.png)

Los eventos correspondientes al expediente
número 3 han sido los siguientes:

| ID | Acción | Resultado |
|---|---|---|
| 23 | CREAR_EXPEDIENTE | OK |
| 25 | CAMBIO_ESTADO | DENIED |
| 26 | CAMBIO_ESTADO_EN_EVALUACION | OK |
| 27 | CAMBIO_ESTADO_DENEGADO | OK |

### 24.3. Comprobación desde el cliente

Por último hemos iniciado sesión como cliente
y hemos accedido al apartado Mis expedientes.

Hemos comprobado que el expediente número 3
aparece con un importe de 98.500 euros y
con el estado DENEGADO.

![Estado del expediente desde el cliente](24c_cliente.png)

El estado que aparece en el frontend coincide
con el que tenemos guardado en PostgreSQL.

## 25. Compilación del frontend después de los cambios

Después de implementar los diferentes paneles
de usuario y completar la conexión con el
backend hemos vuelto a ejecutar los siguientes
comandos desde la carpeta frontend:

```bash
npm run lint
npm run build
```

ESLint no ha mostrado errores y Vite ha
generado correctamente los archivos de
producción.

En esta última comprobación hemos obtenido
un total de 95 módulos procesados.

![Compilación actualizada del frontend](25_frontend.png)

## 26. Presentación de un expediente desde el cliente

Hemos iniciado sesión con el usuario CLIENTE
y hemos accedido al formulario de presentación
de expedientes.

Hemos seleccionado la convocatoria de auditoría
de seguridad de la red municipal y hemos
presentado una propuesta de 38.500 euros.

Después de presentar la propuesta hemos
comprobado que aparece en el apartado
Mis expedientes.

![Presentación de un expediente](26_cliente.png)

## 27. Panel del gestor

Hemos iniciado sesión con el usuario GESTOR
y hemos comprobado que podemos consultar
los expedientes presentados por los clientes.

Desde este panel podemos consultar la información
de las propuestas e iniciar su evaluación.

También podemos ver las acciones disponibles
dependiendo del estado de cada expediente.

![Panel del gestor](27_gestor.png)

## 28. Adjudicación de un expediente

Desde el panel del gestor hemos realizado
la evaluación del expediente número 1.

Una vez iniciada la evaluación hemos seleccionado
la opción de adjudicar el expediente.

Después hemos comprobado que aparece con
el estado ADJUDICADO.

![Adjudicación del expediente](28_adjudicacion.png)

## 29. Consulta de la adjudicación desde el cliente

Después de adjudicar el expediente hemos
vuelto a iniciar sesión con el usuario CLIENTE.

Desde el apartado Mis expedientes hemos
comprobado que el expediente número 1 aparece
con el estado ADJUDICADO.

![Consulta de la adjudicación](29_cliente.png)

Con esta prueba hemos comprobado que los
cambios realizados desde el panel del gestor
también aparecen en el panel del cliente.

## 30. Consulta de los registros de auditoría

Hemos iniciado sesión con el usuario ADMIN
para comprobar que podemos consultar los
registros de auditoría desde el frontend.

En este apartado podemos consultar las acciones
realizadas, el resultado de cada operación,
el usuario y el recurso afectado.

También hemos comprobado que aparecen los
intentos de inicio de sesión incorrectos
y los cambios de estado de los expedientes.

![Registros de auditoría](30_auditoria.png)

## 31. Creación de una convocatoria

Desde el panel del administrador hemos creado
una nueva convocatoria para comprobar que
podemos introducir nuevos datos desde
el frontend.

Los datos que hemos utilizado son los siguientes:

| Campo | Valor |
|---|---|
| Título | Renovación del sistema de seguridad perimetral |
| Presupuesto máximo | 75.000 € |
| Fecha límite | 28/02/2027 |

Una vez enviado el formulario, la aplicación
ha mostrado un mensaje indicando que la
convocatoria se ha creado correctamente.

![Creación de una convocatoria](31_alta.png)

## 32. Registro de la creación de la convocatoria

Después de crear la convocatoria hemos
consultado los registros de auditoría desde
el panel del administrador.

Hemos comprobado que aparece la acción
CREAR_CONVOCATORIA con el resultado OK.

El identificador del administrador es el 3
y el identificador de la nueva convocatoria
también es el 3.

![Registro de creación de la convocatoria](32_registro.png)

## 33. Consulta de la nueva convocatoria

Finalmente hemos accedido al listado de
convocatorias para comprobar que aparece
la nueva convocatoria junto con las dos
que teníamos inicialmente.

Hemos comprobado que se muestran correctamente
el título, la descripción, el presupuesto,
la fecha límite y el estado.

![Listado actualizado de convocatorias](33_listado.png)

## Conclusión

Con estas pruebas hemos comprobado que el
frontend, el backend y PostgreSQL se comunican
correctamente entre ellos.

También hemos comprobado el funcionamiento
de los tres perfiles de usuario y los permisos
que hemos configurado para cada uno.

Durante las pruebas hemos encontrado algunos
problemas relacionados con la autenticación,
los códigos de respuesta HTTP y el registro
de los identificadores de los expedientes.

Después de realizar las modificaciones hemos
repetido las comprobaciones para verificar
que los problemas se habían solucionado.

Hemos podido seguir el funcionamiento de un
expediente desde su presentación hasta su
resolución y comprobar los datos tanto desde
el frontend como desde las dos bases de datos.

Para las siguientes entregas seguiremos
añadiendo las evidencias correspondientes
a la gestión de archivos, los controles
criptográficos y las nuevas pruebas de seguridad.