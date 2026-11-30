module Main (main) where

import Historial (Historial, consultar, totalConsultas, vacio)
import Notas (clasificar, maximo, minimo, promedio)
import System.IO (hFlush, stdout)
import Text.Read (readMaybe)

type Registro = (String, Double)

pedir :: String -> IO String
pedir mensaje = do
  putStr mensaje
  hFlush stdout
  getLine

agregar :: [Registro] -> IO [Registro]
agregar registros = do
  nombre <- pedir "Nombre: "
  textoNota <- pedir "Nota (0 a 100): "
  case readMaybe textoNota of
    Just nota
      | not (null nombre) && nota >= 0 && nota <= 100 -> do
          putStrLn "Estudiante agregado."
          return (registros ++ [(nombre, nota)])
    _ -> do
      putStrLn "Datos invalidos: nombre vacio o nota fuera de rango."
      return registros

estadisticas :: [Registro] -> IO ()
estadisticas [] = putStrLn "No hay notas."
estadisticas registros = do
  let notas = map snd registros
  putStrLn ("Promedio: " ++ show (promedio notas))
  putStrLn ("Maximo: " ++ maybe "-" show (maximo notas))
  putStrLn ("Minimo: " ++ maybe "-" show (minimo notas))

consultarRegistro :: [Registro] -> Historial -> IO Historial
consultarRegistro registros historial = do
  nombre <- pedir "Nombre a consultar: "
  case lookup nombre registros of
    Nothing -> do
      putStrLn "No se encontro ese estudiante."
      return historial
    Just nota -> do
      let (veces, nuevoHistorial) = consultar nombre historial
      putStrLn (nombre ++ ": " ++ show nota ++ " (" ++ clasificar nota ++ ")")
      putStrLn ("Consultas de " ++ nombre ++ ": " ++ show veces)
      return nuevoHistorial

bucle :: [Registro] -> Historial -> IO ()
bucle registros historial = do
  putStrLn ""
  putStrLn "1. Agregar 2. Consultar 3. Estadisticas 4. Total de consultas 5. Salir"
  opcion <- pedir "Opcion: "
  case opcion of
    "1" -> do
      actualizados <- agregar registros
      bucle actualizados historial
    "2" -> do
      nuevoHistorial <- consultarRegistro registros historial
      bucle registros nuevoHistorial
    "3" -> do
      estadisticas registros
      bucle registros historial
    "4" -> do
      putStrLn ("Total de consultas: " ++ show (totalConsultas historial))
      bucle registros historial
    "5" -> putStrLn "Hasta luego."
    _ -> do
      putStrLn "Opcion invalida."
      bucle registros historial

main :: IO ()
main = bucle [] vacio
