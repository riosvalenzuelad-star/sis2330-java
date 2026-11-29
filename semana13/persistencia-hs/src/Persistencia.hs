module Persistencia
    ( parsearLinea
    , formatearLinea
    , guardarEstudiantes
    , cargarEstudiantes
    ) where

import Modelo (Estudiante, crearEstudiante)
import System.Directory (doesFileExist)
import Text.Read (readMaybe)

dividirPorComa :: String -> [String]
dividirPorComa texto = case break (== ',') texto of
    (campo, []) -> [campo]
    (campo, _ : resto) -> campo : dividirPorComa resto

parsearLinea :: String -> Either String Estudiante
parsearLinea linea = case dividirPorComa linea of
    [nombre, textoNota] -> do
        nota <- maybe (Left ("Nota no numerica: " ++ textoNota)) Right (readMaybe textoNota)
        crearEstudiante nombre nota
    campos ->
        Left ("Se esperaban 2 campos y hay " ++ show (length campos) ++ ": " ++ linea)

formatearLinea :: Estudiante -> String
formatearLinea (nombre, nota) = nombre ++ "," ++ show nota

guardarEstudiantes :: FilePath -> [Estudiante] -> IO ()
guardarEstudiantes ruta estudiantes =
    writeFile ruta (unlines (map formatearLinea estudiantes))

cargarEstudiantes :: FilePath -> IO [Either String Estudiante]
cargarEstudiantes ruta = do
    existe <- doesFileExist ruta
    if existe
        then do
            contenido <- readFile ruta
            let lineas = filter (not . null) (lines contenido)
            length contenido `seq` return (map parsearLinea lineas)
        else return []
