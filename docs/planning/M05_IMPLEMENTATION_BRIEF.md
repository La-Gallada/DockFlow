# M05 — Brief de consolidación algorítmica (ejecución autorizada)

Estado: ejecutado según autorización definitiva del director y [contrato v1.0](../CONTRATO_INTEGRACION.md).
Precondiciones satisfechas: M04 cerrado, decisiones aprobadas, DTO/interfaces
materializados y autorización expresa del director para iniciar M05. Resultados en M05_EVIDENCIAS.md.

## Alcance y secuencia

1. Verificar main limpio y remoto, PR M04 integrado y contrato aprobado; si el
   contrato cambia, reconciliar este brief antes de implementar. No suponer aprobación.
2. Crear rama backend/m05-consolidacion-algoritmica desde main actualizado.
3. Leer ROADMAP v2.0, contrato aprobado, decisiones y matriz; ejecutar suite base.
4. Mantener Vehiculo y las operaciones encolar/desencolar/consultar/llena/vacía.
   No modificar FIFO ni política de duplicados del servicio en este milestone.
5. Documentar invariantes I1..I6 según §5 contractual y FIN=siguiente inserción,
   incluso ocupado cuando llena. Mantener null al consultar/desencolar vacía y
   IllegalArgumentException al encolar null o construir capacidad≤0.
6. Agregar búsqueda FIFO manual `public int buscarPorPlaca(String placa)` en
   ColaCircularVehiculos: recibe placa ya normalizada, compara placa exacta, devuelve
   índice físico o -1. null/vacía devuelve -1; no valida formatos ni normaliza.
   No usa equals de Vehiculo para buscar ni colecciones auxiliares.
7. Agregar `public int getIndiceUltimo()` y
   `public int obtenerPosicionLogica(int indiceFisico)`: último según §5; posición
   -1 si índice fuera de rango o celda libre, si ocupada `(i-frente+c)%c`.
8. Agregar `boolean invariantesValidas()` con visibilidad de paquete, sin mutación:
   contador/rangos, fórmula modular, ocupación/nulls, longitudes y coherencia FIFO.
   Su coste O(c) y uso de prueba no se añade a cada operación O(1) de producción.

El límite 20 es del servicio/UI. El motor acepta toda capacidad positiva que pueda
asignarse, sin introducir el límite visual. No redefinir convenciones originales
de fin ni resetear índices al vaciar si la fórmula ya se cumple.

## Pruebas y aceptación

| Validación futura | Resultado exigido |
|---|---|
| Seis pruebas M03 | PASS sin alterar expectativas |
| CP-01..04 y c=1 | FIFO, rechazo lleno, reutilización y todas las etiquetas calculadas |
| Capacidad 0/negativa y null | Excepción esperada del motor, sin mutación |
| Vacía, búsqueda existente/ausente | null y -1 según operación; buscar en orden FIFO |
| Múltiples vueltas | Semilla fija; comparar con oráculo manual de arreglo, no usar colección prohibida como motor |
| Invariantes tras cada operación | Frente/fin/cantidad/rangos; todas las celdas libres null |
| Posición e índice último | Casos libres, fuera de rango, lleno, vacío y wrap-around |
| Complejidad | Inspección: encolar/desencolar O(1), búsqueda O(n), snapshots O(c)/O(n) |
| Independencia y preservación | Sin JavaFX, sin cambio a Vehiculo, original-import intacta |

Comandos: `./mvnw -B -ntp -pl dockflow-core clean verify` y
`./mvnw -B -ntp clean verify` (Windows: mvnw.cmd). CI Windows/Linux, clon limpio
cuando sea posible; resultados reales PASS/FAIL/BLOCKED/NOT RUN. No declarar
probado un caso por el mero BUILD SUCCESS.

Commits separados para documentación de invariantes, métodos de consulta y tests.
Actualizar estado/matriz/riesgos; auditar privacidad, publicar sólo rama autorizada,
crear PR sin fusionarlo. Sin M06, servicio definitivo, simulador, GUI ni releases.

## Límites pendientes del candidato

Las firmas auxiliares de este brief también son propuestas sujetas a auditoría;
no congelarlas antes de resolver M04. Si el director o ambos estudiantes cambian
el contrato, registrar la decisión y ajustar el brief, nunca inferir una aprobación.

## AUD-12 — control estático pendiente de M05

Ampliar CI a las fuentes productivas relevantes de dockflow-core/src/main. Detectar
imports explícitos, comodines y referencias calificadas a colecciones prohibidas,
revisar usos reales y evitar falsos positivos en comentarios. Combinar análisis
estático, CI y revisión manual; una expresión regular no demuestra ausencia absoluta.
Prueba negativa local con fuente temporal de import explícito, comodín y uso
calificado; el control debe detectar el uso prohibido sin incorporar esas fuentes.
No ampliar el workflow durante M04-HF01. No cambiar algoritmos para este control.
