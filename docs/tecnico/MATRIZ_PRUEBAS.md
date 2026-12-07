# Matriz de pruebas académicas

Revisión documental M13, 2026-12-03. **No es una nueva ejecución de la GUI.**
Resultados obtenidos de la sonda M12 y contrastados con su implementación versionada
en [VerificarInterfaz.java](../../tools/ui/VerificarInterfaz.java). Todas las filas
GUI verifican el candidato **C = d9f4c79b85beed0761495eb25a9f5f4d483d750b**,
integrado en **M = 46fd63064e2fd6a9267f5d227778b7778d11d57b**. La revisión de M13
confirmó que core, UI, contrato y POM coinciden entre C y M.

Evidencia: [capturas y manifiesto](../evidencias/README.md),
[extracto verificable de resultados](../evidencias/RESULTADOS_SELECCIONADOS.txt),
[aceptación M12](../planning/ACEPTACION_GRAFICA_M12.md). PASS significa resultado
técnico registrado, no aceptación del docente, de Val ni cierre humano de M08.
Una captura ilustra un estado; las aserciones de la sonda prueban las transiciones.

## Casos mínimos y casos límite

A/B/C/D representan QA-001/QA-002/QA-003/QA-004. En el escenario CP se utilizan
transportista «Carga Prueba», mercancía «Granos», llegada 08:15 y muelle M-01.
Son datos ficticios. CP-01 a CP-04 forman una secuencia; CP-03 conserva la atención
de A efectuada en CP-02. Los identificadores X siguientes organizan evidencia
existente; no incrementan los 297 checks.

| ID | Requisito | Precondición | Operación contractual / pantalla | Esperado | Obtenido documentado | Estado | Evidencia | Commit |
|---|---|---|---|---|---|---|---|---|
| CP-01 | RF-02 | Reinicio confirmado N=3, vacía | registrarVehiculo A/B/C/D; Registro y Arreglo | Tres aceptados, D rechazado sin mutación | COLA_LLENA; FIFO A/B/C; F=FIN=0, último=2 | PASS | captura 03; check «CP-01 cuarto rechazado sin mutación» | C |
| CP-02 | RF-03/05 | CP-01 | llamarSiguiente, registrarVehiculo D; Arreglo | Liberar sólo 0 y reutilizarlo; FIFO B/C/D | F=FIN=1, último=0; físicas D/B/C; posición B estable | PASS | capturas 04 y 05; tres checks CP-02 | C |
| CP-03 | RF-03/06 | CP-02 | consultarFrente y llamarSiguiente tres veces; generarReporte | Atender B, C, D; liberar sus índices 1,2,0 | Próximos exactos QA-002/003/004; vacía; historial A/B/C/D | PASS | captura 06; checks «CP-03 próximo exacto…» y «todas libres…» | C |
| CP-04 | RF-05 | Vacía tras CP-03, N=3 | Registrar/atender tres por vuelta; cinco vueltas | FIFO sin desbordes y posiciones reutilizables | Cinco comprobaciones FIFO y cinco de índices; F=FIN=1 al finalizar cada vuelta | PASS | captura 07 muestra estado final; diez checks CP-04 | C |
| X-01 | RF-03; vacía | Cola vacía | llamarSiguiente; Turnos | COLA_VACIA, sin atención ficticia | Resultado contractual visible, historial conservado | PASS | «M11 atender vacío resultado contractual» | C |
| X-02 | Búsqueda | Cola con vehículos | buscarPorPlaca; Arreglo | Placa normalizada, índice físico, posición lógica y turno correctos | QA-004 en 0, lógica 2, turno 3; ausencia limpia resaltados | PASS | «M10 búsqueda placa índice lógica y turno», «ausencia limpia ambas vistas» | C |
| X-03 | Duplicados | Placa ya en espera y búsqueda vigente | registrarVehiculo misma placa; Registro | PLACA_DUPLICADA, conservar entrada, cola y búsqueda | Preservación comprobada; no nuevo vehículo | PASS | «duplicado conserva entrada, patio y búsqueda» | C |
| X-04 | RF-01; validación | Formulario vacío, patio lleno | registrarVehiculo; Registro | Cinco errores de campo, DATOS_INVALIDOS antes de lleno | Cinco errores visibles y datos conservados | PASS | captura 13; «cinco errores locales conservados» | C |
| X-05 | Capacidad mínima | N=1 | Registrar y atender; Arreglo | Punteros coincidentes sin confundir lleno y vacío | Tres banderas al ocupar; dos banderas al vaciar, último inexistente | PASS | captura 11; checks M10 capacidad uno / vacío contractual | C |
| X-06 | Capacidad máxima | N=20 | Registrar veinte; Arreglo | Veinte índices válidos sin solapamiento de marcadores | Veinte posiciones; cuatro resoluciones verificadas | PASS | captura 12; «M10 veinte posiciones reales…» y checks de marcadores | C |
| X-07 | RF-06; reinicio inválido | Cola e historial no vacíos | reiniciar(0), reiniciar(21); Configuración | CAPACIDAD_INVALIDA sin mutación | Ambos rechazos contractuales; entrada no entera separada como error local | PASS | checks M12 capacidad cero / superior / no entera | C |
| X-08 | RF-03; consulta | Frente ocupado y búsqueda vigente | consultarFrente; Arreglo y Turnos | Datos del próximo sin extraer ni borrar búsqueda | Snapshot preservado y datos completos | PASS | captura 09; «M10 consulta circular no muta…», «M11 consulta Turnos sin mutación…» | C |
| X-09 | RF-05; simulación | Dataset disponible | pasoLlegada/Salida/Aleatorio; Simulación | Una operación por pulsación y resultado real | Llegada única; salida registrada; aleatorio con un evento | PASS | captura 08; primeros tres checks M11 de eventos | C |
| X-10 | RF-05; agotamiento | N=20, quince llegadas consumidas | pasoLlegada y después pasoSalida | Llegada sin candidato rechazada; salida disponible | NO_ENCONTRADO, pausa por agotamiento; salida posterior permitida | PASS | captura 14; «M11 quince candidatos…», «salidas disponibles…» | C |
| X-11 | RF-05; automático | Un controlador, sesión existente | Timeline → pasoAleatorio; navegar, pausar y reanudar | Un evento por tick; ninguno al pausar, navegar o cambiar intervalo | Tick único, navegación persistente, inicio repetido sin reloj duplicado | PASS | checks M11 automático y «M12 tras treinta navegaciones sólo un tick» | C |
| X-12 | Semilla reproducible | Cola e historial existentes | reiniciarSemilla; Simulación/Configuración | Conservar patio/historial; restablecer cursor y generador | Semillas positiva, negativa y extremos long aceptados; inválida sin mutación | PASS | checks M11 reproducibilidad y M12 semilla; captura 10 como contexto | C |
| X-13 | Velocidad compartida | Simulación y Configuración existentes | Intervalos 0,25/0,5/1/2/5 s; controlador UI | Sincronización bidireccional sin paso adicional | Cinco intervalos y sentido inverso comprobados | PASS | checks M12 intervalo; «M11 cambio intervalo conserva estado sin evento» | C |
| X-14 | RF-06; cancelar | Cola/historial/búsqueda y automático activos | Abrir confirmación y cancelar | Pausa antes del diálogo; conservar datos y cursor; no reanudar | Preservación observada y Cancelar predeterminado | PASS | captura 15; checks M11/M12 diálogo y cancelación | C |
| X-15 | RF-06; reinicios | Cola, historial y bitácora existentes | reiniciar(capacidad), reiniciarSemilla, sesión completa | Patio conserva simulador; semilla conserva patio; sesión aplica 8/42 y vacía bitácora | Tres semánticas comprobadas; sesión conserva intervalo y queda pausada | PASS | checks M12 reinicio exclusivo, cursor y sesión completa | C |
| X-16 | RF-06; historial | Atender, reingresar misma placa y atender | llamarSiguiente, generarReporte; Turnos/Historial | Dos atenciones legítimas, orden e índices liberados | Sin deduplicación; recientes y KPI actualizados | PASS | «M11 reingreso y dos atenciones legítimas misma placa» | C |
| X-17 | RF-06; reporte | Historial existente | generarReporte; copiar y exportar TXT | Texto contractual exacto en UTF-8, cancelación sin efectos y error visible | Igualdad del contenido comprobada, reemplazo confirmado | PASS | checks M11 copia, exportación, cancelar, error y sobrescritura | C |
| X-18 | Interfaz §5 | Seis vistas y sesión compartida | Navegar y redimensionar | Estado coherente y acceso a controles/global | 24 combinaciones, foco y detalle completo de filas comprobados | PASS técnico | checks M12 navegación/ancho, Tab/Shift+Tab, detalle; aceptación humana pendiente | C |

## Categorías de verificación, sin sumar conteos

| Categoría | Resultado documentado | Evidencia / alcance |
|---|---|---|
| JUnit core independiente | 429 aprobadas, 0 fallos/errores/omitidas | ACEPTACION_GRAFICA_M12; suites versionadas de core |
| JUnit reactor | Las mismas 429, aprobadas | No son otras 429 pruebas distintas |
| Comprobaciones GUI | 297 PASS, 0 FAIL | resultados.txt privado; checks con controles JavaFX en Windows; 183 previos preservados + 114 M12 |
| Pantallas/resoluciones | 6 × 4 = 24 combinaciones | Cobertura incluida en la sonda; 900×620, 1120×720, 1366×768, 1920×1080 |
| CP-01 a CP-04 | Aprobados en motor y GUI | Grupos de escenarios dentro de las suites; no añadir como tests nuevos |
| Oráculo del motor | 180 000 operaciones deterministas | TESTING.md y pruebas M05: 18 escenarios × 10 000; no conteo JUnit adicional |
| Oráculo de simulación | 6 000 intentos | TESTING.md y pruebas M07: 20 escenarios × 300; no pruebas GUI |
| AST / autopruebas / Enforcer | Aprobados | 25 fuentes productivas core; seis fixtures negativos y dos positivos; aislamiento de dependencias |
| JavaDoc API pública/protegida de core | Sin advertencias con doclint y Werror; no incluía UI | M12; el ensayo -private adicional produjo 57 advertencias y falló Werror |
| CI del candidato | Windows/Linux aprobados | [Run 47180922414](https://github.com/La-Gallada/DockFlow/actions/runs/47180922414); reintento de descarga Linux, no resultado GUI |
| CI del merge | Windows/Linux aprobados, verificado en M13 | [Run 47185196613](https://github.com/La-Gallada/DockFlow/actions/runs/47185196613), commit M |
| Auditorías independientes previas | Informes históricos con alcance propio | No equivalen a M14 ni se suman a JUnit/GUI; M13 no inventa una nueva aprobación |

## Cumplimiento documental frente al enunciado

| Exigencia | Entrega M13 | Límite |
|---|---|---|
| Modelo de nodos | Modelo de celdas indexadas, sin enlaces | R-13 requiere confirmación docente |
| Pseudocódigo | Encolar, desencolar, consultar, buscar y reiniciar | Reiniciar del servicio se distingue de limpiar del motor |
| Invariantes y complejidad | Documento §§2–4, revisión contra código real | Costos del servicio no se atribuyen al motor básico |
| Documento 3–5 páginas | DOCX y PDF completos de cinco páginas, sin portada adicional | Volver a paginar después de completar nombres |
| Capturas y matriz | 15 capturas seleccionadas, manifiesto y esta matriz | Complementos separados; confirmar su admisión fuera de las cinco páginas |
| ≥12 registros ficticios | Dataset contractual de 15 | No contienen datos personales; casos límite adicionales en suites |
| Restricciones algorítmicas | Vehiculo[] manual, sin desplazamiento ni colección sustitutiva | Historial manual adicional documentado, R-12 abierto |
| Ejecutable y demostración | Implementación existente y comandos de BUILD/README | Empaquetado y defensa pertenecen a M15, no ejecutados aquí |

No se asigna calificación ni se certifica WCAG, lector de pantalla o GUI Linux.
La aceptación técnica no reemplaza revisión visual humana ni aceptación propia de E2.

## Revisión M14-HF01

Esta matriz preserva los resultados históricos C/M de M12. La nueva ejecución de
los mismos escenarios, JavaDoc de ambos módulos y foco estabilizado se registran
separadamente en [AUDITORIA_FINAL](../planning/AUDITORIA_FINAL.md). M14-AUD01 de
Claude reportó 429 JUnit, 294/297 y después 297/297 GUI, y arnés independiente
18/18 con 1 800 operaciones contrastadas y 1 510 atenciones; no sumar categorías.
El informe declaró NOT VERIFIED los DOCX/PDF, ZIP privados, enunciado y mockups
que no tenía disponibles. No atribuirle nuestras verificaciones documentales.

## Motion Edition 1.1.0 — M21

Se conservan las filas históricas anteriores y sus commits. La auditoría independiente M21-A sobre ecfab689 obtuvo 429 JUnit, 297 GUI y 595 Motion; la primera ejecución M20 falló en Tab nativo y la segunda pasó. No se presenta como estabilidad perfecta de Robot. CP-01–04 independientes pasaron en Completo, Reducido y Desactivado, sin desplazamientos físicos ni ticks duplicados.

La regresión de cierre utiliza las mismas suites y conserva todas sus aserciones. La prueba adicional VerificarCierreMotion comprueba que los avisos tienen espacio real reservado sin superposición y que el color secundario de la celda ocupada alcanza 4,5:1. Los resultados finales y hashes se incluyen en el manifiesto privado de entrega, junto con las capturas actuales de tema nocturno y laboratorio. No equivalen a aceptación humana ni certificación GUI Linux.
