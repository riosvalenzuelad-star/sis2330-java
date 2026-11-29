# persistencia-hs

Proyecto Haskell con Stack que guarda y carga una lista de estudiantes desde
un archivo CSV. Al iniciar carga estudiantes.csv (si existe) y lo reescribe
cada vez que se agrega o elimina un estudiante, de modo que los datos
sobreviven entre ejecuciones.

## Formato del archivo estudiantes.csv

Una linea por estudiante, con dos campos separados por coma: nombre y nota.

    Ana,80.0
    Luis,45.0

El nombre no puede estar vacio ni contener comas, y la nota debe ser un numero
entre 0 y 100.

## Manejo de errores con Either String Estudiante

- parsearLinea :: String -> Either String Estudiante es una funcion pura. Si la
  linea es valida devuelve Right (nombre, nota); si no, devuelve Left con un
  mensaje que explica el motivo (cantidad de campos, nota no numerica o fuera
  de rango). Nunca lanza una excepcion.
- cargarEstudiantes devuelve [Either String Estudiante], un resultado por
  linea. Main separa los Left de los Right con partitionEithers: los errores se
  muestran como avisos y las lineas validas se cargan igual.
- crearEstudiante encadena las validaciones con la notacion do del monad
  Either: el primer Left corta la cadena y se devuelve ese error.
- Se usa Either y no Maybe porque Maybe solo dice que fallo, mientras que
  Either dice por que.
- cargarEstudiantes usa doesFileExist para que el primer arranque, sin archivo,
  devuelva una lista vacia, y fuerza la lectura completa (length con seq) antes
  de devolver el resultado, porque readFile es perezoso y podria chocar con el
  writeFile posterior.

## Modulos

- src/Modelo.hs: tipo Estudiante, promedio y validaciones puras (Maybe y
  Either).
- src/Persistencia.hs: parseo y formateo puros, y lectura y escritura del CSV.
- app/Main.hs: menu de consola (agregar, listar, eliminar, promedio).
- test/Spec.hs: pruebas de las funciones puras.

## Como compilar y ejecutar

    stack build
    stack run
    stack test

Al ejecutar stack run dos veces seguidas, los estudiantes agregados en la
primera ejecucion siguen apareciendo en la segunda.
