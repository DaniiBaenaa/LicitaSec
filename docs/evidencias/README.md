
# Evidencias de funcionamiento - LicitaSec

Grupo 14 - AA1.2
11/12/2026

## Introducción

En este apartado hemos recogido las capturas de las
pruebas que hemos realizado para comprobar que nuestra
aplicación funciona correctamente.

## 1. Conexión a las bases de datos

Hemos comprobado que podemos acceder a las dos bases
de datos de PostgreSQL utilizando el usuario que
corresponde a cada una.

![Conexión a las bases de datos](01_bases_datos.png)

## 2. Aislamiento de las bases de datos

Para comprobar los permisos, hemos intentado acceder
a la base de datos de auditoría con el usuario de
aplicación y al revés.

PostgreSQL debe denegar estas conexiones, ya que cada
usuario tiene permisos sobre su propia base de datos.

![Aislamiento de las bases de datos](02_aislamiento_sql.png)

## 3. Consulta de las convocatorias

Hemos realizado una consulta SQL para comprobar que
las dos convocatorias de prueba están guardadas
correctamente en la base de datos de aplicación.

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

Por último, hemos ejecutado npm run lint y
npm run build para comprobar que no tenemos
errores de análisis estático ni de compilación.

Los dos comandos se han ejecutado correctamente.

![Compilación del frontend](08_compilacion.png)


## 9. Permisos del usuario de auditoría

Hemos comprobado los permisos que tiene el usuario
audit_user sobre la tabla logs_auditoria utilizando
la función has_table_privilege de PostgreSQL.

El resultado ha sido el esperado. El usuario tiene
permisos para consultar e insertar registros, pero
no para modificarlos ni eliminarlos.

De esta manera limitamos las operaciones que se
pueden realizar sobre los registros de auditoría.

![Permisos de auditoría](09_permisos_auditoria.png)


## Conclusión

Con estas pruebas hemos comprobado que el
frontend, el backend y PostgreSQL se comunican
correctamente entre ellos.

Hemos conseguido mostrar datos de la base de
datos en nuestra aplicación y gestionar los
errores de conexión con el backend.

Con esto tenemos una primera versión funcional
de LicitaSec sobre la que seguiremos trabajando
en las siguientes entregas.
