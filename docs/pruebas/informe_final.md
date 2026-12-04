# Informe Final de Pruebas - BiblioUni

## 1. Resumen ejecutivo
- **Qué se probó:** Servicios, controladores, repositorios en memoria y endpoints de la API de BiblioUni.
- **Herramientas utilizadas:** JUnit, Maven (`mvn clean verify`), JaCoCo, Postman y GitHub Actions.
- **Resultados generales:** La suite local y la verificación de cobertura pasaron en `BUILD SUCCESS`, y el workflow de CI en GitHub Actions finalizó en verde.

## 2. Estadísticas de pruebas
- **Total de tests:** 18 pruebas ejecutadas
- **Tests unitarios vs. API:** Tests unitarios en JUnit (`mvn clean verify`) y pruebas de API/endpoints en la colección `Bibliouni.postman_collection.json`
- **Tasa de éxito:** 100 % de pruebas aprobadas, con `BUILD SUCCESS` en local y flujo de CI en verde en GitHub Actions

## 3. Cobertura de código (JaCoCo)
- **Resumen general:** 68 % de instrucciones cubiertas (180 de 575 omitidas) y 48 % de ramas cubiertas.
- **Por paquete:**
  - `com.bibliouni.modelo`: 100 % instrucciones
  - `com.bibliouni.servicio`: 90 % instrucciones / 75 % ramas (supera el mínimo del 60 %)
  - `com.bibliouni.controlador`: 83 % instrucciones / 52 % ramas
  - `com.bibliouni`: 37 % instrucciones
  - `com.bibliouni.repositorio`: 0 % instrucciones
- **Evidencia:** ![Reporte de cobertura JaCoCo](jacobo-cobertura.png)

## 4. Defectos encontrados
Registra al menos **3 defectos reales** detectados durante las pruebas:

| ID | Descripción | Severidad | Estado |
| :--- | :--- | :--- | :--- |
| DEF-01 | Fallo en prueba al validar regla de negocio en PrestamoService (ajustado tras revisión) | Alta | Corregido |
| DEF-02 | Respuesta o validación inesperada al probar endpoint de la API en controlador/Postman | Media | Corregido |
| DEF-03 | Cobertura de ramas o casos borde pendientes de ampliar en controladores y repositorios | Baja | Pendiente |

## 5. Resultados de Postman
- **Pruebas de contrato / API:** Se ejecutó la colección de BiblioUni en el Collection Runner validando los endpoints de materiales y préstamos, códigos de estado HTTP esperados y respuestas JSON.
- **Evidencia:** ![Resultados Postman Runner](postman-runner.png)

## 6. Lecciones aprendidas
- **Qué funcionó bien:** Automatizar `mvn clean verify` con JaCoCo y GitHub Actions permitió detectar fallos rápido y validar la cobertura mínima antes de integrar.
- **Qué mejoraríamos en un proyecto futuro:** Aumentar la cobertura de pruebas unitarias y de integración en controladores y repositorios desde las primeras iteraciones.
