# notas-hs

Proyecto Haskell con Stack para gestionar notas de estudiantes. Calcula
estadisticas con funciones puras, lleva un historial de consultas usando el
monad State y esta cubierto por pruebas unitarias (HUnit) y por propiedades
(QuickCheck).

## Estructura de modulos

- src/Notas.hs: funciones puras sobre notas (promedio, maximo, minimo,
  aprobado, clasificar y normalizar).
- src/Historial.hs: contador de consultas por estudiante implementado con el
  monad State (get, modify y runState), sin variables mutables.
- app/Main.hs: menu de consola con toda la entrada y salida (IO); delega los
  calculos a Notas y Historial.
- test/Spec.hs: pruebas HUnit de casos concretos y propiedades de QuickCheck.

## Como correr

    stack build && stack test && stack run

## Que aprendi

- Probar funciones puras es simple: se llama con una entrada conocida y se
  compara con la salida esperada, sin preparar nada.
- HUnit prueba casos concretos; QuickCheck prueba propiedades que deben
  cumplirse para cualquier entrada generada al azar (por ejemplo, que
  normalizar deja todas las notas entre 0 y 100, o que el maximo es cota de la
  lista).
- El monad State permite acumular un estado (el historial de consultas) sin
  mutacion: runState devuelve el resultado y el estado final.
- Las funciones que pueden fallar devuelven Maybe (maximo y minimo de una
  lista vacia) en lugar de lanzar excepciones.
- Las dependencias nuevas (mtl, HUnit y QuickCheck) se declaran en
  package.yaml.
