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
