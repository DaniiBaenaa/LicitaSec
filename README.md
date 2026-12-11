
# LicitaSec

Proyecto de la asignatura de Programación Segura
del grado de Ingeniería de Ciberseguridad.

## Grupo 14

- Roc Reverté Inglés
- Daniel Baena Sánchez

Nos hemos repartido el trabajo de forma que Roc
se encarga principalmente del frontend y de la
documentación, mientras que Daniel se encarga
del backend y de las bases de datos.

## 1. Sobre el proyecto

LicitaSec es una aplicación web para la consulta
y gestión de licitaciones públicas.

Nuestro objetivo es desarrollar una aplicación
que permita realizar diferentes acciones según
el perfil del usuario, aplicando los controles
de seguridad que hemos trabajado en la asignatura.

Para esta primera fase de la AA1.2 nos hemos
centrado en configurar el entorno, crear las dos
bases de datos y conseguir que el frontend muestre
información real obtenida a través del backend.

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
GitHub para trabajar en equipo y Ubuntu mediante
WSL 2 como entorno de desarrollo y pruebas.

## 3. Funcionamiento de la aplicación

El frontend está desarrollado con React y se
comunica con el backend mediante Axios.

El backend está desarrollado con Spring Boot
y es el encargado de consultar las bases de datos.

El funcionamiento general es el siguiente:

React -> API REST -> Spring Boot -> PostgreSQL

Hemos creado dos bases de datos independientes:

- licitasec_app: datos de la aplicación.
- licitasec_audit: registros internos de auditoría.

Cada una tiene su propio usuario y sus propios
permisos para evitar que el usuario de aplicación
pueda acceder a los registros de auditoría.

## 4. Estructura del proyecto

- backend/: código del backend.
- frontend/: código del frontend.
- database/: script de creación de las bases de datos.
- docs/: documentación y evidencias del proyecto.
- docker-compose.yml: configuración de PostgreSQL.

## 5. Requisitos para ejecutar el proyecto

Antes de arrancar la aplicación necesitamos tener:

- Linux o Ubuntu mediante WSL 2.
- Git.
- Java JDK 21.
- Node.js 22.
- npm.
- Docker y Docker Compose.

En caso de utilizar Windows con WSL 2, hay que
activar la integración de Ubuntu en Docker Desktop.

## 6. Cómo arrancar el proyecto

### 6.1. Clonar el repositorio

Desde una terminal:

```bash
git clone https://github.com/DaniiBaenaa/LicitaSec.git
cd LicitaSec
git checkout develop
```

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

### 6.3. Arrancar el backend

Abrimos una terminal y entramos en la carpeta
del backend:

```bash
cd backend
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

Durante el desarrollo hemos instalado las
dependencias mediante npm install. Nos falta
comprobar la instalación desde un clon limpio
utilizando npm ci.

## 7. Usuarios de prueba

Actualmente tenemos tres usuarios ficticios
creados en la base de datos.

| Rol | Correo |
|---|---|
| CLIENTE | empresa@licitasec.local |
| GESTOR | tecnico@licitasec.local |
| ADMIN | admin@licitasec.local |

De momento estos usuarios tienen hashes ficticios,
ya que todavía no hemos implementado el inicio
de sesión.

## 8. Pruebas realizadas

### 8.1. Consulta de convocatorias

Para comprobar los datos directamente desde
PostgreSQL hemos utilizado:

```bash
docker compose exec postgres psql -U app_user -d licitasec_app -c "SELECT * FROM convocatorias;"
```

Resultado esperado: las dos convocatorias de prueba.

Resultado obtenido: aparecen las dos convocatorias
y coinciden con las que muestra el frontend.

### 8.2. Separación de las bases de datos

Hemos intentado acceder a la base de datos de
auditoría con el usuario de aplicación:

```bash
docker compose exec postgres psql -U app_user -d licitasec_audit -c "SELECT current_database();"
```

También hemos realizado la prueba contraria:

```bash
docker compose exec postgres psql -U audit_user -d licitasec_app -c "SELECT current_database();"
```

Resultado esperado: acceso denegado.

Resultado obtenido: PostgreSQL rechaza las
conexiones por falta del permiso CONNECT.

Nos queda guardar una captura completa de la
primera prueba.

### 8.3. Comprobación del frontend

Desde la carpeta frontend:

```bash
npm run lint
npm run build
```

Resultado esperado: que ambos comandos se ejecuten
sin errores.

Resultado obtenido: ambos comandos se han
ejecutado correctamente en Ubuntu WSL 2.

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

## 9. Organización del repositorio

Para trabajar en paralelo estamos utilizando
GitFlow con las siguientes ramas:

- main: versión estable del proyecto.
- develop: rama donde integramos los cambios.
- feature/backend-db: trabajo del backend.
- feature/frontend-docs: frontend y documentación.

Cada uno trabaja en su rama y después integramos
los cambios mediante Pull Requests vinculadas
a las issues correspondientes.

## 10. Estado del proyecto - 11/12/2026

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

Tareas pendientes:

- [ ] Inicio y cierre de sesión.
- [ ] Permisos según el rol y el recurso.
- [ ] Gestión de archivos.
- [ ] Registro automático de eventos de auditoría.
- [ ] Control criptográfico.
- [ ] Ciclos TDD.
- [ ] Verificación de la build desde un clon limpio.

## 11. Documentación

Dentro de la carpeta docs se encuentra la
documentación técnica del proyecto:

- modelo_datos_logs.md
- contrato_api.md
- LicitaSec_DFD.drawio
- decisions.md
- uso_ia.md
- evidencias/

## 12. Seguridad

El proyecto todavía se encuentra en desarrollo.

Las credenciales que tenemos actualmente son
para el entorno local de pruebas.

Para las siguientes entregas nos queda mejorar
la gestión de estas credenciales, implementar
los controles de acceso y completar las pruebas
de seguridad.
s