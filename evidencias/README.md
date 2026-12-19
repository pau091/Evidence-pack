# Guía de capturas — AI Fluency Level 4 Evidence Pack

Formato de nombre: `NN-MM-descripcion.png` (NN = interacción, MM = orden).
Captura de pantalla en Windows: `Win + Shift + S`. Si una respuesta es larga, toma varias capturas en orden (`-a`, `-b`, `-c`).
Logs de consola: guárdalos como texto en `logs/` además de la captura (el PDF pide salida **sin editar**).

Regla de oro: **haz commit del código de la IA ANTES de editarlo**, y otro commit después de tus correcciones.
Así `git log` / `git diff` es tu evidencia de "Refinement" (antes/después).

---

## 00-setup — Entorno ✅
- [x] `00-01-versiones.png` — terminal con `java -version` y `mvn -v`
- [x] `00-02-pom-y-build.png` — dependencias del pom + `mvn clean compile` con BUILD SUCCESS
- [x] `logs/00-setup-compile.txt`
- Nota: el pom muestra un aviso (soporte OSS de Spring Boot 3.5.x terminó el 2026-06-30). Se mantiene porque el ejercicio pide Boot 3 → anotarlo en el decision log.

## 01-requisitos-diseno — Interacción 1 ✅
- [x] `01-01-prompt.md` — texto del prompt 1
- [x] `01-02-respuesta-01..10.png` — análisis de requisitos, edge cases, diseño por capas, tradeoffs
- [x] `01-03-mis-decisiones.md` — mis respuestas a las 5 preguntas abiertas
- [x] `01-04-decisiones-aceptadas-01..04.png` — respuesta de la IA confirmando decisiones (incluye que rechacé su recomendación sobre campos desconocidos)

## 02-evaluacion-critica — Interacción 2
- [x] `02-01-prompt.md`
- [x] `02-02-critica-01..11.png` — revisión crítica (incluye tabla de correcciones C1–C7 al primer diseño)
- [ ] `02-02-critica-12.png` — falta: las 3 preguntas finales ("Decisions I need you to confirm…") — DTO vs entidad, riesgos de ID/status/timestamp del cliente, enum inválido, casos de prueba
- [ ] `02-03-correcciones.png` — donde tú corriges o rechazas algo de la IA (muy valioso para "Judgment")
- [ ] `02-04-decisiones-finales.md` — campos cliente vs servidor

## 03-implementacion — Interacción 3
- [ ] `03-01-prompt.png`
- [ ] `03-02-codigo-generado-a.png`… — archivos generados + explicación + supuestos
- [ ] `03-03-commit-ia.png` — `git log` mostrando el commit "código generado por IA (sin editar)"
- [ ] `03-04-mis-ediciones.png` — `git diff` con tus cambios y la razón de cada uno
- [ ] `03-05-compile.png` + `logs/03-compile.txt` — `mvn clean compile`
- [ ] `03-06-prueba-manual.png` (opcional) — `curl`/Postman a `POST /api/tasks` con 201 y 400

## 04-tests-refinamiento — Interacción 4
- [ ] `04-01-prompt.png`
- [ ] `04-02-tests-generados-a.png`… — tests y qué verifica cada uno
- [ ] `04-03-mvn-test-1.png` + `logs/04-test-run-1.txt` — primera ejecución REAL (aunque falle)
- [ ] `04-04-fallo-y-analisis.png` — si algo falla: le pegas la salida a la IA y su análisis
- [ ] `04-05-fix-diff.png` — el cambio aplicado
- [ ] `04-06-mvn-test-final.png` + `logs/04-test-run-final.txt` — re-ejecución final

Comando para guardar log sin editar:
`mvn clean test 2>&1 | Tee-Object -FilePath logs\04-test-run-1.txt`

## 05-checklist-reutilizable — Interacción 5
- [ ] `05-01-prompt.png`
- [ ] `05-02-checklist-a.png`…
- [ ] `05-03-revision-humana.md` — confirma que el checklist NO autoriza a la IA a hacer merge, deploy, tocar secretos ni producción

## 06-cierre
- [ ] `06-01-tabla-validacion.md` — tabla de la sección 5 del PDF con resultados reales
- [ ] `06-02-git-log.png` — `git log --oneline` con todo el historial
- [ ] `06-03-nota-valor.md` — valor obtenido, solo con hechos (sin métricas inventadas)
