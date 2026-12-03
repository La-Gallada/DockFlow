# Brief para auditoría independiente M14

Preparado durante M12; **M14 no ejecutado**. Destinatario futuro: supervisión
independiente con Claude Opus. No confiar exclusivamente en informes anteriores.

## Candidato y fuentes

Obtener el HEAD final del PR de `ui/astra-m12-configuracion-aceptacion` y comprobar
que coincide con el manifiesto privado de evidencias. Base M11 integrada:
`9f42b9c1354ffaa2a8258af653fd6a160630e86b`. Comparar también con la rama original
de Val, sin alterarla. Leer contrato v1.0, UI_INTEGRATION_GUIDE, UI_REQUIREMENTS,
TESTING, ARCHITECTURE, diseño/manifiesto y ACEPTACION_GRAFICA_M12.
Solicitar al director el documento académico original, UI-AUD01, V07 y ZIP privado;
no publicar sus rutas personales ni incorporarlos automáticamente a GitHub.

## Reproducción independiente

1. Registrar status, branch, HEAD, refs remotas, tags y diff respecto a la base.
2. Con JDK 21, ejecutar wrapper Maven: core independiente `-f dockflow-core/pom.xml clean verify`
   y reactor `clean verify`. Revisar Enforcer y reportes JUnit, no sólo el exit code.
3. Ejecutar control AST y autopruebas según TESTING. Revisar que core, contrato y
   POM no cambien y que las colecciones UI sean exclusivamente de presentación.
4. Generar JavaDoc API con `-Xdoclint:all -Werror`; indicar visibilidad. M12 aprobó
   API pública/protegida de core, no de UI; el ensayo adicional `-private` reportó 57 advertencias.
5. Ejecutar ConsolaDemo. Instalar core con Maven y arrancar UI con javafx:run.
6. En Windows ejecutar `tools/ui/verificar_interfaz.ps1 -EvidenceDirectory <directorio-privado> -JavaHome <JDK21>`.
   Comparar las 297 comprobaciones actuales (183 previas + 114 M12), sin quitar
   condiciones para lograr PASS. JUnit esperado 429; contabilizar GUI aparte.
7. Revisar manualmente seis vistas × cuatro resoluciones, Tab/Shift+Tab, activación
   de controles, foco, contraste, tablas largas, scroll y confirmaciones.
8. Verificar GitHub Actions Windows/Linux sobre el HEAD exacto. No equiparar CI
   Linux con certificación de GUI Linux.

## Revisión de código focalizada

- DockFlowApplication/AppShell: única sesión, seis rutas persistentes, resultado
  global, borradores conservados, actualización común y cierre del Timeline.
- ControlCapacidad/VistaConfiguracion: sincronización aplicada vs borrador;
  reiniciar(int) único punto destructivo; cancelar conserva búsqueda y simulador.
- ControladorSimulacion/ControlVelocidad: un Timeline final, un paso por tick,
  cinco intervalos, cambios bidireccionales sin ticks adicionales ni listeners
  creados al navegar; pausa antes de diálogos y reanudación exclusivamente explícita.
- ControlSemilla: long MIN/MAX/negativos, conversión local, no códigos inventados,
  conservar patio/historial/bitácora. Reinicio completo primero servicio y después
  semilla sólo si OK. Bitácora últimos 200 eventos observados, no fuente del motor.
- VistaArregloCircular: capacidad 1/3/8/20, índices estables, FIN siguiente inserción,
  punteros coincidentes y separación física/FIFO. Búsqueda invalidada sólo por
  mutación efectiva; selección independiente.
- VistaTurnosAtencion/VistaHistorialReporte: datos contractuales, reingresos no
  deduplicados, reporte exacto, clipboard real y exportación UTF-8 con cancelación,
  errores y confirmación de reemplazo; no métricas inventadas.
- ComponentesOperacion/TablaFifo: detalle completo de fila seleccionada, orden
  contractual y ausencia de desbordamiento global en ventana pequeña.
- DialogosUI: cancelar predeterminado, efectos explícitos, pausa previa,
  ningún interruptor para omitir confirmación.
- Branding: siete PNG y un ICO empaquetados, Stage.getIcons classpath, SHA-256 del
  manifiesto, transparencia/proporciones. M15 deberá verificar jpackage; no existe
  aún entrega nativa certificada.

## Evidencia mínima y criterios de auditoría

Repetir CP-01..04 desde controles reales. Probar capacidad 20 llena, capacidad 1,
agotamiento y salidas posteriores, duplicados, inicio/pausa/reanudación, navegación
en automático, cierre activo, independencia de reinicios y cancelaciones.
Repetir textos largos, historial con placa reingresada, copia/exportación exactas,
bitácora extensa y foco. Comparar los seis mockups sin exigir datos ficticios.

Cada hallazgo debe incluir severidad, archivo/línea, reproducción, esperado,
obtenido, captura/log y relación contractual o académica. Distinguir defecto,
requisito pendiente, mejora opcional y asunto administrativo. No certificar WCAG,
lector de pantalla, GUI Linux o aprobación docente sin pruebas propias.

R-12/R-13 y aceptación humana de M08 siguen pendientes. Confirmar créditos con el
director; no inventar nombres ni aprobación de Val. Esta auditoría no autoriza
merge, etiquetas ni inicio de otros milestones por sí sola.

Revisar también los refinamientos del director: ilustraciones completas sin clips,
foco punteado distinto de selección, EncabezadoTabla compartido y textura cover
con overlay. Repetir 24 encuadres y comprobar hashes/contraste del adjunto sin pérdida.

## M14-HF01 — actualización posterior a la auditoría

M14-AUD01 fue suministrada íntegramente por el director. Este brief se conserva
como instrucción histórica de M12, no como afirmación de que la auditoría siga
pendiente. Su alcance real, limitaciones y correcciones constan en
[AUDITORIA_FINAL](AUDITORIA_FINAL.md). No se atribuye a Claude verificación de los
adjuntos privados que su informe declaró NOT VERIFIED.
