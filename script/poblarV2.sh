#!/bin/bash

# Contraseñas: se pasan por variables de entorno, no se guardan en el repositorio
: "${ADMIN_PASSWORD:?Define ADMIN_PASSWORD (administrador de CentroEducativo)}"
: "${DEMO_PASSWORD:?Define DEMO_PASSWORD (usuarios de prueba)}"

# ============================================================
#  Script de poblado de CentroEducativo - Hito 2 ampliado
# ============================================================
#  Crea alumnos, profesores, asignaturas, matrículas y notas
#  de ejemplo para una demostración completa de la aplicación.
#
#  IMPORTANTE: ejecutar después de reiniciar CentroEducativo,
#  porque la aplicación no tiene persistencia y los POST de
#  recursos ya existentes fallarán.
# ============================================================

# Login como admin para insertar
KEY=$(curl -s --data '{"dni":"111111111","password":"'"$ADMIN_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  http://localhost:9090/CentroEducativo/login -c cucu -b cucu)
echo "Admin logueado. Key: $KEY"

# ---------- ALUMNOS ----------
echo -e "\n[+] Insertando alumnos"

for alumno in \
  '{"apellidos":"Wick","dni":"12345678A","nombre":"John","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Doe","dni":"87654321B","nombre":"Jane","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"García López","dni":"11223344C","nombre":"Carlos","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Martínez Ruiz","dni":"99887766D","nombre":"Laura","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Hernández Soler","dni":"55667788E","nombre":"Sofía","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Romero Vidal","dni":"33445566F","nombre":"Daniel","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Navarro Cano","dni":"77889900G","nombre":"Lucía","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Ortega Bravo","dni":"22113344H","nombre":"Marcos","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Iglesias Mora","dni":"66554477J","nombre":"Andrea","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Castro Pardo","dni":"44332211K","nombre":"Hugo","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Vidal Reyes","dni":"88776655L","nombre":"Paula","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Soriano Pla","dni":"11335577M","nombre":"Adrián","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Cabrera Luna","dni":"99001122N","nombre":"Marta","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Pastor Beltrán","dni":"55443388P","nombre":"Iván","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Mendoza Aliaga","dni":"66778800Q","nombre":"Claudia","password":"'"$DEMO_PASSWORD"'"}'
do
  curl -s --data "$alumno" \
    -X POST -H "content-type: application/json" \
    "http://localhost:9090/CentroEducativo/alumnos?key=$KEY" \
    -c cucu -b cucu -w "\n"
done

# ---------- PROFESORES ----------
echo -e "\n[+] Insertando profesores"

for profesor in \
  '{"apellidos":"Sánchez Pérez","dni":"22334455E","nombre":"Miguel","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Fernández Gil","dni":"55443322F","nombre":"Elena","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Torres Vega","dni":"66778899G","nombre":"Pablo","password":"'"$DEMO_PASSWORD"'"}' \
  '{"apellidos":"Romero Castro","dni":"44556677H","nombre":"Marta","password":"'"$DEMO_PASSWORD"'"}'
do
  curl -s --data "$profesor" \
    -X POST -H "content-type: application/json" \
    "http://localhost:9090/CentroEducativo/profesores?key=$KEY" \
    -c cucu -b cucu -w "\n"
done

# ---------- ASIGNATURAS ----------
# (DEW, IAP, DCU ya existen como datos de fábrica de CentroEducativo)
echo -e "\n[+] Insertando asignaturas"

for asignatura in \
  '{"acronimo":"ISW","nombre":"Ingenieria del Software","curso":3,"cuatrimestre":"A","creditos":6}' \
  '{"acronimo":"AIC","nombre":"Arquitectura e Ingenieria de Computadores","curso":3,"cuatrimestre":"A","creditos":6}' \
  '{"acronimo":"TSR","nombre":"Tecnologias de Sistemas en Redes","curso":3,"cuatrimestre":"A","creditos":6}' \
  '{"acronimo":"LTP","nombre":"Lenguajes Teoremas y Paradigmas","curso":2,"cuatrimestre":"A","creditos":6}'
do
  curl -s --data "$asignatura" \
    -X POST -H "content-type: application/json" \
    "http://localhost:9090/CentroEducativo/asignaturas?key=$KEY" \
    -c cucu -b cucu -w "\n"
done

# ---------- MATRÍCULAS ----------
echo -e "\n[+] Matriculando alumnos en asignaturas"

# Función auxiliar para no repetir tanto curl
matricular() {
  curl -s --data "$2" -X POST -H "content-type: application/json" \
    "http://localhost:9090/CentroEducativo/alumnos/$1/asignaturas?key=$KEY" \
    -c cucu -b cucu -w "\n"
}

# Matriculamos cada alumno en varias asignaturas (mezclando fábrica + script)

# John Wick (12345678A) → ISW, LTP, DEW, AIC
matricular "12345678A" "ISW"
matricular "12345678A" "LTP"
matricular "12345678A" "DEW"
matricular "12345678A" "AIC"

# Jane Doe (87654321B) → AIC, ISW, IAP, DCU
matricular "87654321B" "AIC"
matricular "87654321B" "ISW"
matricular "87654321B" "IAP"
matricular "87654321B" "DCU"

# Carlos García (11223344C) → TSR, LTP, ISW, DEW
matricular "11223344C" "TSR"
matricular "11223344C" "LTP"
matricular "11223344C" "ISW"
matricular "11223344C" "DEW"

# Laura Martínez (99887766D) → LTP, AIC, IAP
matricular "99887766D" "LTP"
matricular "99887766D" "AIC"
matricular "99887766D" "IAP"

# Sofía Hernández (55667788E) → ISW, AIC, DEW, DCU, TSR
matricular "55667788E" "ISW"
matricular "55667788E" "AIC"
matricular "55667788E" "DEW"
matricular "55667788E" "DCU"
matricular "55667788E" "TSR"

# Daniel Romero (33445566F) → TSR, LTP, IAP
matricular "33445566F" "TSR"
matricular "33445566F" "LTP"
matricular "33445566F" "IAP"

# Lucía Navarro (77889900G) → ISW, DEW, DCU
matricular "77889900G" "ISW"
matricular "77889900G" "DEW"
matricular "77889900G" "DCU"

# Marcos Ortega (22113344H) → AIC, LTP, TSR, ISW
matricular "22113344H" "AIC"
matricular "22113344H" "LTP"
matricular "22113344H" "TSR"
matricular "22113344H" "ISW"

# Andrea Iglesias (66554477J) → DEW, IAP, AIC
matricular "66554477J" "DEW"
matricular "66554477J" "IAP"
matricular "66554477J" "AIC"

# Hugo Castro (44332211K) → ISW, TSR, DCU, LTP
matricular "44332211K" "ISW"
matricular "44332211K" "TSR"
matricular "44332211K" "DCU"
matricular "44332211K" "LTP"

# Paula Vidal (88776655L) → DEW, DCU, AIC
matricular "88776655L" "DEW"
matricular "88776655L" "DCU"
matricular "88776655L" "AIC"

# Adrián Soriano (11335577M) → LTP, ISW, TSR
matricular "11335577M" "LTP"
matricular "11335577M" "ISW"
matricular "11335577M" "TSR"

# Marta Cabrera (99001122N) → IAP, DEW, AIC, ISW
matricular "99001122N" "IAP"
matricular "99001122N" "DEW"
matricular "99001122N" "AIC"
matricular "99001122N" "ISW"

# Iván Pastor (55443388P) → TSR, LTP, DCU
matricular "55443388P" "TSR"
matricular "55443388P" "LTP"
matricular "55443388P" "DCU"

# Claudia Mendoza (66778800Q) → DEW, ISW, AIC, IAP
matricular "66778800Q" "DEW"
matricular "66778800Q" "ISW"
matricular "66778800Q" "AIC"
matricular "66778800Q" "IAP"

# ---------- PROFESORES <-> ASIGNATURAS ----------
echo -e "\n[+] Asignando profesores a asignaturas"

asignar_profesor() {
  curl -s --data "$2" -X POST -H "content-type: application/json" \
    "http://localhost:9090/CentroEducativo/profesores/$1/asignaturas?key=$KEY" \
    -c cucu -b cucu -w "\n"
}

# Miguel Sánchez (22334455E) → ISW, AIC
asignar_profesor "22334455E" "ISW"
asignar_profesor "22334455E" "AIC"

# Elena Fernández (55443322F) → LTP, ISW, DEW
asignar_profesor "55443322F" "LTP"
asignar_profesor "55443322F" "ISW"
asignar_profesor "55443322F" "DEW"

# Pablo Torres (66778899G) → TSR, DCU
asignar_profesor "66778899G" "TSR"
asignar_profesor "66778899G" "DCU"

# Marta Romero (44556677H) → AIC, IAP, LTP
asignar_profesor "44556677H" "AIC"
asignar_profesor "44556677H" "IAP"
asignar_profesor "44556677H" "LTP"

# ---------- NOTAS PRECARGADAS ----------
# CentroEducativo solo permite poner notas al profesor que imparte
# la asignatura, así que para cada nota nos identificamos con el
# profesor correspondiente.
echo -e "\n[+] Asignando notas de ejemplo"

set_nota() {
  # $1 dni profesor, $2 dni alumno, $3 acronimo, $4 nota
  rm -f cucu
  KEY_P=$(curl -s --data "{\"dni\":\"$1\",\"password\":\"$DEMO_PASSWORD\"}" \
    -X POST -H "content-type: application/json" \
    http://localhost:9090/CentroEducativo/login -c cucu -b cucu)
  curl -s -X PUT \
    "http://localhost:9090/CentroEducativo/alumnos/$2/asignaturas/$3?key=$KEY_P" \
    -H "content-type: application/json" \
    -d "$4" \
    -c cucu -b cucu -w "\n"
}

# Miguel pone notas en ISW
set_nota "22334455E" "12345678A" "ISW" "7.5"
set_nota "22334455E" "87654321B" "ISW" "6.0"
set_nota "22334455E" "11223344C" "ISW" "8.5"
set_nota "22334455E" "55667788E" "ISW" "9.0"
set_nota "22334455E" "22113344H" "ISW" "4.5"

# Miguel pone notas en AIC
set_nota "22334455E" "87654321B" "AIC" "5.5"
set_nota "22334455E" "55667788E" "AIC" "7.0"
set_nota "22334455E" "22113344H" "AIC" "6.5"

# Elena pone notas en LTP
set_nota "55443322F" "12345678A" "LTP" "8.0"
set_nota "55443322F" "11223344C" "LTP" "7.0"
set_nota "55443322F" "99887766D" "LTP" "6.5"
set_nota "55443322F" "22113344H" "LTP" "9.5"

# Elena pone notas en DEW
set_nota "55443322F" "12345678A" "DEW" "8.5"
set_nota "55443322F" "55667788E" "DEW" "7.5"
set_nota "55443322F" "77889900G" "DEW" "6.0"

# Pablo pone notas en TSR
set_nota "66778899G" "11223344C" "TSR" "5.0"
set_nota "66778899G" "33445566F" "TSR" "7.5"
set_nota "66778899G" "22113344H" "TSR" "8.0"

# Marta pone notas en IAP
set_nota "44556677H" "87654321B" "IAP" "6.5"
set_nota "44556677H" "33445566F" "IAP" "7.0"
set_nota "44556677H" "66554477J" "IAP" "8.5"

echo -e "\n[+] Script finalizado correctamente"