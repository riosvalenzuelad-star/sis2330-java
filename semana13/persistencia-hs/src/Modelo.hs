module Modelo
    ( Estudiante
    , promedio
    , buscarEstudiante
    , divisionSegura
    , notaEscalada
    , validarNombre
    , validarNota
    , crearEstudiante
    ) where

type Estudiante = (String, Double)

promedio :: [Estudiante] -> Double
promedio [] = 0
promedio estudiantes = sum (map snd estudiantes) / fromIntegral (length estudiantes)

buscarEstudiante :: String -> [Estudiante] -> Maybe Estudiante
buscarEstudiante _ [] = Nothing
buscarEstudiante nombre (estudiante : resto)
    | fst estudiante == nombre = Just estudiante
    | otherwise = buscarEstudiante nombre resto

divisionSegura :: Double -> Double -> Maybe Double
divisionSegura a b
    | b == 0 = Nothing
    | otherwise = Just (a / b)

notaEscalada :: String -> [Estudiante] -> Maybe Double
notaEscalada nombre lista = do
    (_, nota) <- buscarEstudiante nombre lista
    divisionSegura nota 10

validarNombre :: String -> Either String String
validarNombre nombre
    | null nombre = Left "El nombre no puede estar vacio"
    | ',' `elem` nombre = Left "El nombre no puede contener comas"
    | otherwise = Right nombre

validarNota :: Double -> Either String Double
validarNota nota
    | isNaN nota || nota < 0 || nota > 100 =
        Left ("Nota fuera de rango (0 a 100): " ++ show nota)
    | otherwise = Right nota

crearEstudiante :: String -> Double -> Either String Estudiante
crearEstudiante nombre nota = do
    nombreValido <- validarNombre nombre
    notaValida <- validarNota nota
    return (nombreValido, notaValida)
