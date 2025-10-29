# Validaciones Custom - Sistema Chicla Yapa

## 📋 Validaciones Implementadas

### 1. @UniqueEmail ✅
**Propósito:** Validar que el email no esté registrado en la base de datos.

**Uso:**
```java
@NotBlank
@Email
@UniqueEmail
@Size(max = 150)
private String email;
```

**Implementación:**
- `UniqueEmail.java` - Anotación
- `UniqueEmailValidator.java` - Lógica de validación (consulta a UserRepository)

---

### 2. @MinAge ✅
**Propósito:** Validar que el usuario tenga una edad mínima (por defecto 18 años).

**Uso básico:**
```java
@MinAge // Por defecto requiere 18 años
private LocalDate birthdate;
```

**Uso personalizado:**
```java
@MinAge(value = 21, message = "Debes tener al menos 21 años para este servicio")
private LocalDate birthdate;
```

**Implementación:**
- `MinAge.java` - Anotación con parámetro `value` configurable
- `MinAgeValidator.java` - Calcula edad usando `Period.between()` y valida contra edad mínima

---

### 3. @StrongPassword ✅
**Propósito:** Validar que la contraseña sea segura.

**Criterios:**
- ✅ Mínimo 8 caracteres
- ✅ Al menos una letra mayúscula (A-Z)
- ✅ Al menos una letra minúscula (a-z)
- ✅ Al menos un número (0-9)
- ✅ Al menos un carácter especial (@$!%*?&#)

**Uso:**
```java
@NotBlank
@Size(min = 8)
@StrongPassword
private String password;
```

**Ejemplos:**
- ❌ `12345678` - Solo números
- ❌ `password` - Sin mayúsculas ni números
- ❌ `Pass123` - Falta carácter especial
- ✅ `Pass123!` - Cumple todos los requisitos
- ✅ `MySecure@2025` - Cumple todos los requisitos

**Implementación:**
- `StrongPassword.java` - Anotación
- `StrongPasswordValidator.java` - Valida con expresiones regulares (regex)

---

### 4. @ValidPhone ✅
**Propósito:** Validar formato de teléfono peruano.

**Formatos aceptados:**
- ✅ `999999999` - Celular (9 dígitos)
- ✅ `+51999999999` - Celular con código de país
- ✅ `011234567` - Teléfono fijo con código de área

**Uso:**
```java
@ValidPhone
private String phone;
```

**Ejemplos:**
- ✅ `987654321` - Válido
- ✅ `+51987654321` - Válido
- ❌ `12345` - Muy corto
- ❌ `abcd1234` - Contiene letras

**Implementación:**
- `ValidPhone.java` - Anotación
- `ValidPhoneValidator.java` - Valida con regex para formato peruano

---

## 🎯 Dónde se Aplican

### Modelo User.java
```java
@NotBlank
@Email
@UniqueEmail  // ✅ Email único
@Size(max = 150)
private String email;

@NotBlank
@Size(min = 8)
@StrongPassword  // ✅ Contraseña segura
private String password;

@ValidPhone  // ✅ Formato de teléfono válido
private String phone;

@MinAge(value = 18, message = "Debes tener al menos 18 años para registrarte")  // ✅ Edad mínima
private LocalDate birthdate;
```

---

## ✅ Ventajas de Validators Custom

1. **Reutilizables:** Se pueden usar en cualquier modelo
2. **Declarativos:** Solo necesitas agregar la anotación
3. **Integrados con Spring:** Funcionan automáticamente con `@Valid`
4. **Mensajes personalizables:** Puedes cambiar el mensaje de error
5. **Testables:** Fácil de hacer unit tests
6. **Mantenibles:** Lógica centralizada en un solo lugar

---

## 🧪 Ejemplo de Uso en Controller

```java
@PostMapping("/register")
public ResponseEntity<User> register(@Valid @RequestBody User user) {
    // Si @Valid falla, Spring automáticamente devuelve 400 Bad Request
    // con detalles de qué validaciones fallaron
    User created = userService.register(user);
    return ResponseEntity.ok(created);
}
```

---

## 📝 Otras Validaciones Útiles (No implementadas aún)

Si necesitas más validaciones custom, puedes crear:

- `@ValidRUC` - Validar formato RUC para restaurantes (11 dígitos)
- `@ValidDNI` - Validar formato DNI para deliveries (8 dígitos)
- `@FutureDate` - Validar que una fecha sea futura (para delivery date)
- `@ValidURL` - Validar URLs para imágenes
- `@NotWeekend` - Validar que una fecha no sea fin de semana

---

## 🔍 Testing de Validaciones

### 1. Email duplicado:
```java
// Registrar user1@test.com → ✅ OK
// Registrar nuevamente user1@test.com → ❌ Error: "Email ya registrado"
```

### 2. Edad menor a 18:
```java
// birthdate = 2010-01-01 (15 años) → ❌ Error: "Debes tener al menos 18 años"
// birthdate = 2000-01-01 (25 años) → ✅ OK
```

### 3. Contraseña débil:
```java
// password = "12345678" → ❌ Error: "La contraseña debe incluir mayúsculas..."
// password = "Password123!" → ✅ OK
```

### 4. Teléfono inválido:
```java
// phone = "12345" → ❌ Error: "Formato de teléfono inválido"
// phone = "987654321" → ✅ OK
```

---

## 📚 Referencias

- Jakarta Bean Validation: https://jakarta.ee/specifications/bean-validation/
- Spring Validation: https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html
- Regex Pattern: https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html

