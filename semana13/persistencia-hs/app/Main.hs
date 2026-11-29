module Main (main) where

import Data.Either (partitionEithers)
import Modelo (Estudiante, crearEstudiante, promedio)
import Persistencia (cargarEstudiantes, guardarEstudiantes)
import System.IO (hFlush, stdout)
import Text.Read (readMaybe)

archivo :: FilePath
archivo = "estudiantes.csv"

pedir :: String -> IO String
pedir mensaje = do
  putStr mensaje
  hFlush stdout
  getLine

mostrar :: Estudiante -> String
mostrar (nombre, nota) = nombre ++ ": " ++ show nota

agregar :: [Estudiante] -> IO [Estudiante]
agregar estudiantes = do
  nombre <- pedir "Nombre: "
  textoNota <- pedir "Nota: "
  case readMaybe textoNota of
    Nothing -> do
      putStrLn "La nota debe ser un numero."
      return estudiantes
    Just nota -> case crearEstudiante nombre nota of
      Left mensaje -> do
        putStrLn ("Error: " ++ mensaje)
        return estudiantes
      Right nuevo -> do
        let actualizados = estudiantes ++ [nuevo]
        guardarEstudiantes archivo actualizados
        putStrLn "Estudiante agregado."
        return actualizados

listar :: [Estudiante] -> IO ()
listar [] = putStrLn "No hay estudiantes."
listar estudiantes = mapM_ (putStrLn . mostrar) estudiantes

eliminar :: [Estudiante] -> IO [Estudiante]
eliminar estudiantes = do
  nombre <- pedir "Nombre a eliminar: "
  let restantes = filter (\(otro, _) -> otro /= nombre) estudiantes
  if length restantes == length estudiantes
    then do
      putStrLn "No se encontro ese estudiante."
      return estudiantes
    else do
      guardarEstudiantes archivo restantes
      putStrLn "Estudiante eliminado."
      return restantes

bucle :: [Estudiante] -> IO ()
bucle estudiantes = do
  putStrLn ""
  putStrLn "1. Agregar 2. Listar 3. Eliminar 4. Promedio 5. Salir"
  opcion <- pedir "Opcion: "
  case opcion of
    "1" -> agregar estudiantes >>= bucle
    "2" -> listar estudiantes >> bucle estudiantes
    "3" -> eliminar estudiantes >>= bucle
    "4" -> putStrLn ("Promedio: " ++ show (promedio estudiantes)) >> bucle estudiantes
    "5" -> putStrLn "Hasta luego."
    _ -> putStrLn "Opcion invalida." >> bucle estudiantes

main :: IO ()
main = do
  resultados <- cargarEstudiantes archivo
  let (errores, validos) = partitionEithers resultados
  mapM_ (putStrLn . ("Aviso: " ++)) errores
  putStrLn (show (length validos) ++ " estudiantes cargados.")
  bucle validos
