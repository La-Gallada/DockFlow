# M07 — Brief de simulación, consola y pruebas integrales

M07 implementado para revisión. Se verificaron M06 integrado y autorización
explícita del director. Fuente vinculante: contrato v1.0 §7 y roadmap.

## Alcance autorizado

Implementar SimuladorPatioDeterminista en servicio, conforme a SimuladorPatio,
sin modificar el contrato congelado. Consumir exclusivamente
DatosDemostracion.crearSolicitudes() de M06 y PatioLogisticoService; no acceder al
motor ni duplicar datos. Construcción, semilla y ciclo de vida exactamente como
el contrato. Crear/adaptar ConsolaDemo para la demostración integral sin UI.

- pasoLlegada consume el candidato intentado incluso si es rechazado por lleno
  o duplicado: simulación logística de llegada rechazada, no pérdida accidental.
- Llegada agotada: NO_ENCONTRADO, candidato null; restantes llegadas conservan
  candidato disponible en EventoSimulacion. Salida nunca tiene candidato.
- pasoSalida delega llamarSiguiente; vacío no modifica patio.
- pasoAleatorio usa Random.nextBoolean, true llegada, false salida; una decisión
  por paso, misma semilla y mismas intervenciones producen la misma secuencia.
- reiniciarSemilla reinicia PRNG y cursor; no reinicia patio. reiniciar patio no
  cambia cursor/PRNG. Distinguir atomicidad del patio de avance del simulador.
- No bucles automáticos, hilos ni Timeline en backend; E2 controla llamadas.
- Agotamiento, parada y reinicios seguirán literalmente el contrato aprobado;
  no redefinirlos para acomodar la implementación.

## Pruebas y aceptación

Conservar las401 ejecuciones M06. Añadir SimuladorPatioTest y
EscenariosIntegralesTest con aserciones reales: semilla reproducible, cursor,
rechazos, candidato visible, agotamiento, salida vacía, reinicios independientes,
DTO y snapshots profundos. AUD-07 obligatorio: cargar8 registros, luego8 llegadas
rechazadas por duplicado, candidatos visibles y patio sin cambios. Probar carga
masiva intercalada con simulación, sin introducir cursores en el servicio.

Ejecutar core y reactor clean verify, AST/self-test, Enforcer, dependencia sin
JavaFX, consola completa, clon independiente y CI Windows/Linux. Registrar pruebas
y operaciones separadamente, etiquetas intactas y privacidad. Actualizar evidencias,
matriz, riesgos y estado. Publicar sólo rama autorizada y PR; no fusionar sin aprobación.

## Límites

No UI, FXML, CSS, controladores, bases de datos ni cambios del motor/servicio fuera
de defectos autorizados. R-12 y créditos siguen pendientes. M08 realiza el traspaso
formal: no declarar BACKEND READY ni aceptación E2 desde este brief.

Resultados reales en M07_EVIDENCIAS.md. No se inicia M08.
