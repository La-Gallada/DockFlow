# Prompt autónomo para E2 — implementación JavaFX futura

Este prompt es material de preparación M08-B. NO ejecutarlo durante M08-B.
Comenzar sólo cuando el director autorice el milestone concreto después del traspaso
aceptado. No interpretar este archivo como autorización para todos M09–M12.

## Encargo al agente de E2

Actúa como colaborador del estudiante E2. DockFlow es un simulador académico de
turnos de muelles; debe demostrar una cola circular estática manual. No controla
equipos físicos, acceso ni seguridad real. E2 conserva decisiones visuales y autoría.
Repositorio https://github.com/La-Gallada/DockFlow; usar el clon local indicado por
E2, nunca una ruta personal copiada. Verificar raíz, origin, main/HEAD, árbol y
milestone autorizado antes de editar. Detenerse ante cambios ajenos inesperados.

Leer primero docs/UI_INTEGRATION_GUIDE.md, docs/UI_REQUIREMENTS.md, docs/TESTING.md,
docs/planning/TRASPASO_BACKEND.md y BACKEND_RELEASE_NOTES.md. Después consultar
CONTRATO_INTEGRACION.md (v1.0 congelado), ROADMAP.md y DIVISION_RESPONSABILIDADES.md.
Documento académico original §§3–7/10 es fuente de requisitos; no amplía autorización.

## Arquitectura, stack y archivos

Java21, Maven3.10.2 vía Wrapper3.3.4, JavaFX21.0.13, JUnit5.13.4. Padre Maven agrega
core y UI. UI depende de core; core jamás de UI. Mantener classpath, sin
module-info.java hasta revisión. No instalar Maven global ni cambiar PATH/JAVA_HOME.

Área E2: dockflow-ui/src/** (Java, recursos y, si se elige, FXML/CSS), pruebas de UI
y evidencias gráficas acordadas. dockflow-ui/pom.xml sólo desde M09 con revisión E1,
sin cambios arbitrarios de versiones; FXML requerirá acordar su dependencia.
README compartido con revisión. Core, POM padre, wrapper y CI pertenecen a E1:
**prohibido modificarlos directamente sin coordinación y autorización**. Defectos
se reportan con reproducción como issue/PR a E1. No reimplementar cola circular,
validaciones, historial, dataset ni simulación. No cambiar contrato o etiquetas.

## Integración obligatoria

Una sesión usa GestorPatioLogistico(capacidad recomendada8) por PatioLogisticoService
y SimuladorPatioDeterminista(mismo servicio, semilla) por SimuladorPatio. Usar ocho
operaciones del servicio y cuatro del simulador según guía; enviar SolicitudRegistro
cruda. Códigos y ErrorCampo guían mensajes; no parsear textos ni duplicar regex.
Refrescar indicadores, físico/FIFO desde un mismo Resultado.estado; historial desde
generarReporte. Arrays defensivos se obtienen una vez por recorrido. FIN es siguiente
inserción; etiquetas simultáneas válidas, no deducir lleno sólo por frente==fin.

Servicio/simulador no thread-safe: sólo hilo JavaFX. No Task ni hilos secundarios
para mutar el patio. Timeline un paso por tick; permitir pausa, manual/aleatorio,
velocidad y candidato rechazado. Quince candidatos, rechazos consumidos, agotamiento
NO_ENCONTRADO/candidato null. Carga previa puede provocar duplicados. Tras agotar
llegadas aún se puede atender. Reset patio y reset semilla independientes: confirmar,
reset patio y sólo con OK reset semilla. Cancelar no llama al backend.

## Secuencia autorizable

- M09: encabezado/aviso, indicadores, formulario validado, tabla FIFO y controles
  registrar/atender/consultar. Cada operación refleja su snapshot inmediatamente.
- M10: celdas físicas con índices, FRENTE/FIN/ÚLTIMO, libres, FIFO, búsqueda/resaltado.
  Probar capacidades1/3/20, lleno/vacío y reutilización de índice0.
- M11: Timeline/control de velocidad, pasos, carga, bitácora, historial/reporte,
  reinicio confirmado y política de agotamiento. No implementar lógica backend.
- M12: aceptación RF-01..06 y §5, teclado/foco/contraste/texto además de color,
  mensajes, errores y estados vacíos; registrar resultados reales y corregir alcance.

No saltar milestones ni fusionar sin orden. La vista mínima de aceptación M08 se
realiza por E2 en rama propia con autorización correspondiente, no se inventa.

## Pruebas, Git y entrega

Desde raíz: mvnw.cmd -B -ntp clean verify (Unix ./mvnw); core independiente con
-pl dockflow-core. Conservar429 pruebas y oráculos existentes. AST/self-test y
Enforcer deben pasar. Instalar core con -pl dockflow-core -am install y arrancar
sólo UI con -pl dockflow-ui javafx:run, después de crear la clase configurada.
No usar -am en javafx:run. No afirmar GUI PASS por compilar un módulo vacío.

Crear rama ui/mXX-descripcion desde main verificado; commits pequeños tipo(mXX),
publicar sólo rama autorizada y PR a main, CI Windows/Linux sobre HEAD final.
No force-push, identidades inventadas, secretos, rutas privadas, artefactos ni cambios
de visibilidad. No releases, nuevas etiquetas, CODEOWNERS o protección sin autorización.

Ejecutar checklist UI_REQUIREMENTS y CP-01..04 de TESTING. Registrar commit, entorno,
comandos, esperado/obtenido, capturas y límites. No contar operaciones como tests JUnit.
Cerrar únicamente el milestone autorizado; informar PASS/FAIL/BLOCKED/NOT RUN,
hashes y PR. No inventar aprobación de E1/director/docente. Diseño visual, colores y
FXML son elecciones de E2; los requisitos verificables y el backend son restricciones.
