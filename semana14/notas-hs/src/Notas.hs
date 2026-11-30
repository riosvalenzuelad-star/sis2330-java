module Notas
    ( Nota
    , promedio
    , maximo
    , minimo
    , aprobado
    , clasificar
    , normalizar
    ) where

type Nota = Double

promedio :: [Nota] -> Double
promedio [] = 0
promedio notas = sum notas / fromIntegral (length notas)

maximo :: [Nota] -> Maybe Nota
maximo [] = Nothing
maximo (primera : resto) = Just (foldr max primera resto)

minimo :: [Nota] -> Maybe Nota
minimo [] = Nothing
minimo (primera : resto) = Just (foldr min primera resto)

aprobado :: Nota -> Bool
aprobado nota = nota >= 51

clasificar :: Nota -> String
clasificar nota
    | nota < 0 || nota > 100 = "Invalida"
    | nota >= 90 = "Excelente"
    | nota >= 70 = "Bueno"
    | nota >= 51 = "Suficiente"
    | otherwise = "Reprobado"

normalizar :: [Nota] -> [Nota]
normalizar = map (max 0 . min 100)
