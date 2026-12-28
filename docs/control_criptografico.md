# Control criptográfico — LicitaSec (AA1.2)

## 1. Dato y propiedad protegida
- **Dato protegido:** Contenido binario de los documentos PDF adjuntos a los expedientes almacenados en el servidor.
- **Propiedades garantizadas:**
  - **Confidencialidad en reposo:** Los archivos guardados en disco no contienen el PDF en claro.
  - **Autenticidad e integridad:** Cualquier alteración en el archivo cifrado o en el *tag* de autenticación provoca un fallo controlado al descifrar y bloquea la descarga.

## 2. Algoritmo y formato de almacenamiento
- **Biblioteca:** Java Cryptography Architecture (JCA) estándar (`javax.crypto.Cipher`).
- **Algoritmo y modo:** `AES/GCM/NoPadding` con clave de 256 bits (32 bytes) y *tag* de autenticación de 128 bits (16 bytes).
- **IV / Nonce:** Generado aleatoriamente con `SecureRandom` de 12 bytes (96 bits) para cada documento subido. Nunca se reutiliza.
- **Formato interno en disco:** `[IV (12 bytes)] + [ciphertext + tag GCM (16 bytes)]`.

## 3. Gestión de la clave
- La clave se lee exclusivamente desde la variable de entorno **`DOCUMENT_ENCRYPTION_KEY`** (codificada en Base64, 32 bytes).
- Referencia en `backend/src/main/resources/application.properties`:
  `app.documentos.encryption-key=${DOCUMENT_ENCRYPTION_KEY:}`
- **No se almacena ninguna clave real** en Git, `application.properties`, Docker Compose, base de datos ni logs.
- Si la variable falta, no es Base64 válido o no tiene 32 bytes, el backend falla de forma segura al arrancar (`IllegalStateException`).

## 4. Integración y pruebas (TDD)
- `CryptoService` encapsula el cifrado y descifrado.
- `DocumentoService` cifra los bytes al ejecutar `guardar()` y los descifra al ejecutar `cargar()`, manteniendo intacto el contrato HTTP de `DocumentoController`.
- **Tests automatizados:**
  - `CryptoServiceTest`: *round-trip* de cifrado/descifrado, IV distinto en cifrados independientes, rechazo ante manipulación del ciphertext/tag, y fallo claro ante clave ausente o inválida.
  - `DocumentoServiceTest`: PDF guardado cifrado en disco, recuperación exacta al cargar, rechazo de manipulación, validación de formato/nombre y borrado de archivo huérfano (`eliminar()`).
- **Comando de ejecución:**
  - Windows: `cd backend && $env:DOCUMENT_ENCRYPTION_KEY="<CLAVE_BASE64_32B>" && .\mvnw.cmd clean test -Dtest=CryptoServiceTest,DocumentoServiceTest,SecurityPermissionsTest`
  - Linux: `cd backend && DOCUMENT_ENCRYPTION_KEY="<CLAVE_BASE64_32B>" ./mvnw clean test`

## 5. Limitaciones y mejoras futuras
- No incluye rotación automática de claves ni re-cifrado en lote de documentos antiguos.
- Si se pierde la clave `DOCUMENT_ENCRYPTION_KEY`, los archivos cifrados previamente no son recuperables.
- Para un entorno de producción se recomienda un gestor de secretos (Vault / KMS) en lugar de variables de entorno locales.