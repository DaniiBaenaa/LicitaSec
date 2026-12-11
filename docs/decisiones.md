
# Decisiones técnicas - LicitaSec

Grupo 14 - AA1.2
11/12/2026

## 1. Separación de las bases de datos

### Contexto

En la primera entrega habíamos planteado una base
de datos para la aplicación y un registro de auditoría.

Para esta segunda entrega necesitábamos separar
los datos de la aplicación de los registros internos,
tal y como se indica en el requisito R07.

### Alternativas

Las alternativas que hemos considerado son:

- Utilizar una única base de datos con tablas separadas.
- Utilizar dos bases de datos dentro del mismo
  servidor PostgreSQL.
- Utilizar dos servidores PostgreSQL independientes.

### Decisión

Hemos utilizado dos bases de datos independientes
dentro del mismo servidor PostgreSQL:

- licitasec_app
- licitasec_audit

Cada base de datos tiene su propio usuario SQL
y sus propios permisos.

### Motivo de la elección

Con esta configuración podemos separar los datos
de la aplicación de los registros de auditoría
sin tener que mantener dos servidores diferentes.

También podemos restringir los permisos de cada
usuario para evitar que el usuario de aplicación
pueda acceder a los registros internos.

### Verificación

Hemos comprobado que podemos conectarnos a cada
base de datos con su usuario correspondiente.

También hemos realizado pruebas de conexión
cruzada para comprobar que PostgreSQL restringe
el acceso entre ambas bases de datos.

Las capturas de estas pruebas se encuentran
en la carpeta evidencias.

### Limitaciones

Aunque las bases de datos están separadas,
las dos comparten el mismo servidor PostgreSQL.

Si alguien consiguiera acceso administrativo
al servidor, podría llegar a acceder a ambas.

Además, si el servidor deja de funcionar,
las dos bases de datos dejarían de estar disponibles.

## 2. Restricción de los permisos SQL

### Contexto

No necesitamos que todos los usuarios SQL
tengan permisos para realizar cualquier operación.

Especialmente en la base de datos de auditoría,
nos interesa evitar que los registros puedan
modificarse o eliminarse desde la aplicación.

### Alternativas

- Utilizar un único usuario SQL con todos los permisos.
- Utilizar usuarios independientes con permisos limitados.

### Decisión

Hemos creado dos usuarios SQL:

- app_user para la base de datos de aplicación.
- audit_user para la base de datos de auditoría.

El usuario de aplicación tiene permisos de lectura,
inserción, modificación y borrado sobre sus tablas.

El usuario de auditoría únicamente tiene permisos
de lectura e inserción sobre sus tablas.

### Motivo de la elección

Hemos separado los permisos para reducir el impacto
que podría tener un acceso no autorizado a una
de las bases de datos.

De esta manera, cada usuario dispone únicamente
de los permisos que hemos considerado necesarios
para su función.

### Verificación

Hemos comprobado las conexiones permitidas
y las conexiones cruzadas entre las dos bases.

Nos queda comprobar mediante operaciones reales
que audit_user no puede modificar ni eliminar
registros de auditoría.

### Limitaciones

Esta configuración no garantiza que los registros
sean completamente inmutables, ya que un usuario
administrador podría modificarlos.

También tenemos pendiente mejorar la gestión
de las credenciales SQL del entorno local.
