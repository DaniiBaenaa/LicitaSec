# LicitaSec

[Cómo ejecutar la versión compilada en Linux](#61-ejecutar-la-build-en-linux)

## Grupo 14

- Roc Reverté Inglés
- Daniel Baena Sánchez

Inicialmente nos hemos repartido el trabajo de
forma que Roc se encarga principalmente del
frontend y de la documentación, mientras que
Daniel se encarga del backend y de las bases
de datos.

Durante el desarrollo también hemos realizado
cambios en el backend para completar las
validaciones, los permisos y las pruebas de
seguridad de la aplicación.

## 1. Sobre el proyecto

LicitaSec es una aplicación web para la consulta
y gestión de licitaciones públicas.

Nuestro objetivo es desarrollar una aplicación
que permita realizar diferentes acciones según
el perfil del usuario, aplicando los controles
de seguridad que hemos trabajado en la asignatura.

En la primera fase de la AA1.2 nos hemos
centrado en configurar el entorno, crear las dos
bases de datos y conseguir que el frontend muestre
información real obtenida a través del backend.

Una vez comprobado que todas las partes se
comunican correctamente, hemos implementado
el inicio y cierre de sesión, los permisos
según el perfil del usuario, la gestión de
expedientes y el registro de los eventos
de auditoría.

También hemos realizado diferentes pruebas
para comprobar que los controles de seguridad
funcionan tanto desde el frontend como
directamente desde la API.

## 2. Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 3.3.5 |
| React | 18.3.1 |
| React DOM | 18.3.1 |
| Vite | 6.4.6 |
| Axios | 1.22.0 |
| Node.js | 22 |
| PostgreSQL | 16.4 |
| Docker | 29.8.2 |
| Docker Compose | 5.6.0 |

Hemos utilizado Visual Studio Code como editor,
GitHub y GitHub Desktop para trabajar en equipo
y Ubuntu mediante WSL 2 como entorno de desarrollo
y pruebas.

También hemos utilizado Spring Security para
gestionar la autenticación y los permisos,
BCrypt para almacenar las contraseñas mediante
hashes y JWT para identificar a los usuarios
autenticados.

Para las pruebas automáticas del backend hemos
utilizado JUnit, Mockito y MockMvc.

## 3. Funcionamiento de la aplicación

El frontend está desarrollado con React y se
comunica con el backend mediante Axios.

El backend está desarrollado con Spring Boot
y es el encargado de comprobar los permisos,
validar los datos recibidos y realizar las
consultas a las bases de datos.

El funcionamiento general es el siguiente:

React -> API REST -> Spring Boot -> PostgreSQL

### 3.1. Bases de datos

Hemos creado dos bases de datos independientes:

- licitasec_app: datos de la aplicación.
- licitasec_audit: registros internos de auditoría.

En licitasec_app tenemos las siguientes tablas:

- usuarios
- convocatorias
- expedientes

En licitasec_audit tenemos la tabla:

- logs_auditoria

Cada base de datos tiene su propio usuario
y sus propios permisos.

El usuario app_user se utiliza para las
operaciones de la aplicación y el usuario
audit_user para consultar y registrar los
eventos de auditoría.

Hemos configurado los permisos para evitar
que un usuario SQL pueda conectarse a la
base de datos que no le corresponde.

Además, audit_user puede consultar e insertar
registros de auditoría, pero no puede modificarlos
ni eliminarlos mediante UPDATE o DELETE.

### 3.2. Perfiles de usuario

Actualmente tenemos tres perfiles de usuario
con diferentes funcionalidades.

#### CLIENTE

- Consultar las convocatorias disponibles.
- Presentar un expediente.
- Consultar sus propios expedientes.
- Consultar el estado de sus propuestas.
- Cerrar sesión.

#### GESTOR

- Consultar los expedientes presentados.
- Iniciar la evaluación de un expediente.
- Adjudicar o denegar un expediente.
- Consultar el estado de los expedientes.
- Cerrar sesión.

#### ADMIN

- Consultar las convocatorias.
- Crear nuevas convocatorias.
- Consultar los expedientes.
- Consultar los registros de auditoría.
- Cerrar sesión.

Las convocatorias también se pueden consultar
sin iniciar sesión.

Una vez que el usuario inicia sesión, el frontend
muestra el panel correspondiente a su perfil.

El backend vuelve a comprobar los permisos
en cada petición para evitar que un usuario
pueda realizar acciones que no le corresponden
accediendo directamente a la API.

### 3.3. Gestión de expedientes

Cuando un cliente presenta un expediente,
este se guarda inicialmente con el estado
PRESENTADO.

A partir de este momento, el gestor puede
iniciar su evaluación y posteriormente
adjudicarlo o denegarlo.

Los estados que hemos definido son los siguientes:

| Estado | Descripción |
|---|---|
| PRESENTADO | El cliente ha presentado el expediente |
| EN_EVALUACION | El gestor ha iniciado la evaluación |
| ADJUDICADO | El expediente ha sido adjudicado |
| DENEGADO | El expediente ha sido denegado |

Los cambios de estado permitidos son:

- PRESENTADO -> EN_EVALUACION
- EN_EVALUACION -> ADJUDICADO
- EN_EVALUACION -> DENEGADO

Una vez que un expediente ha sido adjudicado
o denegado, no se permiten más cambios de estado.

También hemos implementado comprobaciones para
evitar que un gestor pueda modificar un expediente
que ya tiene asignado otro gestor.

### 3.4. Registro de auditoría

Hemos implementado un sistema de auditoría
para guardar información sobre las acciones
que se realizan dentro de la aplicación.

Algunos de los eventos que registramos son:

- Inicios de sesión correctos.
- Intentos de inicio de sesión incorrectos.
- Creación de convocatorias.
- Presentación de expedientes.
- Cambios de estado.
- Intentos de realizar cambios de estado no permitidos.

Cada registro contiene los siguientes campos:

| Campo | Descripción |
|---|---|
| id | Identificador del registro |
| fecha_hora | Fecha y hora del evento |
| accion | Acción realizada |
| resultado | Resultado de la operación |
| request_id | Identificador asociado al evento |
| actor_id | Identificador del usuario |
| recurso_id | Identificador del recurso afectado |

De esta forma podemos consultar qué usuario
ha realizado una acción, cuándo la ha realizado
y cuál ha sido el resultado.

### 3.5. Control criptográfico de documentos

Hemos añadido la opción de subir documentos PDF
a los expedientes y descargarlos a través de la API.

Antes de guardar el documento comprobamos el nombre,
la extensión, la cabecera del PDF y que el tamaño
no supere los 10 MB. En disco utilizamos un nombre
interno generado mediante un UUID.

En DocumentoService utilizamos CryptoService para
cifrar el contenido antes de guardarlo y descifrarlo
cuando un usuario con permisos solicita la descarga.

Hemos utilizado AES-256-GCM con un vector de
inicialización aleatorio de 12 bytes por documento
y una etiqueta de autenticación de 16 bytes.
La clave tiene 32 bytes y la configuramos en Base64
mediante DOCUMENT_ENCRYPTION_KEY.

Por defecto, al arrancar desde backend, los archivos
se guardan en `backend/storage/documentos/`. Podemos
cambiar la ruta con DOCUMENTOS_DIR.

Si se modifica el contenido cifrado, la aplicación
rechaza la descarga y devuelve HTTP 404 con el mensaje
«El documento no está disponible.».

En el [control criptográfico](docs/control_criptografico.md)
explicamos cómo hemos implementado el cifrado y qué
limitaciones tiene.

## 4. Estructura del proyecto

- build/backend/: ejecutable de Spring Boot.
- build/frontend/: archivos compilados de React.
- backend/: código del backend.
- backend/src/main/: código de la aplicación.
- backend/src/test/: pruebas automáticas.
- frontend/: código del frontend.
- frontend/src/components/: componentes de React.
- frontend/src/services/: comunicación con la API.
- database/: script de creación de las bases de datos.
- docs/: documentación del proyecto.
- docs/evidencias/: evidencias de las pruebas realizadas.
- docker-compose.yml: configuración de PostgreSQL.

## 5. Requisitos para ejecutar el proyecto

Antes de arrancar la aplicación necesitamos tener:

- Linux o Ubuntu mediante WSL 2.
- Git.
- Java JDK 21.
- Node.js 22.
- npm.
- OpenSSL, curl y Python 3.

Node.js y npm solo hacen falta para trabajar con el
código del frontend o volver a compilarlo.
- Docker y Docker Compose.

En caso de utilizar Windows con WSL 2, hay que
activar la integración de Ubuntu en Docker Desktop.

También tenemos que comprobar que los siguientes
puertos estén disponibles:

| Puerto | Servicio |
|---|---|
| 5432 | PostgreSQL |
| 8080 | Spring Boot |
| 5173 | Frontend |

## 6. Cómo arrancar el proyecto

### 6.1. Ejecutar la build en Linux

Hemos preparado la rama release desde develop después
de integrar la [PR #13](https://github.com/DaniiBaenaa/LicitaSec/pull/13)
en el commit `21d9a23`. Para probar la versión compilada
utilizamos los archivos que hay en build/.

#### Preparar el clon y las bases de datos

En un equipo Linux con los puertos del apartado 5
libres, abrimos una terminal Bash en una carpeta nueva.

```bash
git clone --branch release --single-branch https://github.com/DaniiBaenaa/LicitaSec.git
cd LicitaSec
git rev-parse HEAD
find build -type f
docker compose up -d
docker compose ps
docker compose exec -T postgres pg_isready -U app_user -d licitasec_app
```

Anotamos el identificador del commit que estamos probando.
Cuando PostgreSQL acepte conexiones, comprobamos las dos bases.

```bash
docker compose exec -T postgres psql -U app_user -d licitasec_app -c "SELECT id, titulo FROM convocatorias ORDER BY id;"
docker compose exec -T postgres psql -U audit_user -d licitasec_audit -c "SELECT COUNT(*) FROM logs_auditoria;"
```

El clon de Git no crea un volumen nuevo si Docker ya
tenía uno para el proyecto. Para la comprobación desde
cero utilizamos otra máquina o una máquina virtual Linux
sin datos anteriores de LicitaSec.

#### Terminal 1. Arrancar el backend compilado

En una instalación nueva generamos la clave de pruebas.
Si ya tenemos documentos guardados, cargamos la clave
anterior como explicamos en el apartado 6.3 y omitimos
la línea de generación.

```bash
cd backend
export DOCUMENT_ENCRYPTION_KEY="$(openssl rand -base64 32)"
java -jar ../build/backend/backend-0.1.0.jar
```

Arrancamos desde backend para mantener la ruta de los
documentos. Dejamos la terminal abierta.

#### Terminal 2. Servir el frontend compilado

Abrimos otra terminal en la raíz del mismo clon.

```bash
python3 -m http.server 5173 --bind 127.0.0.1 --directory build/frontend
```

#### Comprobar la aplicación y pasar las pruebas

Abrimos [LicitaSec](http://localhost:5173) y pulsamos
Actualizar. Desde una tercera terminal comprobamos
que los dos servicios devuelven HTTP 200.

```bash
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' http://localhost:5173/
curl -sS -w '\nHTTP %{http_code}\n' http://localhost:8080/api/convocatorias
```

Comparamos los títulos y los identificadores con la
consulta SQL anterior. En nuestro equipo teníamos tres
convocatorias. En una instalación nueva pueden aparecer
menos porque solo se cargan los datos de database/init.sql.

Con las cuentas del apartado 7 comprobamos que el cliente
puede consultar sus expedientes, el gestor puede acceder
a su panel y el administrador puede consultar la auditoría.

Al terminar, detenemos el JAR con Ctrl + C en la primera
terminal y ejecutamos desde backend, con la misma clave,
`bash mvnw clean test`. Comprobamos el resumen de Maven
y anotamos el resultado junto al commit de la prueba.
Para volver a arrancar el JAR reutilizamos la misma clave.

Los apartados 6.2 a 6.6 explican cómo trabajar desde
el código fuente. Partimos de la raíz del clon.

### 6.2. Arrancar las bases de datos

Desde la carpeta raíz del proyecto:

```bash
docker compose up -d
```

Para comprobar que PostgreSQL está funcionando:

```bash
docker compose ps
```

La primera vez que se inicializa el volumen,
el script database/init.sql crea las bases de
datos, los usuarios SQL, las tablas y los datos
de prueba.

Si el contenedor ya existe y está detenido,
podemos volver a arrancarlo mediante:

```bash
docker compose start postgres
```

Los datos se mantienen almacenados en el
volumen de Docker aunque apaguemos el ordenador.

Los cambios realizados en init.sql no se
aplican automáticamente sobre un volumen
que ya ha sido inicializado.

### 6.3. Configurar la clave y arrancar el backend

Desde la raíz del proyecto entramos en el backend.

```bash
cd backend
```

Antes de arrancar la aplicación o ejecutar las pruebas
tenemos que configurar DOCUMENT_ENCRYPTION_KEY.
Si falta, si el valor no es Base64 válido o si al
decodificarlo no obtenemos 32 bytes, el backend
no arranca.

Para una instalación nueva de pruebas podemos generar
la clave una sola vez en Ubuntu.

```bash
export DOCUMENT_ENCRYPTION_KEY="$(openssl rand -base64 32)"
```

Si ya tenemos documentos cifrados, necesitamos la misma
clave con la que los guardamos. La variable solo se
mantiene en la terminal actual y sus procesos.
Guardamos la clave fuera del repositorio en un gestor
de secretos si queremos volver a utilizar esos archivos.

Para cargar una clave existente en otra terminal Bash
podemos introducirla sin mostrarla en pantalla.

```bash
read -rsp "Clave de documentos en Base64: " DOCUMENT_ENCRYPTION_KEY
echo
export DOCUMENT_ENCRYPTION_KEY
```

Una vez configurada la clave arrancamos Spring Boot.

```bash
bash mvnw spring-boot:run
```

Si aparece un error relacionado con los saltos
de línea de Windows, podemos convertir el
archivo mvnw a formato LF:

```bash
sed -i 's/\r$//' mvnw
```

Después volvemos a ejecutar el comando anterior.

Una vez arrancado el backend, podemos consultar
las convocatorias desde:

http://localhost:8080/api/convocatorias

También podemos comprobar que la API responde
desde la terminal mediante:

```bash
curl -i http://localhost:8080/api/convocatorias
```

### 6.4. Arrancar el frontend

Sin cerrar la terminal del backend, abrimos
otra terminal desde la raíz del proyecto:

```bash
cd frontend
npm ci
npm run dev
```

La aplicación estará disponible en:

http://localhost:5173

Hemos comprobado la instalación con npm ci desde
un clon limpio en Ubuntu mediante WSL 2. En el
apartado 8.3 hemos incluido el resultado.

### 6.5. Ejecutar las pruebas del backend

Desde backend, con la clave del apartado 6.3
configurada en la terminal, ejecutamos las pruebas.
Si utilizamos la misma terminal que para Spring Boot,
primero lo detenemos con Ctrl + C.

```bash
bash mvnw clean test
```

Este comando elimina los archivos de compilaciones
anteriores, vuelve a compilar el proyecto y
ejecuta las pruebas.

Los informes de las pruebas se generan en:

backend/target/surefire-reports/

### 6.6. Detener la aplicación

Para detener el frontend y el backend podemos
pulsar Ctrl + C en sus respectivas terminales.

Para detener PostgreSQL sin eliminar los datos
guardados utilizamos el siguiente comando desde
la raíz del proyecto:

```bash
docker compose stop
```

## 7. Usuarios de prueba

Actualmente tenemos tres usuarios ficticios
creados en la base de datos.

| Rol | Correo |
|---|---|
| CLIENTE | empresa@licitasec.local |
| GESTOR | tecnico@licitasec.local |
| ADMIN | admin@licitasec.local |

La contraseña que utilizamos en el entorno
local de pruebas es 123456.

Las contraseñas se almacenan en la base de
datos mediante hashes BCrypt.

Hemos utilizado estos usuarios para comprobar
el funcionamiento de los diferentes perfiles
y los permisos de cada uno de ellos.

Estas credenciales son únicamente para realizar
las pruebas de la asignatura y no deben utilizarse
en un entorno de producción.

## 8. Pruebas realizadas

### 8.1. Consulta de convocatorias

Para comprobar los datos directamente desde
PostgreSQL hemos utilizado:

```bash
docker compose exec postgres psql -U app_user -d licitasec_app -c "SELECT id, titulo FROM convocatorias ORDER BY id;"
```

Resultado esperado: que aparezcan las mismas
convocatorias que tenemos en el frontend.

Resultado obtenido: aparecen las dos convocatorias
iniciales y la nueva convocatoria que hemos
creado desde el panel del administrador.

Los datos coinciden con los que devuelve la API
y con los que muestra React.

### 8.2. Separación de las bases de datos

Hemos intentado acceder a la base de datos de
auditoría con el usuario de aplicación:

```bash
docker compose exec -T postgres psql -U app_user -d licitasec_audit -c "SELECT COUNT(*) FROM logs_auditoria;"
```

También hemos realizado la prueba contraria:

```bash
docker compose exec -T postgres psql -U audit_user -d licitasec_app -c "SELECT COUNT(*) FROM usuarios;"
```

Resultado esperado: acceso denegado.

Resultado obtenido: PostgreSQL rechaza las
dos conexiones por falta del permiso CONNECT.

También hemos comprobado los permisos que
tiene audit_user sobre la tabla logs_auditoria.

| Permiso | Resultado |
|---|---|
| SELECT | Permitido |
| INSERT | Permitido |
| UPDATE | Denegado |
| DELETE | Denegado |

### 8.3. Instalación limpia y compilación del frontend

Desde un clon limpio de nuestra rama hemos entrado
en frontend y hemos ejecutado los siguientes comandos
con Node.js 22.24.0 y npm 10.9.9.

```bash
npm ci
npm run lint
npm run build
```

Esperábamos instalar las dependencias, comprobar
el código y generar los archivos de producción.

npm ci ha instalado 179 paquetes y ha revisado 180
sin detectar vulnerabilidades. También nos ha avisado
de que ESLint 9.39.5 ya no tiene soporte.

El análisis ha terminado sin errores y Vite 6.4.6
ha procesado 96 módulos y generado los archivos
de producción en frontend/dist/.

[Ver la captura de la instalación y la compilación](docs/evidencias/44_instalacion_limpia_frontend.png)

### 8.4. Error de conexión con el backend

También hemos probado qué ocurre si el backend
deja de funcionar mientras tenemos abierta
la aplicación.

Para ello hemos realizado los siguientes pasos:

1. Detener Spring Boot.
2. Pulsar Actualizar en el frontend.
3. Comprobar que aparece el mensaje de error.
4. Volver a arrancar Spring Boot.
5. Volver a pulsar Actualizar.

El resultado ha sido el esperado. La aplicación
muestra el error y vuelve a cargar los datos
cuando se recupera la conexión.

### 8.5. Autenticación y permisos

Hemos realizado diferentes peticiones directamente
a la API mediante curl para comprobar que los
permisos también se aplican desde el backend.

Primero hemos realizado las peticiones sin
iniciar sesión.

| Método | Endpoint | Resultado |
|---|---|---|
| GET | /api/convocatorias | 200 |
| GET | /api/expedientes | 401 |
| GET | /api/audit/logs | 401 |
| POST | /api/auth/logout | 401 |

Después hemos iniciado sesión con el usuario
CLIENTE y hemos repetido diferentes peticiones
utilizando el mismo token JWT.

| Método | Endpoint | Resultado |
|---|---|---|
| GET | /api/expedientes/mios | 200 |
| GET | /api/expedientes | 403 |
| GET | /api/audit/logs | 403 |
| GET | /api/expedientes/mios | 200 |

Durante estas pruebas hemos detectado que
inicialmente el backend devolvía un código
401 cuando un usuario autenticado intentaba
acceder a un recurso para el que no tenía
permisos.

Hemos corregido la configuración de Spring
Security y hemos vuelto a realizar las pruebas.

Actualmente diferenciamos los siguientes casos:

- 401: el usuario no está autenticado correctamente.
- 403: el usuario está autenticado pero no tiene permisos.

También hemos comprobado que después de recibir
un error 403 el cliente puede seguir consultando
sus propios expedientes sin volver a iniciar sesión.

### 8.6. Validación de expedientes

Hemos implementado validaciones en el frontend
y en el backend para comprobar los datos que
introduce el cliente al presentar una propuesta.

Para comprobar las validaciones del backend
hemos enviado directamente peticiones a la API
mediante curl sin utilizar el formulario de React.

Los resultados obtenidos han sido los siguientes:

| Prueba | Código HTTP |
|---|---|
| Importe negativo | 400 |
| Importe igual a cero | 400 |
| Importe superior al presupuesto máximo | 400 |
| Resumen vacío | 400 |
| Convocatoria inexistente | 404 |
| Importe con más de dos decimales | 400 |

En todos estos casos el backend ha rechazado
la petición y ha devuelto un mensaje indicando
el motivo del error.

### 8.7. Persistencia de expedientes

Antes de presentar un nuevo expediente hemos
consultado los registros que teníamos guardados
en PostgreSQL.

```bash
docker compose exec -T postgres psql -U app_user -d licitasec_app -c "SELECT id, convocatoria_id, empresa_id, importe_ofertado, estado FROM expedientes ORDER BY id;"
```

Inicialmente teníamos dos expedientes.

Después hemos presentado un nuevo expediente
con un importe de 98.500 euros y hemos vuelto
a realizar la misma consulta.

Resultado esperado: que aparezca un nuevo
expediente con el estado PRESENTADO.

Resultado obtenido: aparece un tercer expediente
con el importe indicado y asociado al cliente
que ha realizado la petición.

También hemos comprobado que se ha generado
el registro correspondiente en la base de
datos de auditoría.

### 8.8. Cambios de estado

Hemos utilizado el expediente número 3 para
comprobar los cambios de estado permitidos.

Primero hemos intentado pasar directamente
del estado PRESENTADO al estado ADJUDICADO.

Resultado esperado: que el backend rechace
la operación.

Resultado obtenido: el backend devuelve un
código 400 y el expediente mantiene el estado
PRESENTADO.

Después hemos realizado los cambios de estado
en el orden permitido.

| Estado inicial | Nuevo estado | Código HTTP |
|---|---|---|
| PRESENTADO | ADJUDICADO | 400 |
| PRESENTADO | EN_EVALUACION | 200 |
| EN_EVALUACION | DENEGADO | 200 |

Finalmente hemos consultado PostgreSQL y hemos
comprobado que el expediente tiene el estado
DENEGADO y el identificador del gestor que
ha realizado la operación.

También hemos iniciado sesión como cliente
y hemos comprobado que aparece el mismo estado
en el apartado Mis expedientes.

### 8.9. Comprobación de los registros de auditoría

Para comprobar los eventos relacionados con
el expediente número 3 hemos utilizado:

```bash
docker compose exec -T postgres psql -U audit_user -d licitasec_audit -c "SELECT id, fecha_hora, accion, resultado, actor_id, recurso_id FROM logs_auditoria WHERE recurso_id = '3' AND (accion = 'CREAR_EXPEDIENTE' OR accion LIKE 'CAMBIO_ESTADO%') ORDER BY id;"
```

Los registros obtenidos durante las pruebas
han sido los siguientes:

| ID | Acción | Resultado |
|---|---|---|
| 23 | CREAR_EXPEDIENTE | OK |
| 25 | CAMBIO_ESTADO | DENIED |
| 26 | CAMBIO_ESTADO_EN_EVALUACION | OK |
| 27 | CAMBIO_ESTADO_DENEGADO | OK |

De esta forma hemos comprobado que podemos
seguir las diferentes acciones realizadas
sobre un mismo expediente, incluyendo los
intentos de cambio de estado no permitidos.

### 8.10. Pruebas automáticas del backend

Desde backend y con la clave configurada hemos ejecutado
todas las pruebas después de corregir la respuesta
que recibíamos al descargar un documento manipulado.

```bash
bash mvnw clean test
```

| Archivo | Pruebas | Fallos | Errores |
|---|---|---|---|
| SecurityPermissionsTest.java | 4 | 0 | 0 |
| ExpedienteValidacionTest.java | 12 | 0 | 0 |
| CryptoServiceTest.java | 4 | 0 | 0 |
| DocumentoServiceTest.java | 4 | 0 | 0 |
| DocumentoPermissionsTest.java | 11 | 0 | 0 |
| Total | 35 | 0 | 0 |

El resultado final de Maven ha sido el siguiente.

```text
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 8.11. Primer ciclo TDD

Hemos realizado un ciclo TDD para comprobar
que un usuario sin autenticar no pueda cerrar
sesión mediante la API.

#### RED

Primero hemos creado una prueba que esperaba
recibir un código 401 al realizar una petición
a /api/auth/logout sin estar autenticado.

La prueba ha fallado porque el backend devolvía
un código 200.

```text
Status expected:<401> but was:<200>
```

#### GREEN

Hemos modificado la configuración de Spring
Security para que sea necesario estar autenticado
para realizar esta operación.

Después hemos vuelto a ejecutar las pruebas
y las cuatro se han completado correctamente.

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

#### REFACTOR

Una vez comprobado que las pruebas funcionaban,
hemos reorganizado parte de la configuración
de seguridad para facilitar su mantenimiento.

Finalmente hemos vuelto a ejecutar las pruebas
para comprobar que los cambios realizados no
afectaban al funcionamiento anterior.

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

Las capturas de las tres fases están en
[las evidencias de las pruebas](docs/evidencias/README.md).

### 8.12. Segundo ciclo TDD y pruebas de documentos

En la [PR #12](https://github.com/DaniiBaenaa/LicitaSec/pull/12)
hemos integrado las pruebas y el control criptográfico.
Primero añadimos CryptoServiceTest y después
implementamos el cifrado en CryptoService y lo
integramos en DocumentoService.

En el apartado 39 de las [evidencias](docs/evidencias/README.md)
hemos enlazado los commits de RED y GREEN.
No disponemos de la salida original de RED ni hemos
identificado un commit independiente de refactorización.

Para repetir las comprobaciones desde backend con
la clave configurada hemos utilizado estos comandos.

```bash
bash mvnw -Dtest=CryptoServiceTest,DocumentoServiceTest test
bash mvnw -Dtest=DocumentoPermissionsTest test
```

Han pasado las ocho pruebas de cifrado y documentos
y los once casos HTTP con MockMvc. Hemos simulado
los datos de distintos clientes y gestores para
comprobar los permisos sobre cada expediente.

También hemos subido un PDF de 621 bytes. El archivo
guardado ocupaba 649 bytes y su contenido era distinto.
Al descargarlo hemos recuperado los 621 bytes originales
y hemos comprobado que los dos PDF eran idénticos.

Al modificar un byte del archivo cifrado recibíamos
HTTP 500. Después de corregir DocumentoController
hemos repetido la prueba y hemos obtenido HTTP 404.
Al restaurar el archivo hemos vuelto a descargarlo
correctamente.

## 9. Organización del repositorio

Para trabajar en paralelo estamos utilizando
GitFlow con las siguientes ramas:

- main: versión estable del proyecto.
- develop: rama donde integramos los cambios.
- feature/backend-db: configuración inicial del backend y las bases de datos.
- feature/frontend-docs: frontend inicial y documentación.
- feature/auth-rbac-tdd: autenticación, permisos y pruebas.
- feature/frontend-perfiles: paneles de usuario e integración con el backend.
- feature/gestion-documentos: subida y descarga de PDF.
- feature/crypto-documents-daniel: cifrado de documentos.
- feature/pruebas-documentacion: pruebas HTTP y documentación.
- release: preparación de la versión de entrega.

Durante esta segunda fase también hemos realizado
cambios en las validaciones del backend, las
pruebas automáticas y la configuración de seguridad
desde la rama feature/frontend-perfiles.

Integramos los cambios mediante Pull Requests
vinculadas a las issues correspondientes.

## 10. Estado del proyecto - 30/12/2026

Tareas realizadas:

- [x] Repartición del trabajo.
- [x] Configuración del repositorio.
- [x] Creación de las dos bases de datos.
- [x] Configuración de los permisos SQL.
- [x] Definición del formato de los logs.
- [x] Creación de la API de convocatorias.
- [x] Desarrollo del frontend con React.
- [x] Conexión entre React, Spring Boot y PostgreSQL.
- [x] Comprobación de errores de conexión.
- [x] Compilación del frontend.
- [x] Inicio y cierre de sesión.
- [x] Autenticación mediante JWT.
- [x] Almacenamiento de contraseñas mediante BCrypt.
- [x] Implementación de los tres perfiles de usuario.
- [x] Control de acceso según el rol.
- [x] Creación de convocatorias.
- [x] Presentación y consulta de expedientes.
- [x] Validación de datos en el frontend y el backend.
- [x] Control de los cambios de estado.
- [x] Registro automático de eventos de auditoría.
- [x] Comprobación de la persistencia de los datos.
- [x] Comprobación de los permisos SQL de auditoría.
- [x] Primer ciclo TDD.
- [x] Subida y descarga de documentos PDF.
- [x] Cifrado y comprobación de integridad de los documentos.
- [x] Pruebas de permisos con usuarios simulados del mismo rol.
- [x] Ejecución de las 35 pruebas automáticas del backend.
- [x] Instalación limpia, análisis y compilación del frontend.

- [x] Generación de las dos builds en build/ desde release.
- [x] Ejecución local del JAR y del frontend compilado.

Tareas pendientes:

- [ ] Revisar la trazabilidad del segundo ciclo TDD en la PR.

- [ ] Revisar la gestión de las credenciales.
- [ ] Verificación de la build desde un clon limpio.
- [ ] Comprobación del proyecto en otra máquina Linux.
- [ ] Etiquetar el commit verificado como `v1.0.0-aa1.2` y publicar la release.

## 11. Documentación

Dentro de la carpeta docs se encuentra la
documentación técnica del proyecto:

- [Modelo de datos y logs](docs/modelo_datos_logs.md)
- [Contrato de la API](docs/contrato_api.md)
- [Diagramas de flujo de datos](docs/LicitaSec_DFD.drawio)
- [Decisiones técnicas](docs/decisiones.md)
- [Uso de IA](docs/uso_ia.md)
- [Control criptográfico](docs/control_criptografico.md)
- [Evidencias de las pruebas](docs/evidencias/README.md)

## 12. Seguridad

Durante el desarrollo de la aplicación hemos
implementado diferentes medidas de seguridad:

- Separación de las bases de datos.
- Configuración de permisos SQL.
- Almacenamiento de contraseñas mediante BCrypt.
- Autenticación mediante JWT.
- Autorización mediante Spring Security.
- Comprobación de permisos desde el backend.
- Consultas SQL parametrizadas.
- Validación de los datos recibidos.
- Control de los cambios de estado.
- Registro de eventos de auditoría.
- Configuración de CORS.
- Gestión de errores desde el frontend.

El frontend no accede directamente a PostgreSQL
y las credenciales de las bases de datos no
se encuentran en el código de React.

Aunque el frontend muestra diferentes opciones
según el usuario que ha iniciado sesión, los
permisos también se comprueban desde el backend.

De esta forma evitamos que un usuario pueda
saltarse los controles del frontend realizando
peticiones directamente a la API.

El proyecto todavía se encuentra en desarrollo.

Las credenciales que tenemos actualmente son
para el entorno local de pruebas.

La clave de cifrado de los documentos debe mantenerse
fuera del repositorio y de las capturas. Si la perdemos
no podremos recuperar los PDF cifrados con ella.
