# Simulacro de examen PSP: API REST de restaurantes

**Duración orientativa:** 3 horas · **Puntuación:** 10 puntos

Una cadena de restaurantes quiere una API REST para gestionar sus restaurantes,
los menús de cada restaurante y los platos de cada menú. Solo los usuarios
registrados, con la cuenta activada por correo y con la sesión iniciada pueden
modificar datos. Cualquiera puede consultarlos.

```
Restaurante (1) ──< Menu (N) ──< Plato (N)
```

---

## 1. Lo que se te da hecho (no hace falta tocarlo)

Todo lo que está marcado con `[DADO]` en el código:

| Archivo | Qué es |
|---|---|
| `data/modelo/RestauranteEntity`, `MenuEntity`, `PlatoEntity` | Entidades JPA con sus relaciones, cascada y métodos `addMenu()` / `addPlato()` |
| `data/modelo/UserEntity` | Entidad de usuario (username, password, email, nombre, codigoActivacion, activado) |
| `data/RestauranteRepository` | CRUD + `findByCiudadIgnoreCase(ciudad)` + `existsByNombreIgnoreCase(nombre)` |
| `data/UserRepository` | CRUD + `findByUsername`, `findByCodigoActivacion`, `existsByUsername`, `existsByEmail` |
| `data/mappers/RestauranteMapper` | MapStruct: Entity → modelo y DTO → Entity |
| `domain/modelo/Restaurante`, `Menu`, `Plato` | Records que se devuelven en las respuestas |
| `ui/dto/RestauranteDTO`, `MenuDTO`, `PlatoDTO` | Records que llegan en el body de POST/PUT |
| `ui/config/PasswordConfig` | Bean `PasswordEncoder` (Argon2) |
| `ui/service/EmailService` | `enviarCorreoActivacion(email, codigo)`: manda el correo a MailHog |
| `resources/data.sql` | 3 restaurantes, 4 menús y 11 platos. **No hay usuarios.** |
| `resources/application.properties` | H2 en memoria, consola H2 y SMTP de MailHog |

**Ojo con el mapper:** `toEntity(dto)` crea todo el árbol de entidades (restaurante, menús y platos), pero
deja **a `null` la referencia al padre** (`menu.restaurante` y `plato.menu`).
Si `menus` o `platos` vienen `null` en el JSON, también quedan a `null`.

Todo lo demás lo creas tú: servicios, controladores, DTOs de usuario,
el modelo `Usuario`, la anotación, el interceptor y su configuración.
Puedes organizarlo en los paquetes que quieras, siempre que respetes las capas.

### Antes de empezar
- **MailHog:** `docker start mailhog`. Si es la primera vez:
  `docker run -d --name mailhog -p 1025:1025 -p 8025:8025 mailhog/mailhog`.
  Los correos se ven en http://localhost:8025.
- **JDK:** el proyecto usa Java 25.
- **Consola H2:** http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:simulacro`, usuario `asa`).

---

## 2. Parte 1: Usuarios y correo (3,5 puntos)

Todas las rutas de esta parte son **públicas**.

### 2.1 Registro: `POST /api/auth/register` (1,25 p)

Body:
```json
{ "username": "ana", "password": "1234", "email": "ana@test.com", "nombre": "Ana" }
```

| Caso | Respuesta |
|---|---|
| Correcto | **201** `{"mensaje": "..."}` |
| Falta `username`, `password` o `email`, o vienen vacíos | **400** |
| El username ya existe | **409** |
| El email ya existe | **409** |

Al registrar:
- La contraseña se guarda **cifrada**, nunca en texto plano.
- Se genera un **código de activación aleatorio** (por ejemplo, un UUID).
- El usuario se guarda con `activado = false`.
- Se envía el correo con `EmailService.enviarCorreoActivacion(email, codigo)`.

### 2.2 Activación: `GET /api/auth/activar?codigo=XXXX` (0,75 p)

| Caso | Respuesta |
|---|---|
| Código válido | **200** `{"mensaje": "..."}`. El usuario pasa a `activado = true` |
| Código que no existe | **404** |
| Código ya usado | **404**. Un código solo sirve **una vez** |

El enlace del correo apunta a esta ruta, así que pulsarlo desde MailHog tiene que funcionar.

### 2.3 Login: `POST /api/auth/login` (1 p)

Body: `{ "username": "ana", "password": "1234" }`

| Caso | Respuesta |
|---|---|
| Correcto | **200** con el usuario: `id`, `username`, `email`, `nombre`. **Sin la contraseña** |
| El usuario no existe, o la contraseña es incorrecta | **401**. Mismo mensaje en los dos casos, para no revelar qué usuarios existen |
| Contraseña correcta, pero la cuenta no está activada | **403** |

Si el login es correcto, el usuario se guarda en la **`HttpSession`**.

### 2.4 Sesión: `GET /api/auth/me` y `POST /api/auth/logout` (0,5 p)

- `GET /api/auth/me`: **200** con el usuario de la sesión, o **401** si no hay nadie.
- `POST /api/auth/logout`: invalida la sesión y responde **200** `{"mensaje": "..."}`.

---

## 3. Parte 2: Proteger rutas (1,5 puntos)

- Crea una anotación **`@RequiresAuth`** que se pueda poner en métodos y en clases.
- Crea un **`HandlerInterceptor`** que, si el método o su clase llevan
  `@RequiresAuth` y no hay usuario en la sesión, corte la petición con **401** y este body:
  ```json
  { "mensaje": "Debes iniciar sesión" }
  ```
- Regístralo en un `WebMvcConfigurer` para las rutas `/rest/**`.
- En esta API, **todos los GET son públicos** y **todo lo que modifica datos** (POST, PUT, PATCH y DELETE) requiere login.

---

## 4. Parte 3: CRUD de restaurantes (3 puntos)

| Método y ruta | Login | Respuestas |
|---|---|---|
| `GET /rest/restaurantes` | No | **200** con la lista completa (con menús y platos anidados) |
| `GET /rest/restaurantes?ciudad=madrid` | No | **200**: solo los de esa ciudad, sin distinguir mayúsculas. Lista vacía si no hay ninguno |
| `GET /rest/restaurantes/{id}` | No | **200** / **404** |
| `POST /rest/restaurantes` | Sí | **201** con el restaurante creado (con ids) / **400** / **409** |
| `PUT /rest/restaurantes/{id}` | Sí | **200** / **400** / **404** / **409** |
| `DELETE /rest/restaurantes/{id}` | Sí | **204** / **404** |

Body de POST y PUT:
```json
{
  "nombre": "Pizzería Napoli",
  "ciudad": "Sevilla",
  "menus": [
    {
      "nombre": "Menú pizza",
      "disponible": true,
      "platos": [
        { "nombre": "Bruschetta", "categoria": "ENTRANTE", "precio": 5.5, "vegetariano": true },
        { "nombre": "Pizza diavola", "categoria": "PRINCIPAL", "precio": 11.0, "vegetariano": false }
      ]
    }
  ]
}
```

**Reglas de validación (400):**
- `nombre` y `ciudad` del restaurante, obligatorios y no vacíos.
- `nombre` de cada menú, obligatorio y no vacío.
- En cada plato:
  - `nombre` obligatorio;
  - `precio` obligatorio y **mayor que 0**;
  - `categoria` tiene que ser `ENTRANTE`, `PRINCIPAL` o `POSTRE`.
- Si `menus` o `platos` no vienen, o vienen `null`, se tratan como listas vacías (**no es un error**).

**Reglas de conflicto (409):**
- POST: ya existe un restaurante con ese nombre (sin distinguir mayúsculas).
- PUT: el nuevo nombre lo usa **otro** restaurante. Mantener el mismo nombre sí está permitido.

**PUT:** sustituye el nombre, la ciudad y **todos** los menús. Los antiguos
se borran y sus platos también.

**DELETE:** borra el restaurante con todos sus menús y platos.

---

## 5. Parte 4: Lógica extra (2 puntos)

### 5.1 Platos vegetarianos: `GET /rest/restaurantes/{id}/platos/vegetarianos` (1 p)

Público. Devuelve **200** con una lista de `Plato` que reúne los platos de
**todos los menús disponibles** (`disponible = true`) del restaurante que sean
**vegetarianos**, **ordenados por precio de menor a mayor**.
Si el restaurante no existe: **404**.

Con los datos iniciales:
- Restaurante 1: `Flan casero (3.5)` y `Gazpacho (4.5)`.
- Restaurante 2: `Edamame (5.0)` y `Mochi de té verde (6.0)`.
- Restaurante 3: `Paella de verduras (14.0)`.

### 5.2 Activar o desactivar un menú: `PATCH /rest/restaurantes/{id}/menus/{menuId}/disponibilidad` (1 p)

Requiere login. **Invierte** el valor de `disponible` del menú y devuelve
**200** con el `Menu` actualizado.

Devuelve **404** si:
- el restaurante no existe;
- el menú no existe;
- el menú existe, pero **pertenece a otro restaurante**.

Ejemplo: con los datos iniciales, `PATCH /rest/restaurantes/1/menus/2/disponibilidad`
pone el menú 2 a `true`. Después, el restaurante 1 tiene un vegetariano más... ¿o no?
Compruébalo con 5.1.

---

## 6. Criterios de corrección

- **Códigos de estado:** cada respuesta devuelve exactamente el código que se pide.
- **Capas:** los controladores solo reciben y responden; la lógica va en los servicios.
- **Seguridad:**
  - la contraseña nunca se guarda en claro ni se devuelve;
  - el código de activación solo sirve una vez;
  - las rutas protegidas no se pueden usar sin sesión.
- **Relaciones JPA:**
  - al guardar, cada menú y cada plato está enlazado con su padre;
  - el PUT no deja menús ni platos huérfanos en la base de datos.
- **Errores:** puedes usar `ResponseStatusException` (con el cuerpo de error de
  Spring) o devolver `{"mensaje": "..."}`. Lo que se corrige es el **código de estado**.

Para comprobar tu solución tienes `http/correccion.http`. Ejecútalo entero, en
orden, con la app recién arrancada. Cada petición indica el código que debe devolver.

---

## 7. Pistas (solo si te atascas)

<details>
<summary>Me da error de <code>NOT NULL</code> en <code>restaurante_id</code> o en <code>menu_id</code> al guardar</summary>

El mapper no enlaza los hijos con su padre. Recorre los menús y sus platos
y llama a `setRestaurante(...)` / `setMenu(...)`, o usa `addMenu()` / `addPlato()`.
</details>

<details>
<summary>En el PUT no se borran los menús viejos, o salta una excepción de Hibernate</summary>

No reemplaces la lista con `setMenus(nuevaLista)`. Usa `getMenus().clear()` sobre
la lista existente y después añade los nuevos con `addMenu()`. Así `orphanRemoval`
borra los antiguos.
</details>

<details>
<summary>NullPointerException al recorrer menus o platos</summary>

Si el JSON no trae `menus`, el mapper deja la lista a `null`. Compruébalo antes de
recorrerla, o sustitúyela por una lista vacía.
</details>

<details>
<summary>¿Cómo recojo el parámetro opcional <code>?ciudad=</code>?</summary>

`@RequestParam(required = false) String ciudad`. Si es `null`, devuelve todos.
</details>

<details>
<summary>¿Cómo sé si un método lleva la anotación, en el interceptor?</summary>

Haz un cast del `handler` a `HandlerMethod` y usa `getMethodAnnotation(...)`.
Para la clase, usa `getBeanType().getAnnotation(...)`.
</details>
