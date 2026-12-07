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

## Fase 4. OCP: abierto/cerrado

**Diagnóstico (guía 6).** Los dos cambios que ya anunció el parqueadero (camionetas y
Daviplata) obligaban a **editar** código que ya funcionaba. Dónde estaba cada condicional:

| Qué varía | Dónde estaba el condicional | Cuántos lugares había que editar para agregar uno nuevo |
|---|---|---|
| Tipo de vehículo | `switch` de cupos (`registrarEntrada`), `if` de tarifa (`registrarSalida`), contadores en el reporte mensual | 3 métodos (+ una subclase nueva) |
| Medio de pago | `switch` en `Caja.cobrar` (recargo, referencia, total) y una línea por medio en el cierre de caja | 2 métodos + un campo nuevo |

Además, tipo y medio eran `String`: escribir `"carro "` con un espacio fallaba **al ejecutar**
(guía 6, paso 5), no al compilar.

**Solución: polimorfismo.** Se separa lo que varía detrás de una interfaz y una clase por variante:

- `TipoVehiculo` (nombre, etiqueta de reporte, cupos, tarifa por hora) → `TipoCarro`,
  `TipoMoto`, `TipoBicicleta`. Las subclases `Carro`/`Moto`/`Bicicleta` se eliminaron: solo fijaban
  un String y ahora el tipo es un objeto con sus reglas. `Vehiculo` recibe el tipo por constructor.
- `MedioPago` (nombre, etiqueta de cierre, recargo, referencia) → `Efectivo`, `Tarjeta`, `Nequi`.
  El consecutivo de Nequi es ahora estado propio de `Nequi`.
- `Tarifario` ya no tiene `if`: `horas * tipo.tarifaPorHora()`.
- `Caja` guarda un total **por cada** `MedioPago` que recibe (sin conocer cuáles son).
- `ImpresoraReportes` recorre los tipos y los medios que recibe y cada uno aporta su etiqueta.
- Desaparecen dos ramas imposibles ("tipo no soportado" y "medio de pago no valido"): con
  objetos un tipo o medio inválido ya no se puede escribir (error de compilación, no de ejecución).
  El escenario del taller nunca pasa por ellas, por eso la salida no cambia.

**¿Y quién decide qué clase crear?** (guía 6, "¿y quién decide?") La decisión no desaparece: se
mueve a **un solo lugar**, `Main`, donde se arma la aplicación y se entregan las listas de tipos y
medios al servicio.

**Detalle numérico:** las fórmulas se copiaron tal cual (`valor + (valor * 0.03)`,
`valor - (valor * 0.10)`) para que los `double` den exactamente los mismos resultados.

**Verificación:** `./verificar.sh` → salida idéntica; `grep` ya no encuentra `switch`, ni
`equals("...")` por tipo o medio fuera de las clases de cada variante.

**Para sustentar**
- *¿Qué significa "abierto a extensión, cerrado a modificación"?* Se agrega comportamiento nuevo
  creando clases nuevas sin editar las que ya funcionan. Prueba: para camioneta y Daviplata solo
  se crean clases y se cambia `Main` (ver fase 6).
- *¿Cerrado a qué?* (guía 6) No se cierra "todo": se cierra frente al **cambio que se espera**
  (nuevos tipos de vehículo y de pago). Hacerlo frente a cambios que nunca llegan es YAGNI.
- *¿Por qué una clase por tipo si solo cambian cuatro datos?* Por claridad con el curso:
  es el patrón interfaz + una clase por variante de la guía 6. Con solo datos, una única clase
  parametrizada también serviría; se eligió la forma del curso porque cada tipo podría tener
  reglas propias distintas más adelante (p. ej. tarifa con tope de la guía 6).

## Fase 5. DIP: inversión de dependencias

**Diagnóstico (guía 9).** `ParqueaderoService` (ya partido en SRP) seguía creando con `new` sus
detalles técnicos: `new RepositorioMemoria()`, `new NotificadorCorreo()`, y las impresoras. Y
escribía directo con `System.out` ("No hay cupo...", "No se encontro..."). La lógica de negocio
(alto nivel) dependía de detalles (bajo nivel): cambiar el correo por SMS o la memoria por una
base de datos obligaba a **editar el servicio**, y no se podía probar sin los detalles reales.

**Qué se invierte (guía 9).** No es "usar interfaces porque sí": la **interfaz la define quien la
usa** (el servicio) según lo que necesita, y los detalles la implementan. La flecha de dependencia
se invierte: antes `servicio → RepositorioMemoria`; ahora `RepositorioMemoria → RepositorioRegistros ← servicio`.

| Abstracción (la define el servicio) | Detalle que la implementa |
|---|---|
| `RepositorioRegistros` | `RepositorioMemoria` |
| `Notificador` | `NotificadorCorreo` |
| `ImpresoraTiquetes` | `ImpresoraTiquetesConsola` |
| `ImpresoraReportes` | `ImpresoraReportesConsola` |

`Tarifario` y `Caja` son lógica de negocio, no detalles técnicos: se reciben por constructor pero
**sin** interfaz (la guía 10 dice: si una interfaz no tendrá más de una implementación, sobra).

**Inyección por constructor y punto de ensamblaje.** Los servicios reciben todo por constructor;
`Main` es el **único** lugar que conoce las clases concretas y las crea una sola vez (compartiendo
`repositorio`, `notificador` y `caja` entre taquilla y administración).

**Cambio de diseño aprovechado en esta fase:** `ParqueaderoService` se dividió en dos servicios que
calzan con las interfaces de rol de ISP:

- `ServicioTaquilla implements OperacionesTaquilla` (entrada y salida).
- `ServicioAdministracion implements OperacionesAdministracion` (caja, reporte, promoción).

Así ninguno pasa de 5 parámetros (guía 3: "lista larga de parámetros" es un olor) y cada uno
responde a un solo rol. La entidad `Registro` sí se crea con `new` dentro de `ServicioTaquilla`:
es un dato del dominio, no una dependencia.

**Verificación:** `./verificar.sh` → salida idéntica. No quedan `new` de clases colaboradoras ni
`System.out` fuera de `Main` y de las clases `*Consola`/`NotificadorCorreo` (los detalles).

**Para sustentar**
- *Diferencia entre inversión, inyección y contenedor* (guía 9, "tres términos que se confunden"):
  **inversión** = el principio (depender de abstracciones); **inyección** = la técnica (recibir las
  dependencias por constructor); **contenedor** = una herramienta que automatiza la inyección
  (Spring). Aquí se hace inyección manual en `Main`, sin frameworks (lo exige el taller).
- *¿Cómo probarías `ServicioTaquilla` sin imprimir ni mandar correos?* Pasándole un repositorio en
  memoria, un `Notificador` falso que guarde los mensajes y una `ImpresoraTiquetes` falsa: eso es
  lo que ahora permite el DIP.
- *¿Por qué las interfaces están en el paquete `servicio` y no junto a sus implementaciones?*
  Porque las define el módulo de alto nivel según su necesidad; las implementaciones apuntan a él.

## Fase 6. Parte 3: extensión (camioneta y Daviplata)

**Pedido del parqueadero.**
- **Camioneta:** se identifica por placa, $5.000 por hora o fracción, **1 cupo**, línea `Camionetas:` en el reporte mensual.
- **Daviplata:** sin recargo, referencia `DAVIPLATA-` + consecutivo desde 2001, línea `Daviplata:` en el cierre de caja.
- Escenario nuevo (después de las salidas y antes del cierre de caja): entrada de la camioneta `JKL321`
  de Jorge Perez a las 13:00, salida a las 15:30 pagando con Daviplata.

**Qué se hizo (y es la prueba del OCP):**

| Archivo | Acción |
|---|---|
| `modelo/TipoCamioneta.java` | **creado** (nombre, etiqueta, 1 cupo, $5.000) |
| `pago/Daviplata.java` | **creado** (sin recargo, referencia con consecutivo desde 2001) |
| `app/Main.java` | **modificado**: se crean los dos objetos, se registran en las listas y se agrega el escenario |
| `TipoVehiculo.java` y `MedioPago.java` | solo se reformuló un **comentario** en cada una (para que el `grep` de `switch` no diera falsos positivos); ninguna línea de código cambió |
| Todo lo demás (`Tarifario`, `Caja`, servicios, impresoras, roles, repositorio) | **no se tocó** |

No se agregó ningún condicional por tipo de vehículo ni por medio de pago. Las líneas `Camionetas:` y
`Daviplata:` salen solas porque los reportes recorren los tipos y medios que reciben.

**Verificación (punto 5 del enunciado):** el tiquete de la camioneta muestra `$15.000` (3 h × $5.000) y
`DAVIPLATA-2001`; el cierre de caja muestra `Daviplata: $15.000` y total `$30.654` (15.654 + 15.000); el
reporte mensual muestra `Camionetas: 1` e ingresos `$30.654`. La salida completa quedó en
`salida-esperada-parte3.txt` (generada por el programa y comprobada contra esos valores). Su diferencia con
`salida-esperada.txt` son solo las líneas nuevas (más Total e Ingresos, que cambian por el nuevo ingreso).

**Para sustentar**
- *¿Cómo demuestras que el diseño es OCP?* Para soportar camioneta y Daviplata solo se crearon dos
  clases y se registraron en `Main`; ninguna clase que ya funcionaba se modificó. Antes habría que haber
  editado el `switch` de cupos, el `if` de tarifa, la caja y los dos reportes.
- *¿Por qué el cupo de la camioneta no afecta a los carros?* Los cupos se cuentan por nombre de tipo
  (`contarActivosPorTipo`), y cada tipo trae su propio límite.
- *¿Y el consecutivo de Daviplata?* Es estado propio de `Daviplata` (empieza en 2000 y se incrementa
  antes de usarse), igual que el de Nequi (1000 → primera referencia 1001).
