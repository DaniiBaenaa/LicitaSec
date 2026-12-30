# Evidencias de funcionamiento - LicitaSec

Grupo 14 - AA1.2
30/12/2026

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

## 34. Subida de un documento

Para comprobar la gestión de archivos hemos utilizado
un PDF de prueba vinculado a un expediente.

Las capturas de los apartados 34 a 38 corresponden
a la gestión de documentos de la [PR #10](https://github.com/DaniiBaenaa/LicitaSec/pull/10).
En los apartados siguientes hemos repetido la subida
para comprobar también el cifrado.

![Subida del documento](34_subida.png)

## 35. Listado de documentos

Después de la subida hemos consultado los documentos
del expediente para comprobar si aparece el archivo.

![Listado de documentos](35_listado.png)

## 36. Consulta desde el perfil del gestor

Desde el panel del gestor hemos revisado la información
de los documentos vinculados al expediente.

![Consulta desde el gestor](36_gestor.png)

## 37. Metadatos del documento

Para relacionar el archivo que hemos subido con el
que se guarda en disco hemos consultado los metadatos
en la base de datos de la aplicación.

```sql
SELECT id, expediente_id, nombre_original, nombre_almacenado
FROM documentos ORDER BY id;
```

![Metadatos del documento](37_metadatos.png)

## 38. Auditoría de documentos

También hemos consultado la base de datos de auditoría
para revisar las operaciones realizadas sobre los documentos.

```sql
SELECT fecha_hora, accion, resultado, actor_id, recurso_id, request_id
FROM logs_auditoria
WHERE accion IN ('SUBIR_DOCUMENTO', 'LISTAR_DOCUMENTOS', 'DESCARGAR_DOCUMENTO')
ORDER BY id DESC LIMIT 10;
```

![Auditoría de documentos](38_auditoria.png)

## 39. Segundo ciclo TDD y control criptográfico

En el segundo ciclo hemos trabajado el cifrado de los
PDF. Queríamos que al descargar un documento recuperásemos
el contenido original y que, si alguien modificaba el
archivo guardado, la aplicación rechazase la descarga.

### 39.1. RED

En el [commit 7d4c404](https://github.com/DaniiBaenaa/LicitaSec/commit/7d4c404)
añadimos CryptoServiceTest.java y la propiedad de
configuración. En ese momento todavía faltaba implementar
CryptoService. No tenemos la salida de Maven de ese commit
para indicar el error exacto.

### 39.2. GREEN

En el [commit f522bd7](https://github.com/DaniiBaenaa/LicitaSec/commit/f522bd7)
añadimos CryptoService, modificamos DocumentoService
y ajustamos las pruebas de CryptoServiceTest.

### 39.3. Revisión y pruebas del servicio

En el [commit de7d076](https://github.com/DaniiBaenaa/LicitaSec/commit/de7d076)
añadimos DocumentoServiceTest y la documentación del
control criptográfico. En el [commit f30660d](https://github.com/DaniiBaenaa/LicitaSec/commit/f30660d)
actualizamos esa documentación.

En el historial revisado no hemos identificado una
fase REFACTOR por separado. Los cambios se integraron
en develop mediante la [PR #12](https://github.com/DaniiBaenaa/LicitaSec/pull/12).

### 39.4. Comprobación en Ubuntu mediante WSL 2

Desde la carpeta backend, con DOCUMENT_ENCRYPTION_KEY
configurada, hemos ejecutado el siguiente comando.

```bash
bash mvnw -Dtest=CryptoServiceTest,DocumentoServiceTest test
```

Esperábamos que las dos clases se ejecutasen sin errores.
El 30 de diciembre han pasado las cuatro pruebas de cada
clase, ocho en total, sin fallos, errores ni pruebas omitidas.

![Pruebas de cifrado y documentos](39_pruebas_criptograficas.png)

## 40. Almacenamiento cifrado del PDF

Hemos iniciado sesión como cliente y hemos subido
prueba_criptografica.pdf al expediente 2. La API ha
devuelto HTTP 201 y ha asignado el identificador 1
al documento.

Para repetir las comprobaciones hemos utilizado la misma
clave durante toda la prueba. Desde backend hemos usado
ORIGINAL para la ruta del PDF, TOKEN_CLIENTE para el JWT
y PRUEBAS para el directorio temporal. Los identificadores
pueden cambiar si se repite la prueba con otros datos.

```bash
API=http://localhost:8080/api
curl -sS -H "Authorization: Bearer $TOKEN_CLIENTE" \
  -F "archivo=@$ORIGINAL;type=application/pdf" \
  -w '\nHTTP %{http_code}\n' "$API/expedientes/2/documentos"
```

Con el id de la respuesta hemos buscado el nombre interno
en PostgreSQL. Hemos utilizado el directorio por defecto.

```bash
ID=1
NOMBRE=$(docker compose exec -T postgres psql -U app_user -d licitasec_app \
  -Atc "SELECT nombre_almacenado FROM documentos WHERE id=$ID;")
CIFRADO="storage/documentos/$NOMBRE"
file "$ORIGINAL" "$CIFRADO"
wc -c "$ORIGINAL" "$CIFRADO"
sha256sum "$ORIGINAL" "$CIFRADO"
od -An -tx1 -N16 "$ORIGINAL"
od -An -tx1 -N16 "$CIFRADO"
cmp "$ORIGINAL" "$CIFRADO"
```

Esperábamos que el archivo almacenado tuviese un contenido
distinto al PDF original. El original ocupaba 621 bytes
y el almacenado 649. Las cabeceras y los hashes eran
diferentes. Los 28 bytes adicionales coinciden con los
12 del vector de inicialización y los 16 de la etiqueta
de autenticación de AES-GCM.

![Comparación del original y el archivo cifrado](40_almacenamiento_cifrado.png)

## 41. Recuperación del documento

Hemos descargado el documento a través de la API con
el mismo cliente. Esperábamos obtener HTTP 200 y recuperar
exactamente el PDF que habíamos subido.

```bash
URL="$API/documentos/$ID/descarga"
DESCARGADO="$PRUEBAS/documento_recuperado.pdf"
curl -sS -H "Authorization: Bearer $TOKEN_CLIENTE" \
  -o "$DESCARGADO" -w 'HTTP %{http_code}\n' "$URL"
sha256sum "$ORIGINAL" "$DESCARGADO"
cmp "$ORIGINAL" "$DESCARGADO"
```

La API ha devuelto HTTP 200. Los dos PDF ocupaban
621 bytes, tenían el mismo SHA-256 y al compararlos
byte a byte no hemos encontrado diferencias.

![Recuperación del PDF original](41_recuperacion_documento.png)

## 42. Manipulación del documento cifrado

### 42.1. Primera comprobación

Para comprobar la integridad hemos guardado una copia
del archivo cifrado de prueba y hemos modificado un bit
del byte situado en la posición 20, contando desde cero.
Esperábamos que la aplicación rechazase la descarga
de forma controlada.

Este es el procedimiento para repetir la prueba únicamente
con el documento ficticio del apartado 40.

```bash
(
  set -e
  COPIA=$(mktemp "$PRUEBAS/respaldo.XXXXXX")
  cp "$CIFRADO" "$COPIA"
  trap 'cp "$COPIA" "$CIFRADO"' EXIT
  sha256sum "$CIFRADO"
  python3 - "$CIFRADO" <<'PY'
import sys
with open(sys.argv[1], "r+b") as archivo:
    archivo.seek(20)
    dato = archivo.read(1)
    archivo.seek(20)
    archivo.write(bytes([dato[0] ^ 1]))
PY
  sha256sum "$CIFRADO"
  curl -sS -H "Authorization: Bearer $TOKEN_CLIENTE" \
    -o "$PRUEBAS/respuesta_manipulacion" -w 'HTTP %{http_code}\n' "$URL"
  cp "$COPIA" "$CIFRADO"
  cmp "$COPIA" "$CIFRADO"
  trap - EXIT
  sha256sum "$CIFRADO"
)
```

En la primera prueba la descarga ha fallado con HTTP 500.
Al revisar DocumentoController hemos visto que faltaba
gestionar la SecurityException que lanza el servicio
cuando falla la comprobación de integridad.

![Primera prueba con HTTP 500](42a_manipulacion_http500.png)

### 42.2. Corrección y repetición de la prueba

Hemos modificado el controlador para registrar el error
y devolver la misma respuesta que cuando el documento
no está disponible. Después hemos reiniciado el backend
con la misma clave y hemos repetido la prueba.

Esta vez hemos obtenido HTTP 404 con el mensaje
«El documento no está disponible.». Al restaurar
el archivo hemos recuperado el hash inicial.

![Descarga rechazada con HTTP 404](42b_manipulacion_corregida.png)

## 43. Permisos de acceso a los documentos

### 43.1. Acceso sin sesión y con el cliente propietario

Hemos probado el listado y la descarga primero sin
autenticarnos y después con el cliente del expediente.

```bash
LISTA="$API/expedientes/2/documentos"
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' "$URL"
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' "$LISTA"
curl -sS -H "Authorization: Bearer $TOKEN_CLIENTE" \
  -o "$PRUEBAS/verificacion.pdf" -w 'HTTP %{http_code}\n' "$URL"
curl -sS -H "Authorization: Bearer $TOKEN_CLIENTE" \
  -o /dev/null -w 'HTTP %{http_code}\n' "$LISTA"
cmp "$ORIGINAL" "$PRUEBAS/verificacion.pdf"
```

| Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|
| Descarga sin sesión | HTTP 401 | HTTP 401 |
| Listado sin sesión | HTTP 401 | HTTP 401 |
| Descarga del propietario | HTTP 200 | HTTP 200 |
| Listado del propietario | HTTP 200 | HTTP 200 |

También hemos comprobado que después de restaurar el
archivo hemos podido descargar el PDF original sin cambios.

![Acceso al listado y a la descarga](43a_permisos_documentos.png)

### 43.2. Pruebas HTTP por perfil y expediente

En DocumentoPermissionsTest hemos utilizado MockMvc
con el filtro JWT de la aplicación. Hemos simulado las
consultas a la base de datos, el servicio de documentos
y el de auditoría para probar otros usuarios sin modificar
los datos de PostgreSQL.

```bash
bash mvnw -Dtest=DocumentoPermissionsTest test
```

| Operación | Esperado | Obtenido |
|---|---|---|
| Subir, listar y descargar sin sesión | 401 | 401 |
| Subir como propietario | 201 | 201 |
| Subir como gestor, administrador u otro cliente | 403 | 403 |
| Descargar como propietario, gestor asignado o administrador | 200 | 200 |
| Listar como otro cliente o gestor ajeno | 403 | 403 |
| Descargar como otro cliente o gestor ajeno | 404 | 404 |
| Descargar cuando falla la integridad | 404 | 404 |

Han pasado los 11 casos. Para el fallo de integridad
también hemos comprobado que el controlador llama al
servicio de auditoría con el resultado ERROR.

![Pruebas HTTP de documentos](43b_pruebas_http_documentos.png)

### 43.3. Pruebas de regresión

Por último, desde backend hemos vuelto a ejecutar
todas las pruebas para comprobar que la modificación
del controlador no afectaba al resto de funcionalidades.

```bash
bash mvnw clean test
```

Esperábamos que todas pasasen. Maven ha ejecutado
35 pruebas, con 0 fallos, 0 errores y 0 pruebas omitidas.
El resultado final ha sido BUILD SUCCESS.

## 44. Instalación limpia y compilación del frontend

Para comprobar que podíamos instalar las dependencias
desde cero hemos creado un clon temporal de la rama
feature/pruebas-documentacion en Ubuntu mediante WSL 2.

Desde la raíz del proyecto hemos ejecutado estos
comandos con Node.js 22.24.0 y npm 10.9.9.

```bash
CLON_PRUEBAS=$(mktemp -d)
git clone --no-local --branch feature/pruebas-documentacion . "$CLON_PRUEBAS/LicitaSec"
cd "$CLON_PRUEBAS/LicitaSec/frontend"
npm ci
npm run lint
npm run build
```

Esperábamos poder instalar las dependencias a partir
del archivo package-lock.json y generar la carpeta
dist sin errores de análisis ni de compilación.

npm ci ha instalado 179 paquetes y ha revisado 180
sin detectar vulnerabilidades. También nos ha avisado
de que la versión 9.39.5 de ESLint ya no tiene soporte.

El análisis ha terminado sin errores y Vite 6.4.6
ha procesado 96 módulos y ha generado los archivos
de producción en la carpeta dist.

![Instalación limpia y compilación del frontend](44_instalacion_limpia_frontend.png)

## 45. Compilación del backend

Desde la rama release hemos entrado en backend con
la clave de documentos configurada. Queríamos generar
el ejecutable y comprobar que pasaban todas las pruebas.

```bash
bash mvnw clean package
cp target/backend-0.1.0.jar ../build/backend/
sha256sum target/backend-0.1.0.jar ../build/backend/backend-0.1.0.jar
grep "Tests run:" target/surefire-reports/*.txt
```

Maven ha generado el JAR con las dependencias de
Spring Boot. Los dos hashes han coincidido y en los
informes hemos comprobado que han pasado las 35
pruebas sin fallos, errores ni pruebas omitidas.

![Generación del ejecutable](45_build_backend.png)

## 46. Compilación del frontend

Desde frontend hemos repetido la instalación y el
análisis para copiar la versión compilada a la carpeta
de entrega. Las dos carpetas de destino ya estaban
creadas en build/.

```bash
npm ci && npm run lint && npm run build
cp -r dist/. ../build/frontend/
find ../build/frontend -type f
```

Esperábamos encontrar la página principal y los recursos
necesarios para abrirla. Vite ha procesado 96 módulos.
En build/frontend hemos comprobado que estaban index.html,
vite.svg y los archivos CSS y JavaScript de assets.

![Compilación y copia del frontend](46_build_frontend.png)

## 47. Ejecución de la aplicación compilada

Con PostgreSQL en funcionamiento hemos abierto dos
terminales desde la raíz del proyecto. En la primera
hemos utilizado la misma clave de las pruebas anteriores.

```bash
cd backend
java -jar ../build/backend/backend-0.1.0.jar
```

En la segunda hemos servido directamente los archivos
de la carpeta build/frontend.

```bash
python3 -m http.server 5173 --bind 127.0.0.1 --directory build/frontend
```

Esperábamos ver las convocatorias guardadas en nuestra
base de datos. Al abrir http://localhost:5173 hemos
podido ver las tres convocatorias que teníamos en local.

![Convocatorias en el frontend compilado](47_ejecucion_build.png)

## 48. Comprobación de la build en nuestro equipo

Desde la raíz del proyecto hemos comprobado las respuestas
de los dos servicios. También hemos comparado los datos
de la API con los de PostgreSQL.

```bash
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' http://localhost:5173/
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' http://localhost:8080/api/convocatorias
curl -sS http://localhost:8080/api/convocatorias | python3 -c '
import json, sys
datos = json.load(sys.stdin)
for convocatoria in datos:
    print(convocatoria["id"], convocatoria["titulo"])
print("Total:", len(datos))
'
docker compose exec -T postgres psql -U app_user -d licitasec_app -c "SELECT id, titulo FROM convocatorias ORDER BY id;"
find build -type f
```

Esperábamos obtener HTTP 200 en los dos casos y que
coincidiesen los identificadores y los títulos.
Los dos servicios han respondido con HTTP 200 y hemos
obtenido las mismas tres convocatorias en distinto orden.

![Comprobación de la API, PostgreSQL y la build](48_verificacion_build.png)

Estas pruebas corresponden a la rama release creada
desde la [PR #13](https://github.com/DaniiBaenaa/LicitaSec/pull/13).
Las instrucciones para repetirlas están en el
[README del proyecto](../../README.md#61-ejecutar-la-build-en-linux).

## Conclusión

Hemos comprobado el funcionamiento de los tres perfiles
y hemos seguido un expediente desde su presentación
hasta su resolución.

En las pruebas de documentos hemos podido comparar
el PDF original con el archivo guardado en disco y
con el que hemos descargado desde la aplicación.
Al modificar el archivo cifrado hemos detectado un
error en la respuesta del servidor. Después de corregirlo
hemos repetido la prueba y hemos comprobado que podemos
volver a descargar el PDF una vez restaurado.

Con el clon limpio hemos comprobado la instalación
y la compilación del frontend en nuestro equipo.
También hemos ejecutado las dos builds en local.
Queda pendiente comprobar la aplicación completa
desde la rama release en otra máquina Linux.
