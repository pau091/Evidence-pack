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

## 02-evaluacion-critica — Interacción 2 ✅
- [x] `02-01-prompt.md`
- [x] `02-02-critica-01..12.png` — revisión crítica: correcciones C1–C7 al primer diseño, DTO vs entidad, riesgos, enum inválido, casos de prueba, 3 preguntas
- [x] `02-03-mis-decisiones.md` — mis decisiones: C1–C7 condicionadas, NBSP, milisegundos
- [x] `02-04-decisiones-aceptadas-01..06.png` — resumen C1–C7, decision record D1–D3, baseline consolidado

## 03-implementacion — Interacción 3 ✅
- [x] `03-01-prompt.md`
- [x] `03-02-codigo-generado-01..06.png` — archivos generados + explicación + supuestos + hallazgo enum numérico
- [x] `03-05-compile.png` + `logs/03-compile.txt` — BUILD SUCCESS, 10 archivos (código IA sin editar)
- [x] `03-03-commit-ia.png` — `git log` mostrando el commit 554dcb7 "Código generado por IA (sin editar)"
- [x] `03-04-mis-ediciones-01.png` — edición de ClockConfig en el editor
- [x] `logs/03-mis-ediciones.diff` — diff exacto del commit e718559 (solo src/)
- [x] `03-04-mis-ediciones-02.png` — `git --no-pager show e718559 -- src` (diff limpio de mis cambios)
- [x] `03-06-compile-tras-ediciones.png` + `logs/03-compile-2.txt` — BUILD SUCCESS tras mis cambios
- [ ] `03-07-prueba-manual.png` (opcional) — `curl`/Postman a `POST /api/tasks` con 201 y 400

## 04-tests-refinamiento — Interacción 4 ✅
- [x] `04-01-prompt.md`
- [x] `04-02-tests-generados-01..11.png` — respuesta de la IA con los tests (commit 4d8f398 sin editar)
- [x] `logs/04-test-run-1.txt` — primera ejecución: 31 tests, 0 fallos (+ warning de Mockito)
- [x] `04-03-mvn-test-1.png` — resumen "Tests run: 31, Failures: 0" de la primera ejecución
- [x] `04-04-analisis-salida-01..07.png` — mi mensaje con la salida pegada + análisis de la IA (stack trace esperado, warning Mockito, propuesta M1/M2)
- [x] `04-05-fallo-m2.png` — prueba M2: revertí a mano mi corrección (fromCurrentRequest) → 1 fallo real en `location_ignoresQueryParameters` (Location = ...?x=1)
- [x] `04-06-mvn-test-final.png` + `logs/04-test-run-final.txt` — restauré fromCurrentRequestUri → 31/31 BUILD SUCCESS
- Nota: el log de texto del fallo M2 se sobrescribió con la corrida final (mismo nombre de archivo). La salida completa del fallo quedó en la captura 04-05 y en el chat (`04-07-analisis-m2-XX.png`).
- [x] `04-07-analisis-m2-01..04.png` — análisis de la IA del fallo M2
- **Decisión (Mockito):** el warning "Mockito is currently self-attaching…" se deja **documentado como advertencia conocida**, sin cambiar el `pom.xml`. No afecta los resultados (31/31 pasan); solo importará al migrar a un JDK futuro que bloquee la carga dinámica de agentes. Solución si se necesita: registrar Mockito como `-javaagent` en la configuración de Surefire (doc oficial de Mockito), sin dependencias nuevas.
- **Lecciones de proceso:** usar un nombre de log distinto por ejecución; usar `mvn clean test` en corridas de evidencia.

Comando para guardar log sin editar:
`mvn clean test 2>&1 | Tee-Object -FilePath logs\04-test-run-1.txt`

## 05-checklist-reutilizable — Interacción 5 ✅
- [x] `05-01-prompt.md`
- [x] `05-02-checklist-01..09.png` — respuesta de la IA con el checklist
- [x] `05-03-checklist-spring-boot-endpoints.md` — el checklist como archivo reutilizable
- [x] `05-04-revision-humana.md` — MI revisión: confirmo que el checklist NO autoriza a la IA a hacer merge, deploy, tocar secretos ni producción

## 06-cierre ✅
- [x] `06-01-validation-table.md` — tabla de la sección 5 del PDF con resultados reales (borrador IA → revisar)
- [x] `06-02-decision-log.md` — todas mis decisiones, riesgos conocidos (borrador IA → revisar)
- [x] `06-03-value-note.md` — valor obtenido, solo hechos (borrador IA → revisar)
- [x] `logs/06-git-log.txt` — historial de commits
- [x] `06-04-git-log.png` — captura de `git log --oneline`
