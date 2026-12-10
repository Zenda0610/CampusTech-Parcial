# Guía de estudio de CampusTechHub

## 1. Qué hace el módulo

El taller de repaso amplía CampusTechHub para guardar enlaces a materiales de apoyo asociados a un taller. El recurso tiene un título, una URL y una referencia al taller. Por ejemplo, el administrador puede guardar un enlace a una guía PDF para el taller 7. La API guarda la dirección del enlace como texto. El ejercicio se prueba desde Swagger.

| Operación | Ruta | Quién puede usarla | Éxito |
|---|---|---|---|
| Agregar material | `POST /api/workshops/{workshopId}/resources` | `ADMIN` | `201 Created` y el recurso |
| Listar materiales | `GET /api/workshops/{workshopId}/resources` | `ADMIN` o `USER` autenticados | `200 OK` y la lista |

El enunciado menciona estudiantes inscritos en el contexto. La regla técnica del GET pide permitir el acceso a los roles ADMIN y USER autenticados. La solución sigue esa regla de roles.

## 2. Mapa exacto de los cambios

Todos los archivos Java de esta tabla están debajo de `src/main/java/com/campus/CampusTechHub/`. En el proyecto la clase del taller se llama `WorkShop`, con la S mayúscula.

| Archivo | Qué se hizo y dónde mirar |
|---|---|
| `entity/WorkshopResource.java` | Se reutilizó la entidad y el constructor que ya tenías. Se ajustó la longitud de `resourceUrl` de 250 a 255 para alinearla con el DTO. Revisa `@GeneratedValue(strategy = GenerationType.IDENTITY)`, la relación `@ManyToOne(fetch = FetchType.LAZY)` y `@JoinColumn(name = "workshop_id", nullable = false)`. |
| `dto/ResourceRequest.java` | Se conservaron las validaciones del `record`, se quitó el import de correo que no se usaba y se dejó un comentario sobre la entrada. `title` tiene `@NotBlank` y `@Size(max = 100)`. `resourceUrl` tiene `@NotBlank` y `@Size(max = 255)`. |
| `dto/ResourceResponse.java` | Se conservó el `record` de salida con `id`, `title`, `resourceUrl` y `workshopId`. Su comentario explica que es la representación que recibe el cliente. |
| `repository/WorkshopResourceRepository.java` | Se conservó `JpaRepository<WorkshopResource, Long>` y se explicó la consulta derivada `findByWorkshopId(Long workshopId)`. El nombre sigue la propiedad `workshop.id`. |
| `service/WorkshopResourceService.java` | Se completaron `addResource`, `getResourcesByWorkshop` y el mapeo privado `toResponse`. Se corrigieron los paréntesis y llaves del borrador, los nombres de los repositorios y el tipo del parámetro del mapeo. El servicio recibe ambos repositorios por constructor. |
| `controller/WorkshopResourceController.java` | Se agregó el controlador con el prefijo común de los dos endpoints. El POST usa `@Valid @RequestBody`, ambos métodos leen `workshopId` con `@PathVariable` y cada operación tiene un resumen para Swagger. |
| `exception/ResourceNotFoundException.java` | El constructor recibe el `Long` del taller que se buscó. El mensaje menciona el taller y su ID. |
| `exception/BusinessRuleException.java` | Se corrigió el texto del mensaje. El servicio le entrega el estado del taller cuando bloquea la publicación. |
| `exception/GlobalExceptionHandler.java` | Se agregaron dos manejadores que reutilizan `error(...)` y el formato `ApiError`. `ResourceNotFoundException` produce `404` y `BusinessRuleException` produce `409`. La validación de entrada ya pasa por `handleExceptionInternal` y devuelve `400`. |
| `config/SecurityConfig.java` | Se agregaron reglas específicas por método y ruta antes de `anyRequest().denyAll()`. POST exige ADMIN y GET acepta ADMIN o USER. |

Para conectar lo nuevo con lo existente, también conviene leer `repository/WorkShopRepository.java`, `service/WorkShopService.java` y `config/OpenApiConfig.java`. Allí están el método de bloqueo del taller, el cambio de estado y el esquema JWT llamado `bearerAuth`.

## 3. Cómo explicar el POST de principio a fin

1. El cliente envía una petición a `/api/workshops/7/resources` con el JWT de administrador. Spring Security verifica la identidad y el rol antes de que el controlador ejecute el método.
2. `@PathVariable("workshopId")` extrae el `7` de la ruta. `@RequestBody` convierte el JSON a `ResourceRequest` y `@Valid` comprueba si los campos cumplen las reglas. Si el título está vacío, Spring responde `400` en esta etapa.
3. El controlador llama a `resourceService.addResource(workshopId, request)`. El servicio usa el ID que recibió para buscar el taller con `findByIdForUpdate(workshopId)`. Si la consulta queda vacía, lanza `ResourceNotFoundException`. El manejador la transforma en `404`.
4. Si el taller está en `CANCELADO`, el servicio lanza `BusinessRuleException` antes de guardar. El manejador devuelve `409` porque el estado actual del taller impide la operación.
5. El servicio crea un `WorkshopResource` con título, URL y taller. `save` persiste el registro y la base asigna el ID del recurso. `toResponse` transforma la entidad en un DTO. Así la respuesta lleva el identificador del taller y la información del enlace.
6. El controlador devuelve `201 Created` con ese DTO.

Ejemplo de cuerpo de entrada

```json
{
  "title": "Guía del taller",
  "resourceUrl": "https://example.com/guia.pdf"
}
```

Ejemplo de respuesta para el taller 7

```json
{
  "id": 12,
  "title": "Guía del taller",
  "resourceUrl": "https://example.com/guia.pdf",
  "workshopId": 7
}
```

En el ejemplo, `12` es el identificador del material y `7` es el del taller. Ambos valores pueden variar al ejecutar la prueba. El ejemplo de URL representa un enlace que se guarda como texto.

### Qué significa el bloqueo en este caso

`addResource` declara `@Transactional` para ejecutar el trabajo dentro de una transacción de escritura. Esa anotación reemplaza la configuración de solo lectura que el servicio tiene a nivel de clase. El método `findByIdForUpdate` obtiene un bloqueo de escritura sobre el taller, igual que la operación que cambia el estado. Si el cambio a `CANCELADO` adquiere primero el bloqueo y confirma su transacción, la publicación espera y después lee `CANCELADO`, por lo que devuelve `409`. Si la publicación adquiere el bloqueo primero y el estado permite publicar, la guarda antes de que se aplique la cancelación.

## 4. Cómo explicar el GET

1. Spring Security comprueba el JWT y acepta `ADMIN` o `USER`.
2. El servicio consulta `existsById(workshopId)`. Si el taller falta, lanza `ResourceNotFoundException` y devuelve `404`.
3. Si existe, `findByWorkshopId(workshopId)` busca los recursos de ese taller. El `stream()` transforma cada entidad en un `ResourceResponse` con `map(this::toResponse)`. `toList()` devuelve la lista.
4. El controlador responde `200 OK`. Un taller existente con cero recursos devuelve `[]`. Un taller cancelado también se puede consultar. La restricción de estado se aplica al POST.

## 5. Arrancar el proyecto extraído

1. Extrae el ZIP y abre en IntelliJ la carpeta `CampusTechHub-Repaso`. En esa raíz encontrarás `build.gradle`, `README.md` y esta guía. Usa Java 21.
2. Sigue el README para iniciar PostgreSQL. Para practicar, puedes crear una base vacía llamada `campustech_repaso` en PostgreSQL y usar `jdbc:postgresql://localhost:5432/campustech_repaso` en `DB_URL`. En el arranque Hibernate prepara las tablas usando la configuración del proyecto.
3. Copia `.env.example` a `.env` en la raíz si todavía no existe. Completa `DB_URL`, `DB_USER` y `DB_PASSWORD`. Configura los valores locales de `ADMIN_NAME`, `ADMIN_EMAIL` y `ADMIN_PASSWORD` y genera `JWT_SECRET_BASE64` con el comando del README. El valor de demostración del README sirve para una base local nueva.
4. Ejecuta este comando en PowerShell desde la raíz y espera el mensaje `Started CampusTechHubApplication`.

   ```powershell
   .\gradlew.bat bootRun
   ```

5. Abre [Swagger UI](http://localhost:8080/swagger-ui.html). Busca `POST /api/auth/login`, pulsa **Try it out**, envía `email` y `password` y copia el valor de `token`. En el botón **Authorize** pega el token directamente. Swagger agrega el prefijo `Bearer` al enviar las peticiones.
6. Para ubicar el módulo, busca **Agregar material de apoyo a un taller** o **Listar materiales de un taller**. El cliente web del proyecto sirve para practicar el flujo general. Este ejercicio expone el material de apoyo mediante la API.

## 6. Simulacro en Swagger

Prepara un administrador, una cuenta con rol `USER` y un taller programado. El administrador puede crear al participante con `POST /api/users` usando `name`, `email`, `password` y `role: "USER"`. Para preparar un taller, usa `POST /api/workshops`. Ejemplo de cuerpo. Usa una fecha y hora futuras cuando hagas el simulacro.

```json
{
  "title": "Taller de práctica",
  "description": "Actividad para probar los recursos de apoyo",
  "mentorName": "Ana",
  "category": "Backend",
  "scheduledAt": "2030-01-15T15:00:00Z",
  "maxCapacity": 1
}
```

Copia el ID que te devuelva la API para rellenar `workshopId`. Ejecuta los casos en este orden para que los resultados sean fáciles de seguir.

| Orden | Operación | Resultado esperado y motivo |
|---|---|---|
| 1 | GET de un taller nuevo con ADMIN | `200` y `[]`. El taller existe y la lista está vacía. |
| 2 | POST con ADMIN y `title: ""` | `400`. Spring valida el cuerpo. |
| 3 | POST válido con ADMIN y un ID que no exista | `404`. El servicio busca el taller antes de crear el material. |
| 4 | POST válido con ADMIN en el taller programado | `201`. La respuesta incluye el ID asignado y el ID del taller. |
| 5 | GET del mismo taller con USER | `200`. Debe aparecer el recurso del paso anterior. |
| 6 | POST válido del mismo taller con USER | `403`. El usuario está autenticado y su rol carece del permiso de escritura. |
| 7 | Cambia a ADMIN. Ejecuta `PATCH /api/workshops/{id}/status` con `{"status":"CANCELADO"}`. Intenta otro POST de material. | `409`. El estado del taller impide agregar otro recurso. |
| 8 | En Swagger quita la autorización y repite el GET. | `401`. La ruta requiere autenticación. |

Cambia el token en **Authorize** cada vez que cambies de usuario. El caso `403` debe hacerse con un token válido de USER y el caso `409` con uno válido de ADMIN. El caso `400` también debe hacerse como ADMIN para que la solicitud llegue a la validación del controlador.

## 7. Qué se verificó automáticamente

En una copia temporal ejecuté Gradle con H2 en memoria. **Pasaron 10 pruebas**, incluida una prueba temporal que verificó el módulo de recursos con MockMvc. Esa prueba cubrió `201`, `200`, `400`, `401`, `403`, `404`, `409`, la lista vacía, la persistencia del material y la publicación de ambas operaciones en OpenAPI. El código del proyecto en `src/` es el de tu copia local. En `repaso/PruebaRecursos.java.txt` dejé el método de prueba temporal para que puedas leerlo y reproducirlo si lo deseas.

Para ejecutar la suite que viene en el proyecto:

```powershell
.\gradlew.bat test
```

Para reproducir la prueba del módulo, copia el método de `repaso/PruebaRecursos.java.txt` dentro de la clase `CampusTechHubApplicationTests`, antes de su última llave. El método reutiliza los ayudantes de esa clase para iniciar sesión, crear un participante y crear un taller. Ejecuta desde la raíz:

```powershell
.\gradlew.bat test --tests "*compruebaAccesoValidacionYPersistenciaDeMateriales"
```

Si falla un caso, busca el resultado esperado y el real en `build/reports/tests/test/index.html`. Por ejemplo, recibir `401` cuando esperabas `409` indica que debes revisar la autenticación antes de buscar un fallo en el estado del taller.

## 8. Preguntas de repaso para el examen

**¿Por qué la relación va en WorkshopResource?** Porque cada material pertenece a un taller. La tabla de materiales guarda `workshop_id` como clave foránea y varios materiales pueden compartir ese ID.

**¿Por qué el JSON de entrada no contiene workshopId?** La ruta ya identifica el taller. Con `@PathVariable` hay una única fuente para ese dato y el DTO solo contiene los campos que el cliente puede editar al crear el material.

**¿Qué diferencia hay entre validar con @Valid y aplicar la regla de CANCELADO?** Con `@Valid` Spring puede comprobar el JSON antes de llamar al servicio. Para saber si el taller está cancelado hay que consultar el estado que está guardado. Esa comprobación pertenece al servicio.

**¿Quién decide que el error debe ser 404 o 409?** El servicio lanza una excepción específica y `GlobalExceptionHandler` decide qué estado HTTP y qué cuerpo JSON corresponden.

**¿Por qué el DTO permite como máximo 255 caracteres?** Porque coincide con el límite de la columna. Un dato con 251 a 255 caracteres pasa la restricción de longitud del DTO y necesita caber también en la base de datos.

**¿Por qué usar una lista vacía para el GET?** El taller existe aunque todavía no tenga materiales. `[]` representa exactamente esa colección. `404` se reserva para el taller que falta.

**¿Qué diferencia hay entre Swagger y Spring Security?** Swagger documenta y permite probar la operación. Spring Security verifica el JWT y aplica los permisos en cada petición, venga del navegador, de Swagger u otro cliente.

**¿Cómo repetir este patrón con otro módulo?** Define primero la entidad y la relación. Después escribe el repositorio y los DTOs. Implementa en el servicio las operaciones y las reglas con sus excepciones. Al final, conecta el controlador, los permisos y el manejo de errores, y prueba tanto los éxitos como los casos inválidos.

