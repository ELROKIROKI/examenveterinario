# Veterinaria

Aplicación Java para una clínica veterinaria que gestiona mascotas y sus visitas.
Los datos de partida llegan en `mascotas.json`; se cargan, se genera la agenda de un día,
se guardan en MySQL con JDBC y se consultan y corrigen con Hibernate.

## Requisitos

- Java 27
- Maven 3
- MySQL con la base `veterinaria` (esquema del Anexo A ya ejecutado)

## Configuración

- JDBC: constantes `URL`, `USUARIO` y `CLAVE` de `JdbcService`.
- Hibernate: `src/main/resources/hibernate.cfg.xml`.

Por defecto se conecta a `localhost:3310` con el usuario `user` y la clave `pwd`.

## Cómo ejecutarlo

1. Ejecutar el esquema de la base de datos (base vacía).
2. Ejecutar la clase `Main` desde la raíz del proyecto (lee `mascotas.json`).

## Estructura

- `records`: `MascotaRecord` y `VisitaRecord`, datos leídos del JSON.
- `models`: entidades `Mascota` y `Visita` (relación 1 a N bidireccional).
- `repositories`: consultas de Hibernate.
- `services`: `FicherosService`, `JdbcService` y `HibernateService`.
- `Main`: prueba cada historia en orden.

## Historias de usuario

| Historia | Servicio | Método |
|----------|----------|--------|
| H1 | FicherosService | `leerMascotas` |
| H2 | FicherosService | `generarAgenda` |
| H3 | JdbcService | `importarMascotas` |
| H4 | JdbcService | `registrarVisita` |
| H5 | JdbcService | `facturacionPorMascota` |
| H6 | HibernateService | `guardarMascotaConVisitas` |
| H7 | HibernateService | `buscarFichaCompleta` |
| H8 | HibernateService | `moverVisita` |
| H9 | HibernateService | `visitasCaras` |
