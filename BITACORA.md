# Bitácora del taller: refactorización SOLID del parqueadero

Documento de estudio para la sustentación. Cada fase dice: **qué se cambió, por qué
(olor → principio), cómo quedó, cómo se verificó y qué preguntar/responder**.

Regla de oro del taller (guía 10): refactorizar = cambiar la estructura **sin** cambiar el
comportamiento. Por eso, después de cada paso se ejecuta `./verificar.sh` y la salida debe
ser idéntica a `salida-esperada.txt`.

## Fase 0. Punto de partida y red de seguridad

- **Commit 1 (`chore`)**: el código base tal cual se entregó (lo exige el enunciado).
- **`verificar.sh`**: compila, ejecuta `Main` y compara con `salida-esperada.txt`.
  Es la "red de seguridad" (guía 10, paso 1): sin una forma de comparar no se sabe si el
  comportamiento cambió.
- Verificado: el código base compila y su salida ya es idéntica a la esperada.

**Para sustentar:** ¿por qué se guarda la salida antes de tocar nada? Porque refactorizar
es no cambiar el comportamiento, y solo se puede demostrar comparando contra algo fijo.

## Fase 1. SRP: responsabilidad única

**Diagnóstico (guía 3 → guía 5).** `ParqueaderoService` era una *clase dios*: en un solo
archivo calculaba cupos, tarifas y descuentos, cobraba, acumulaba los totales de caja,
imprimía tiquetes, armaba reportes y mandaba correos. Es el olor de baja cohesión: si el
parqueadero cambia el formato del tiquete, hay que abrir la misma clase que calcula el dinero.

**Pregunta guía del SRP:** *¿quién pide los cambios?* Cada "quién" es una razón de cambio:

| Responsabilidad | Quién pediría el cambio | Clase nueva |
|---|---|---|
| Reglas de tarifa por tiempo y tipo | Administración (precios) | `Tarifario` |
| Cupos por tipo de vehículo | Administración (capacidad) | `ControlCupos` |
| Recargo, referencia y totales del día | Contabilidad / tesorería | `Caja` (+ `ResultadoCobro`) |
| Formato del tiquete | Quien diseña el tiquete | `ImpresoraTiquetes` |
| Formato de cierre y reporte | Quien lee los reportes | `ImpresoraReportes` |
| Formato de pesos (`$12.000`) | Cualquier salida | `FormatoMoneda` |

**Cómo quedó.** `ParqueaderoService` solo **orquesta**: busca el registro, pide el valor al
`Tarifario`, cobra con `Caja`, cierra el `Registro`, manda imprimir y notificar.

**Otros olores corregidos en esta fase**
- *Código duplicado (DRY):* `String.format(Locale.ROOT, "$%,.0f", x).replace(',', '.')` estaba
  copiado 7 veces → ahora existe `FormatoMoneda.pesos(...)`.
- *Obsesión por los primitivos / sin encapsulamiento:* `Registro` tenía campos públicos
  modificables desde cualquier clase → ahora son privados y se cierra con `registro.cerrar(...)`.
  Así no puede quedar un registro con salida y a la vez activo.

**Qué NO se tocó todavía (a propósito, un principio por commit):** los `instanceof`, los
condicionales por tipo y los `new` dentro del servicio. Se quitan en LSP, OCP y DIP.

**Verificación:** `./verificar.sh` → salida idéntica a `salida-esperada.txt`.

**Para sustentar**
- *¿Cómo supiste que había que separar `ParqueaderoService`?* Porque tenía más de una razón
  para cambiar (precios, formato de tiquete, reglas de caja...). Todo cambio tocaba la misma clase.
- *¿No es exagerado crear tantas clases?* La guía 5 dice que separar es exagerado cuando cada
  clase queda con una sola línea sin razón de cambio propia. Aquí cada una responde a un "quién"
  distinto. `FormatoMoneda` es la más pequeña y existe porque la regla estaba copiada 7 veces.
- *¿Por qué `Caja` devuelve `Optional`?* Para no imprimir dentro de la regla de negocio: la
  caja solo dice "ese medio no existe" y el servicio decide qué mostrar (cohesión).

## Fase 2. LSP: sustitución de Liskov

**Diagnóstico (guía 7).** Dos subclases prometían algo que no podían cumplir:

| Subclase | Qué prometía su superclase | Qué hacía | Síntoma |
|---|---|---|---|
| `Bicicleta` | `Vehiculo.getPlaca()`: todo vehículo tiene placa | `throw UnsupportedOperationException` | el servicio tenía un `instanceof Bicicleta` para evitar llamarlo |
| `ClienteMensualidad` | `Cliente.pagar()`: todo cliente puede pagar | `throw UnsupportedOperationException` | 3 `instanceof ClienteMensualidad` en el servicio y el tiquete |

Regla de la guía 7: *si para usar una subclase el código cliente necesita preguntar qué
subclase es, se rompió la sustitución.*

**Solución 1: `Bicicleta`.** El contrato real común a los tres vehículos no era "tiene placa"
sino **"tiene identificador"** (placa o ficha). `Vehiculo.getIdentificador()` lo cumplen todos.
Se borró `getPlaca()`, `getCodigoFicha()` y el `instanceof Bicicleta`.
(El contrato estaba mal planteado: se corrigió la jerarquía, no la subclase.)

**Solución 2: `ClienteMensualidad`.** En vez de heredar y romper el contrato, lo que **varía**
(cómo se le cobra al cliente) pasa a ser un objeto que el cliente **tiene** (composición,
guía 4): `PlanCliente` con tres implementaciones, todas sustituibles entre sí:

- `PlanNormal`: cobra el valor completo.
- `PlanEstudiante`: 10 % de descuento (reemplaza el `boolean estudiante` y su `if`).
- `PlanMensualidad`: cobra 0 y el tiquete muestra "Mensualidad" (reemplaza la subclase).

`Cliente.pagar()` ya no lanza nada: con mensualidad se llama con 0 y suma 0, así que no hace
falta un caso especial. `ClienteMensualidad` se eliminó.

**Verificación:** `./verificar.sh` → salida idéntica. Además, `grep` ya no encuentra
`instanceof` ni `UnsupportedOperationException` fuera de `roles/` (esos últimos se quitan en ISP).

**Para sustentar**
- *¿Por qué `Bicicleta extends Vehiculo` rompía LSP si "una bicicleta es un vehículo"?* Porque
  LSP no habla de lo que "es" en el mundo real sino del **contrato**: `Vehiculo` prometía placa
  y `Bicicleta` no podía darla. Una subclase debe poder reemplazar a la superclase sin sorpresas.
- *¿Qué señal te avisó?* Un `instanceof` en el cliente de la jerarquía y una excepción
  "no soportado" dentro de un método sobrescrito (guía 7, "señales de que se rompe el principio").
- *¿Por qué plan por composición y no una subclase `ClienteEstudiante`?* Porque con herencia
  habría una subclase por combinación (estudiante+mensualidad, ...) y una relación fija
  (guía 4). Con composición el plan se combina y se cambia sin tocar `Cliente`.

## Fase 3. ISP: segregación de interfaces

**Diagnóstico (guía 8).** `OperacionesParqueadero` tenía 5 métodos y obligaba a cada rol a
implementarlos todos, aunque no le correspondieran:

| Rol | Lo que sí hace | Lo que estaba obligado a implementar sin hacerlo |
|---|---|---|
| `Taquillero` | registrarEntrada, registrarSalida | `cerrarCaja` (lanzaba excepción), `generarReporteMensual` y `enviarCorreoPromocional` (métodos **vacíos** que fingían funcionar) |
| `Administrador` | cerrarCaja, reporte mensual, correo promocional | `registrarEntrada` y `registrarSalida` (lanzaban excepción) |

Señales del ISP roto (guía 8): métodos vacíos, excepciones "no soportado", y una interfaz
diseñada a la medida del servicio y no de quien la usa.

**Solución.** Dividir la interfaz **por cliente** (por quién la usa):

- `OperacionesTaquilla`: `registrarEntrada`, `registrarSalida`.
- `OperacionesAdministracion`: `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional`.

`Taquillero` implementa solo la primera; `Administrador` solo la segunda. El servicio
(`ParqueaderoService`) cumple las dos. Y los roles ahora **reciben la interfaz que necesitan**
(no la clase concreta del servicio): el `Taquillero` ni siquiera puede llamar a `cerrarCaja`
porque no existe en su interfaz → un error que antes era de **ejecución** (excepción) ahora es de
**compilación** (el método no existe).

**Verificación:** `./verificar.sh` → salida idéntica. `grep` ya no encuentra `instanceof` ni
`UnsupportedOperationException` en todo `src`.

**Para sustentar**
- *¿Cuál es la diferencia entre ISP y LSP aquí?* Las excepciones en `Taquillero`/`Administrador`
  también rompían LSP, pero la raíz era que la interfaz era demasiado grande (ISP): se cura
  haciéndola pequeña, no arreglando cada clase.
- *¿Por qué no una interfaz por método?* La guía 8 ("¿qué tan pequeñas?") dice que se agrupan
  los métodos que siempre los usa el mismo cliente. Entrada y salida van juntas en taquilla;
  caja, reporte y promoción juntas en administración.
- *¿Por qué los roles reciben la interfaz y no `ParqueaderoService`?* Para depender de lo mínimo
  que necesitan (preparación para DIP).
