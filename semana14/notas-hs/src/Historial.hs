module Historial
    ( Historial
    , vacio
    , registrarConsulta
    , consultar
    , ejecutarConsultas
    , consultasDe
    , totalConsultas
    ) where

import Control.Monad.State (State, get, modify, runState)
import Data.Maybe (fromMaybe)

type Historial = [(String, Int)]

vacio :: Historial
vacio = []

actualizar :: String -> Int -> Historial -> Historial
actualizar nombre cantidad historial =
    (nombre, cantidad) : filter ((/= nombre) . fst) historial

registrarConsulta :: String -> State Historial Int
registrarConsulta nombre = do
    historial <- get
    let nuevaCantidad = fromMaybe 0 (lookup nombre historial) + 1
    modify (actualizar nombre nuevaCantidad)
    return nuevaCantidad

consultar :: String -> Historial -> (Int, Historial)
consultar nombre = runState (registrarConsulta nombre)

ejecutarConsultas :: [String] -> ([Int], Historial)
ejecutarConsultas nombres = runState (mapM registrarConsulta nombres) vacio

consultasDe :: String -> Historial -> Int
consultasDe nombre historial = fromMaybe 0 (lookup nombre historial)

totalConsultas :: Historial -> Int
totalConsultas = sum . map snd
