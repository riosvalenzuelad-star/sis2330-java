module Main (main) where

import Control.Monad (unless)
import Data.Either (isLeft)
import Modelo (Estudiante, buscarEstudiante, crearEstudiante, divisionSegura, notaEscalada, validarNota)
import Persistencia (formatearLinea, parsearLinea)
import System.Exit (exitFailure)

ejemplo :: [Estudiante]
ejemplo = [("Ana", 80), ("Luis", 45)]

main :: IO ()
main = do
  let resultados =
        [ parsearLinea "Ana,80" == Right ("Ana", 80)
        , isLeft (parsearLinea "Ana")
        , isLeft (parsearLinea "Ana,abc")
        , isLeft (parsearLinea "Ana,150")
        , isLeft (parsearLinea "Ana,80,extra")
        , isLeft (parsearLinea "")
        , parsearLinea (formatearLinea ("Marta", 92.5)) == Right ("Marta", 92.5)
        , crearEstudiante "Luis" 45 == Right ("Luis", 45)
        , isLeft (crearEstudiante "" 50)
        , validarNota 101 == Left "Nota fuera de rango (0 a 100): 101.0"
        , buscarEstudiante "Ana" ejemplo == Just ("Ana", 80)
        , buscarEstudiante "Zoe" ejemplo == Nothing
        , divisionSegura 10 0 == Nothing
        , notaEscalada "Ana" ejemplo == Just 8
        , notaEscalada "Zoe" ejemplo == Nothing
        ]
  unless (and resultados) exitFailure
  putStrLn "Todas las pruebas pasaron"
