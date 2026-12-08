# Librería Siames - Backend

Backend de la tienda Librería Siames (Spring Boot + Oracle). API REST con autenticación JWT y control de acceso por rol, consumida por el frontend React.

## Requisitos
- JDK 21
- Base de datos Oracle Cloud con su wallet descargado
- Maven no es necesario: el proyecto incluye `mvnw`

## Wallet de Oracle
La base de datos está en Oracle Cloud y se conecta con un **wallet**. Antes de levantar el backend:

1. Descarga el wallet (el archivo `.zip` entregado con el proyecto).
2. Descomprímelo de modo que la carpeta quede en `C:/wallet/galleta`.
3. Verifica que dentro de esa carpeta estén directamente los archivos del wallet (`tnsnames.ora`, `cwallet.sso`, `sqlnet.ora`, etc.) y no otra carpeta intermedia.

Si la dejas en otra ruta, cambia el valor de `DB_WALLET_PATH` en el paso siguiente. Usa `/` en la ruta (`C:/wallet/galleta`).

## Cómo levantar el backend en tu máquina (Windows)
1. Instala el JDK 21 (verifica con `java -version`).
2. Abre **PowerShell** en la carpeta del backend.
3. Define las variables de entorno y ejecuta el servidor:

```powershell
$env:JWT_SECRET = 'siames-clave-secreta-de-prueba-minimo-32-caracteres'
$env:DB_USER = 'admin'
$env:DB_PASSWORD = 'Duoc.12345678910'
$env:DB_TNS_NAME = 'galletadb_low'
$env:DB_WALLET_PATH = 'C:/wallet/galleta'
./mvnw spring-boot:run
```

4. Espera el mensaje de que la aplicación inició (la primera vez descarga dependencias y puede demorar unos minutos).
5. Comprueba que funciona abriendo Swagger UI: http://localhost:8080/swagger-ui.html
6. Prueba el inicio de sesión con el administrador de prueba: `admin@duoc.cl` / `admin123` (endpoint `POST /api/v1/auth/login`). Copia el token, pulsa **Authorize** en Swagger y pégalo para probar los endpoints protegidos.

Las variables `$env:` solo valen para esa ventana de PowerShell: si la cierras, vuelve a definirlas. Al iniciar, Hibernate actualiza el esquema y se cargan los datos semilla si las tablas están vacías.

### Para probar con el frontend
Con el backend corriendo, en la carpeta del frontend: `npm install`  y `npm run dev` (http://localhost:5173). El backend ya acepta ese origen por defecto.

### Problemas frecuentes
| Problema | Causa probable | Solución |
|---|---|---|
| Error de conexión con la base de datos | Wallet mal ubicado o ruta incorrecta | Revisa que `C:/wallet/galleta` contenga `tnsnames.ora` y `cwallet.sso` directamente |
| Falla al iniciar por la clave JWT | `JWT_SECRET` ausente o demasiado corta | Usa un texto de al menos 32 caracteres |
| `Port 8080 was already in use` | Otro programa usa el puerto | Ciérralo o inicia con `./mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` |
| `./mvnw` no se reconoce | PowerShell abierto en otra carpeta | Entra a la carpeta del backend (donde está `mvnw`) |
| Sin conexión a la base | Sin acceso a Internet o red restringida | Prueba con otra red |

> Las credenciales de esta sección son de la base de pruebas del proyecto y solo sirven para evaluación.

## Scripts
- `./mvnw spring-boot:run`: servidor de desarrollo (http://localhost:8080)
- `./mvnw clean package -DskipTests`: genera el jar en `target/`
- `java -jar target/*.jar`: ejecuta el jar (por ejemplo, en la instancia EC2)
- `./mvnw test`: pruebas del backend

## URLs
- API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html` (botón **Authorize** para pegar el token)

## Endpoints
| Recurso | Endpoints | Acceso |
|---|---|---|
| Auth | `POST /auth/login`, `/auth/register`, `/auth/refresh` | Público (refresh pide token vigente) |
| Categorías | `GET /categorias`, `GET /categorias/{id}` | Público |
| | `POST`, `PUT /{id}`, `DELETE /{id}` | ADMIN |
| Productos | `GET /productos` (`?titulo=`, `?categoriaId=`), `GET /productos/{id}` | Público |
| | `POST`, `PUT /{id}`, `DELETE /{id}` | ADMIN |
| Usuarios | CRUD completo en `/usuarios` | ADMIN |
| Boletas | `GET /boletas`, `GET /boletas/{id}` | ADMIN, VENDEDOR |
| | `GET /boletas/mis-compras` | CLIENTE, ADMIN |
| | `POST /boletas` | CLIENTE, ADMIN |

Todo lo no listado queda reservado al ADMIN. El detalle de cada endpoint está en Swagger y en el documento *Documentación APIs e Integración*.

## Reglas de negocio
- La compra es transaccional: valida y descuenta stock, guarda el precio vigente y calcula el total (409 si no hay stock).
- Envío a domicilio: exige dirección y suma $2.000, gratis desde $30.000. El retiro en tienda no tiene costo.
- El registro público siempre crea usuarios con rol CLIENTE (RUN válido, correo @duoc.cl, @profesor.duoc.cl o @gmail.com, contraseña de 4 a 10 caracteres).
- No se puede eliminar una categoría con productos, un producto en boletas ni un usuario con boletas.

## Seguridad
- JWT (HMAC) con correo y rol, válido por 24 horas; sesión sin estado.
- Contraseñas con BCrypt, nunca se devuelven.
- CORS limitado a `CORS_ORIGINS`.

## Datos semilla
- Usuarios de prueba: `admin@duoc.cl` (ADMIN), `vendedor@duoc.cl` (VENDEDOR) y `cliente@duoc.cl` (CLIENTE).
- 11 categorías y 15 productos de ejemplo.
- Las contraseñas de prueba están en `DataInitializer`; cámbialas antes de usar datos reales.

## Estructura
```
src/main/java/com/eva3/backend/
  config/       seguridad, OpenAPI y datos semilla
  controller/   endpoints REST
  service/      reglas de negocio
  repository/   acceso a datos (Spring Data JPA)
  model/        entidades y enums
  dto/          solicitudes y respuestas
  security/     JWT y filtro de autenticación
  validation/   validador de RUN
  exception/    manejo de errores de validación
src/main/resources/application.properties
src/test/java/  pruebas
```
