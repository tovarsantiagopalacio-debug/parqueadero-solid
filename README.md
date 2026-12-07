# Parqueadero El Parque: refactorización con SOLID

Sistema de parqueadero en Java 17+ (sin Maven, Gradle ni librerías externas) que funcionaba pero estaba
mal diseñado. Se analizó, se refactorizó **sin cambiar su comportamiento** y se extendió con camionetas y
pagos por Daviplata.

## Cómo ejecutar y verificar

```bash
./verificar.sh                          # compila, ejecuta Main y compara con salida-esperada-parte3.txt
./verificar.sh salida-esperada.txt      # solo valido hasta el commit de DIP (escenario de la Parte 2)
```

- `salida-esperada.txt`: la salida original del taller (escenario de la Parte 2).
- `salida-esperada-parte3.txt`: la salida con el escenario final (camioneta + Daviplata).
- `BITACORA.md`: diario de estudio con el porqué de cada decisión.

## Parte 1. Análisis del código base

Violaciones encontradas en el código **original** (commit `chore: codigo base...`):

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP** | `ParqueaderoService` (toda la clase; sobre todo `registrarSalida`) | En una sola clase se calculan cupos y tarifas, se cobra, se acumulan los totales de caja, se imprimen tiquetes y reportes y se envían correos. Tiene más de seis razones para cambiar. | Cambiar el formato del tiquete o las reglas de caja obliga a modificar la clase que también calcula el dinero. |
| **OCP** | `ParqueaderoService.registrarEntrada` (`switch` de cupos por tipo) y `registrarSalida` (`if` de tarifa por tipo y `switch` por medio de pago) | Cada tipo de vehículo y cada medio de pago está escrito a mano en condicionales; lo mismo en `cerrarCaja` y `generarReporteMensual`. | Agregar una camioneta o Daviplata obliga a editar 4 métodos que ya funcionaban. |
| **LSP** | `Bicicleta.getPlaca()` y `ClienteMensualidad.pagar()` | Lanzan `UnsupportedOperationException` aunque su superclase promete tener placa y poder pagar; el servicio usa `instanceof` para esquivarlos. | Cada código que use vehículos o clientes tiene que preguntar por el tipo concreto antes de llamar un método. |
| **ISP** | `OperacionesParqueadero`, implementada por `Taquillero` (`cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional`) y `Administrador` (`registrarEntrada`, `registrarSalida`) | Una interfaz de 5 métodos obliga a cada rol a implementar lo que no hace (excepciones o métodos vacíos). | Agregar un rol o una operación obliga a revisar todos los roles. |
| **DIP** | `ParqueaderoService` (campos `repositorio` y `notificador`) | El servicio crea con `new` `RepositorioMemoria` y `NotificadorCorreo`: la lógica de negocio depende de detalles concretos. | Cambiar el correo por SMS o la memoria por una base de datos exige editar el servicio y no se puede probar con clases falsas. |

Olores adicionales corregidos: expresión de formato de pesos copiada 7 veces, campos públicos en `Registro`,
tipo y medio de pago como `String` y números mágicos en las tarifas.

## Parte 2. Qué se cambió (un commit por principio)

| Commit | Cambio | Resultado |
|---|---|---|
| `refactor(srp)` | Se extraen `Tarifario`, `ControlCupos`, `Caja`, `ImpresoraTiquetes`, `ImpresoraReportes` y `FormatoMoneda`; `Registro` se encapsula. | `ParqueaderoService` solo orquesta; cada clase tiene una razón de cambio. |
| `refactor(lsp)` | `Vehiculo` expone un identificador común (placa o ficha) y el cliente delega el cobro en un `PlanCliente` (`PlanNormal`, `PlanEstudiante`, `PlanMensualidad`). | Desaparecen las excepciones y los `instanceof`; las subclases son sustituibles. |
| `refactor(isp)` | `OperacionesParqueadero` se divide en `OperacionesTaquilla` y `OperacionesAdministracion`. | Cada rol implementa solo lo que hace; los roles dependen de la interfaz que necesitan. |
| `refactor(ocp)` | `TipoVehiculo` y `MedioPago` con una clase por variante reemplazan los condicionales. | Un tipo o medio nuevo es una clase nueva. |
| `refactor(dip)` | Interfaces `RepositorioRegistros`, `Notificador`, `ImpresoraTiquetes` e `ImpresoraReportes`; inyección por constructor; `ParqueaderoService` se divide en `ServicioTaquilla` y `ServicioAdministracion`; `Main` ensambla todo. | Los servicios no crean sus colaboradores ni usan `System.out`. |

Después de cada paso se ejecutó `./verificar.sh`: la salida fue idéntica a `salida-esperada.txt`.

## Parte 3. Extensión

| Cambio | Archivos |
|---|---|
| Camioneta: $5.000 por hora o fracción, 1 cupo, línea `Camionetas:` | `modelo/TipoCamioneta.java` (nuevo) |
| Daviplata: sin recargo, referencia `DAVIPLATA-` desde 2001, línea `Daviplata:` | `pago/Daviplata.java` (nuevo) |
| Registro de ambos y escenario de `JKL321` (Jorge Perez, 13:00 a 15:30, Daviplata) | `app/Main.java` (único archivo de código existente modificado) |

En ese mismo commit solo se reformularon dos comentarios (`TipoVehiculo` y `MedioPago`) para que la búsqueda de `switch` del punto de verificación no diera falsos positivos; no cambió ninguna línea de código.

Comprobación del enunciado: el tiquete de la camioneta muestra `$15.000` y `DAVIPLATA-2001`; el cierre de caja
muestra `Daviplata: $15.000` y total `$30.654`; el reporte mensual muestra `Camionetas: 1` e ingresos `$30.654`.

## Verificación final

- Salida de la Parte 2 idéntica a `salida-esperada.txt` (comprobada en un clon limpio del commit de DIP).
- Ninguna clase lanza `UnsupportedOperationException` ni usa `instanceof` ni `switch` sobre tipo o medio de pago.
- Ninguna clase crea con `new` los objetos de los que depende, salvo `Main` (la entidad `Registro` sí se crea
  dentro de `ServicioTaquilla`, porque es un dato del dominio y no una dependencia).
- Java sin frameworks ni librerías externas.

## Estructura

```
src/parqueadero/
  app/            Main (único punto de ensamblaje)
  modelo/         Vehiculo, TipoVehiculo (+ tipos), Cliente, PlanCliente (+ planes), Registro
  pago/           MedioPago (+ Efectivo, Tarjeta, Nequi, Daviplata)
  roles/          OperacionesTaquilla, OperacionesAdministracion, Taquillero, Administrador
  servicio/       ServicioTaquilla, ServicioAdministracion, Tarifario, Caja y las abstracciones
  repositorio/    RepositorioMemoria
  notificacion/   NotificadorCorreo
  presentacion/   Impresoras de consola y FormatoMoneda
```
