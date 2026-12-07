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
