# UC-04: Вход в систему и обновление сессии

**Актор:** Гость / Авторизованный пользователь  
**Эндпоинты:** `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`

## Основной сценарий

### 1. Вход в систему (`POST /api/v1/auth/login`)

1. От пользователя приходит запрос на вход с почтой (`email`) и паролем (`password`).
2. Система проверяет корректность и формат переданных данных.
3. Система ищет пользователя по `email` (без учёта регистра).
4. Система сверяет переданный пароль с сохранённым BCrypt-хэшем.
5. Система извлекает информацию о клиенте (`User-Agent` и IP-адрес).
6. Система генерирует короткоживущий **Access Token** (JWT на 15 минут с `userId`, `email`, `role`) и долгоживущий *
   *Refresh Token** (случайная строка на 7 дней).
7. Система открывает новую сессию устройства (`user_sessions`): сохраняет SHA-256 хэш Refresh-токена, `user_agent`,
   `ip_address` и время истечения.
8. Система возвращает статус `200 OK`: `accessToken` в теле ответа и `refreshToken` в `HttpOnly` Cookie.

### 2. Обновление сессии (`POST /api/v1/auth/refresh`)

1. От клиента приходит запрос без JSON-тела — `refreshToken` считывается из `HttpOnly` Cookie.
2. Система вычисляет SHA-256 хэш токена и находит активную сессию (`revoked_at IS NULL` и `expires_at > now()`).
3. Система выпускает новую пару токенов и выполняет ротацию внутри текущей сессии: обновляет `refresh_token_hash`,
   `expires_at` и `last_used_at` (старый токен сразу перестаёт действовать).
4. Система возвращает статус `200 OK`: новый `accessToken` в теле ответа и новый `refreshToken` в `HttpOnly` Cookie.

## Альтернативные сценарии

* **К шагу 2 входа (не прошли проверки валидации):**
    * система отклоняет запрос и возвращает `400 Bad Request` с описанием ошибок по полям.
* **К шагам 3 и 4 входа (пользователь не найден или пароль неверный):**
    * система возвращает единый статус `401 Unauthorized` (не раскрывая, что именно неверно — почта или пароль).
* **К шагам 1 и 2 обновления (cookie отсутствует, сессия не найдена, отозвана или протухла):**
    * система отклоняет запрос и возвращает `401 Unauthorized`.

---

## Контракты API

### 1. Вход (`POST /api/v1/auth/login`)

**Request:**

```jsonc
{
  // обязательно; валидный формат email
  "email": "amixady@example.com",

  // обязательно; не пустой пароль
  "password": "StrongPassword123"
}
```

**Response (`200 OK`):**

* **Header:** `Set-Cookie: refreshToken=<token>; HttpOnly; Secure; SameSite=Strict; Path=/api/v1/auth; Max-Age=604800`
* **Body:**

```jsonc
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

### 2. Обновление токена (`POST /api/v1/auth/refresh`)

**Request:**

* Тело запроса отсутствует (пустое).
* **Header:** `Cookie: refreshToken=<token>`

**Response (`200 OK`):**

* **Header:**
  `Set-Cookie: refreshToken=<new_token>; HttpOnly; Secure; SameSite=Strict; Path=/api/v1/auth; Max-Age=604800`
* **Body:**

```jsonc
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

