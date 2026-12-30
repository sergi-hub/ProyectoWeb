#!/bin/bash

# Contraseñas: se pasan por variables de entorno, no se guardan en el repositorio
: "${ADMIN_PASSWORD:?Define ADMIN_PASSWORD (administrador de CentroEducativo)}"
: "${DEMO_PASSWORD:?Define DEMO_PASSWORD (usuarios de prueba)}"

#Generamos la llave para poder insertar elementos como admin
KEY=$(curl -s --data '{"dni":"111111111","password":"'"$ADMIN_PASSWORD"'"}' -X POST -H "content-type: application/json" http://localhost:9090/CentroEducativo/login -c cucu -b cucu)

#Insertamos alumnos
echo -e "Insertando usuarios"
curl -s --data '{"apellidos": "Wick", "dni": "12345678A", "nombre": "John", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "Doe", "dni": "87654321B", "nombre": "Jane", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "García López", "dni": "11223344C", "nombre": "Carlos", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "Martínez Ruiz", "dni": "99887766D", "nombre": "Laura", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos?key=$KEY" \
  -c cucu -b cucu -w "\n"

#Insertamos profesores
echo -e  "\nInsertando profesores"

curl -s --data '{"apellidos": "Sánchez Pérez", "dni": "22334455E", "nombre": "Miguel", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "Fernández Gil", "dni": "55443322F", "nombre": "Elena", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "Torres Vega", "dni": "66778899G", "nombre": "Pablo", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data '{"apellidos": "Romero Castro", "dni": "44556677H", "nombre": "Marta", "password": "'"$DEMO_PASSWORD"'"}' \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores?key=$KEY" \
  -c cucu -b cucu -w "\n"

#Insertamos asignaturas
echo -e "\nInsertando asignaturas"

curl -s --data '{"acronimo": "ISW", "nombre": "Ingenieria del Software", "curso": 3, "cuatrimestre": "A","creditos": 6}' \
	-X POST -H "content-type: application/json" \
	"http://localhost:9090/CentroEducativo/asignaturas?key=$KEY" \
	-c cucu -b cucu -w "\n"

curl -s --data '{"acronimo": "AIC", "nombre": "Arquitectura e Igenieria de Computadores", "curso": 3, "cuatrimestre": "A","creditos": 6}' \
	-X POST -H "content-type: application/json" \
	"http://localhost:9090/CentroEducativo/asignaturas?key=$KEY" \
	-c cucu -b cucu -w "\n"

curl -s --data '{"acronimo": "TSR", "nombre": "Tecnologias de Sistemas en Redes", "curso": 3, "cuatrimestre": "A","creditos": 6}' \
	-X POST -H "content-type: application/json" \
	"http://localhost:9090/CentroEducativo/asignaturas?key=$KEY" \
	-c cucu -b cucu -w "\n"

curl -s --data '{"acronimo": "LTP", "nombre": "Lenguajes Teoremas y Paradigmas", "curso": 2, "cuatrimestre": "A","creditos": 6}' \
	-X POST -H "content-type: application/json" \
	"http://localhost:9090/CentroEducativo/asignaturas?key=$KEY" \
	-c cucu -b cucu -w "\n"

#Matriculamos alumnos
echo -e "\nMatriculando alumnos"
curl -s --data "ISW" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/12345678A/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "LTP" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/12345678A/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "AIC" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/37264096W/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "TSR" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/37264096W/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "AIC" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/87654321B/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "IAP" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/87654321B/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "ISW" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/87654321B/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "TSR" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/11223344C/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "LTP" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/11223344C/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "LTP" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/alumnos/99887766D/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

#Asignamos profesores a asignaturas
echo -e "\nAsignando profesores a asignaturas"
curl -s --data "ISW" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores/22334455E/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "LTP" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores/55443322F/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "ISW" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores/55443322F/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "TSR" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores/66778899G/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

curl -s --data "AIC" \
  -X POST -H "content-type: application/json" \
  "http://localhost:9090/CentroEducativo/profesores/44556677H/asignaturas?key=$KEY" \
  -c cucu -b cucu -w "\n"

echo -e "\n[+] Script finalizado correctamente"








