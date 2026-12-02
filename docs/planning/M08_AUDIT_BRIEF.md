# M08 — Brief de auditoría y traspaso (no iniciado)

Preparación documental únicamente. Requiere M07 integrado y autorización explícita
del director. Fuente: ROADMAP v2.0 M08 y contrato congelado v1.0. No se autoriza
crear backend-v1.0 ni ejecutar el traspaso mediante la presencia de este documento.

## Auditoría futura

1. Verificar HEAD/base/CI de M07, aprobación real y merge; etiquetas históricas intactas.
2. Ejecutar verify con wrapper/JDK21 desde clon limpio; registrar cachés y versiones.
3. Verificar cero JavaFX en core, árbol de dependencias, Enforcer, AST y autopruebas.
4. Contrastar ocho operaciones y cuatro pasos/reinicio del simulador contra contrato.
5. Ejecutar todas las429 pruebas actuales y las nuevas justificadas; mantener
   CP-01..04, oráculo180000 y escenarios de simulación sin inflar conteos JUnit.
6. Verificar cada CodigoResultado, atomicidad profunda, Unicode, historial/reporte,
   quince datos reales ficticios, AUD-07, cursor, semilla y reinicios independientes.
7. Ejecutar ConsolaDemo completa, revisar JavaDoc API y complejidad real.
8. Revisar ausencia de colecciones prohibidas como motor y privacidad de artefactos.
9. Redactar notas de versión, limitaciones y docs/planning/TRASPASO_BACKEND.md.
10. E2 conecta una vista mínima a obtenerEstado/registrarVehiculo en su rama y
    aprueba explícitamente el traspaso. No inventar identidad, ejecución o aceptación.

Sólo después de satisfacer todos los criterios y obtener autorización se podrá
publicar backend-v1.0. Arranque UI se verifica con instalación de core y comando
independiente de UI según BUILD, sin usar -am en javafx:run. Si no existe clase
executable, registrar bloqueo/NOT RUN; compilar infraestructura no prueba GUI.

## Evidencias y pendientes

Usar M05/M06/M07_EVIDENCIAS, contrato y trazabilidad M04-HF01. Distinguir pruebas
versionadas del arnés externo de Claude. R-12 aceptación docente, R-13 modelo de
celdas, créditos nominales y DT-33 administrativos no se cierran automáticamente.
No diseñar UI de producción ni modificar contrato/etiquetas durante esta preparación.
