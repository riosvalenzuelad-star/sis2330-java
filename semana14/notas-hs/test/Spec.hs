module Main (main) where

import Control.Monad (unless)
import Historial (consultar, consultasDe, ejecutarConsultas, totalConsultas, vacio)
import Notas (aprobado, clasificar, maximo, minimo, normalizar, promedio)
import System.Exit (exitFailure)
import Test.HUnit (Counts (..), Test (..), assertEqual, runTestTT)
import Test.QuickCheck (Property, isSuccess, quickCheckResult, (===))

pruebas :: Test
pruebas = TestList
  [ TestCase (assertEqual "promedio de lista vacia" 0 (promedio []))
  , TestCase (assertEqual "promedio simple" 70 (promedio [60, 80]))
  , TestCase (assertEqual "maximo de lista vacia" Nothing (maximo []))
  , TestCase (assertEqual "maximo" (Just 90) (maximo [70, 90, 80]))
  , TestCase (assertEqual "minimo" (Just 70) (minimo [70, 90, 80]))
  , TestCase (assertEqual "aprobado con 51" True (aprobado 51))
  , TestCase (assertEqual "reprobado con 50.9" False (aprobado 50.9))
  , TestCase (assertEqual "clasificar excelente" "Excelente" (clasificar 95))
  , TestCase (assertEqual "clasificar bueno" "Bueno" (clasificar 75))
  , TestCase (assertEqual "clasificar suficiente" "Suficiente" (clasificar 55))
  , TestCase (assertEqual "clasificar reprobado" "Reprobado" (clasificar 20))
  , TestCase (assertEqual "clasificar invalida" "Invalida" (clasificar 120))
  , TestCase (assertEqual "normalizar" [0, 50, 100] (normalizar [-5, 50, 130]))
  , TestCase (assertEqual "primera consulta" 1 (fst (consultar "Ana" vacio)))
  , TestCase (assertEqual "resultados en secuencia" [1, 1, 2]
      (fst (ejecutarConsultas ["Ana", "Luis", "Ana"])))
  , TestCase (assertEqual "consultas de Ana" 2
      (consultasDe "Ana" (snd (ejecutarConsultas ["Ana", "Luis", "Ana"]))))
  , TestCase (assertEqual "total de consultas" 3
      (totalConsultas (snd (ejecutarConsultas ["Ana", "Luis", "Ana"]))))
  ]

propNormalizarEnRango :: [Double] -> Bool
propNormalizarEnRango notas = all (\n -> n >= 0 && n <= 100) (normalizar notas)

propNormalizarIdempotente :: [Double] -> Property
propNormalizarIdempotente notas = normalizar (normalizar notas) === normalizar notas

propNormalizarConservaLongitud :: [Double] -> Property
propNormalizarConservaLongitud notas = length (normalizar notas) === length notas

propMaximoEsCota :: [Double] -> Bool
propMaximoEsCota notas = maybe True (\m -> all (<= m) notas) (maximo notas)

propMinimoEsCota :: [Double] -> Bool
propMinimoEsCota notas = maybe True (\m -> all (>= m) notas) (minimo notas)

propMaximoIgnoraOrden :: [Double] -> Property
propMaximoIgnoraOrden notas = maximo (reverse notas) === maximo notas

main :: IO ()
main = do
  conteo <- runTestTT pruebas
  propiedades <- sequence
    [ quickCheckResult propNormalizarEnRango
    , quickCheckResult propNormalizarIdempotente
    , quickCheckResult propNormalizarConservaLongitud
    , quickCheckResult propMaximoEsCota
    , quickCheckResult propMinimoEsCota
    , quickCheckResult propMaximoIgnoraOrden
    ]
  let hunitOk = failures conteo == 0 && errors conteo == 0
      quickCheckOk = all isSuccess propiedades
  unless (hunitOk && quickCheckOk) exitFailure
  putStrLn "Todas las pruebas pasaron"
