# M06 — Servicios, validaciones y dataset: evidencia

Fecha: 2026-12-02. Contrato v1.0 vinculante e intacto. M07 no iniciado.

## Cierre M05 y punto de partida

PR #5 verificado abierto y fusionable, HEAD `2b4ee620749e8f12cbe6be150b699a5f8ac7e994`,
base `14b199097336bf0708d95f79d8485b7d1e61c562`, CI46965916485 PASS Windows/Linux,
árbol limpio y etiquetas intactas. Integrado mediante merge commit
`b912194051ebb002a77ea6c47594625ea0b830ae`; GitHub confirma MERGED, main local y
origin/main sincronizados. M05 cerrado. Rama M06 creada desde ese merge:
`backend/m06-servicios-validaciones-dataset`.

## Implementación y cobertura contractual

GestorPatioLogistico implementa las ocho operaciones de PatioLogisticoService.
Constructor int1..20; configuración inválida lanza IllegalArgumentException.
ValidadorVehiculo e HistorialAtenciones son auxiliares internos de paquete;
no hay una nueva capa pública, singleton ni dependencia JavaFX.

| Operación | Resultado y evidencia | Estado |
|---|---|---|
| registrarVehiculo | Datos inválidos antes de duplicado antes de lleno; reingreso permitido | PASS |
| llamarSiguiente | FIFO, índice físico liberado, orden histórico base1 | PASS |
| consultarFrente | OK/vehículo o COLA_VACIA, sin mutación | PASS |
| buscarPorPlaca | Validación contractual; búsqueda M05; índices físico/lógico | PASS |
| reiniciar | Capacidad inválida atómica; válida prepara cola/historial nuevos; Void/null | PASS |
| cargarDatosDemostracion | Selección sin mutar; OK/k, COLA_LLENA o PLACA_DUPLICADA | PASS |
| obtenerEstado | Snapshot completo con I1–I11, sin historial completo | PASS |
| generarReporte | Registros y texto exacto, escapes, LF, sin reloj | PASS |

Campos: null → obligatorio; entrada cruda con controles ISO, FORMAT o sustitutos
UTF-16 aislados → caracteres inválidos; isBlank o sólo isWhitespace/isSpaceChar →
obligatorio; trim; límites; formato. Un error por campo en orden CampoVehiculo.
NBSP solo es obligatorio, interno en texto se conserva; pares sustitutos válidos
se admiten en campos textuales. Placa/muelle requieren ASCII antes de Locale.ROOT.
Hora exactamente HH:mm, con límites 23:59. Mensajes literales del contrato §4.1.
Solicitud null produce DATOS_INVALIDOS con errores vacíos. No se cambia Vehiculo.

La precedencia se prueba incluso con cola llena, duplicado e historial no vacío.
Comparación profunda antes/después de rechazos y consultas: todos los escalares,
banderas, celdas, FIFO, cinco campos de Vehiculo, registros y texto del reporte.
No se usa equals por placa ni equals de records con arrays como igualdad profunda.
Atomicidad de negocio; no se promete recuperación ante errores de la JVM.

Historial RegistroAtencion[] manual: capacidad16, duplica16→32→64→128; prueba65
atenciones con reingreso de la misma placa y datos distintos. No determina FIFO.
Reporte vacío válido; escapes de barra vertical y barra invertida, acentos y LF.
R-12 continúa pendiente de aceptación docente.

DatosDemostracion.crearSolicitudes() es la única fuente productiva, con las quince
filas exactas DF-001..DF-015 del contrato; arreglo nuevo cada vez, placas únicas,
ficticias, orden fijo. Tests comparan cinco campos de todas las filas y las registran
con el validador real. Carga comienza desde fila0 cada vez, omite espera actual,
selecciona contra n0 sin mutación, luego inserta k. No toca historial ni usa cursor.
Cubre carga repetida, parcial, llena, todos duplicados con espacio y reingreso.

API heredada retirada por completo; reflexión verifica exactamente las ocho
operaciones públicas propias, sin ResultadoOperacion ni sobrecarga ambigua.
Ambas consolas usan SolicitudRegistro/Resultado/EstadoPatio y dataset compartido;
EOF en menú y formularios se maneja sin excepción. La consola no sustituye la UI.

## Complejidad por inspección

c=capacidad, n=ocupación, h=atenciones, L=longitud de entrada cruda,
d=filas del dataset, ell=longitud por registro, n0=ocupación inicial, k=incorporados.
Los campos almacenados son acotados; no se considera O(1) la validación cruda.

| Operación | Tiempo | Espacio adicional |
|---|---|---|
| Registro / búsqueda | O(L+n+c), con snapshot | O(L+c) |
| Consulta / estado | O(c) | O(c) |
| Atención | O(c) amortizado; expansión individual O(h+c) | O(c), O(h+c) al crecer |
| Agregar historial | O(1) amortizado; expansión O(h) | Historial total O(h) |
| Reporte | O(h), con campos acotados | O(h) |
| Reinicio válido / inválido | O(c nueva) / O(c actual) | O(c nueva) / O(c actual) |
| Carga | O(d·ell+d·n0+d+k+c) | O(d+c) |

Carga: crear dataset/arreglo seleccionado O(d), validar hasta d filas O(d·ell),
buscar contra la cola inicial sin cambios O(d·n0), insertar k O(k) y un estado O(c).
No se construyen snapshots por candidato. El motor se conserva byte a byte respecto
a M05; encolar/desencolar siguen O(1), sin chequeos exhaustivos adicionales.

## Pruebas versionadas

| Suite | Ejecuciones | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| Siete suites previas M03–M05 | 200 | 0 | 0 | 0 |
| ValidadorVehiculoTest | 155 | 0 | 0 | 0 |
| PatioLogisticoServiceTest | 26 | 0 | 0 | 0 |
| HistorialAtencionesTest | 3 | 0 | 0 | 0 |
| DatosDemostracionTest | 9 | 0 | 0 | 0 |
| ConsolasContractualesTest | 8 | 0 | 0 | 0 |
| Total por ejecución de Maven | 401 | 0 | 0 | 0 |

EvidenciaServicio es un auxiliar de aserciones profundas, no otra suite.
Se conservan las200 ejecuciones anteriores, incluidas las seis originales.
Oráculo M05:180000 operaciones/suite,18 escenarios, capacidades1/2/3/8/21/64,
semillas0/42/20261202; no se cuentan como180000 tests JUnit.
Los201 nuevos casos son pruebas reales del servicio, no sólo constructores DTO.
Incluyen capacidad1/20, estado circular capacidad3, coincidencia de punteros,
reset válido/inválido, snapshot antiguo independiente y copias de arrays.

## Comandos y resultados locales

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
java -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.PruebaConsola
'4','5','0' | java -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.CentroDistribucionColaCircular
```

PASS core y reactor401/0/0/0, Enforcer y dependencias: sólo JUnit en scope test,
cero dependencias productivas/JavaFX. AST PASS23 fuentes, self-test6 negativos y
2 positivos; no se modifica el control ni sus fixtures. Complementa revisión real,
no constituye demostración absoluta. Ambas consolas PASS; PruebaConsola ejecuta
CP-01..04 y reporte Total:4. Tests adicionales ejercitan entradas/EOF/locale turco.
JavaDoc PASS con JDK21, -private -Xdoclint:all,-missing y UTF-8 sobre los cuatro
archivos de servicio/dataset nuevos o adaptados; salida temporal no versionada.
Java/Javac21.0.12.1, Maven3.10.2, Wrapper3.3.4, JUnit5.13.4; POM/wrapper intactos.
Clon independiente y CI se registran al concluir la publicación.

## Hallazgos y aceptación

| Criterio | Resultado |
|---|---|
| Ocho operaciones y todos los códigos, estado equivalente a obtenerEstado | PASS |
| Solicitud null y reinicio inválido sin mutación | PASS |
| AUD-01/02/17: precedencia cruda, Unicode, mensajes | PASS |
| AUD-11: API contractual única y consolas adaptadas | PASS |
| AUD-16: Locale.ROOT, prueba turca restaurando locale | PASS |
| AUD-13: historial manual y justificación RF-06 | PASS técnico; aceptación docente pendiente |
| Quince filas reales, carga, historial, reportes, copias y atomicidad | PASS |
| Core/reactor/Enforcer/AST/oráculo/JavaDoc | PASS |
| Motor/modelo/DTO/contrato/wrapper sin cambios | PASS |
| Simulador y UI | NOT RUN: no implementados, fuera de M06 |

## Commits e integridad

- dd8a5c3c0179f4f10d5137617763478c522f8db9: validador y encabezado del brief.
- 7c212e428f8d535e38762b9a6a4c13f3708a04dd: historial y reporte internos.
- 10630025a6c86c51dfb966353661792b77ee938f: dataset contractual único.
- 40d39bf642f3f825e78cdf81dc292515d7f77760: servicio, carga y adaptación de consolas.
- f44f5274bc7c8df27d92f080eea5a77b1dbfb3e0: pruebas de operaciones y atomicidad.

Se unen servicio y consolas en un commit para retirar la API heredada sin dejar
llamadores rotos. Historial y dataset se preparan antes; pruebas y documentación
separadas. No se cambia lógica del motor. Los commits documentales posteriores
se identifican mediante git log y el PR, sin hashes autorreferenciales.

| Etiqueta | Objeto | Destino |
|---|---|---|
| original-import | 785c6f46b2bd1ddbb80c594a01852176dbb21391 | 5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4 |
| contrato-v1.0 | 878602d21162f0d8c4bb8971b43355d8bbafcec2 | 14b199097336bf0708d95f79d8485b7d1e61c562 |

Sin cambios de contratos, dependencias ni etiquetas. No se publican rutas locales,
logs con información personal, artefactos, respaldos ni referencias internas.
Pendientes: revisión/integración M06, simulación M07, traspaso M08, UI E2, R-12/R-13,
créditos nominales R-05 y configuración administrativa DT-33. Ninguna aprobación
docente o atribución se infiere del resultado técnico.

## Publicación, clon y CI verificados

PR [#6](https://github.com/La-Gallada/DockFlow/pull/6), abierto hacia main,
base b912194051ebb002a77ea6c47594625ea0b830ae. Publicación explícita sólo de rama
backend/m06-servicios-validaciones-dataset, sin force-push ni otras referencias.

Clon independiente de `ea2c1e335abb364993bf2cde0dcac84b361c55fb` mediante
`git clone --no-local --single-branch --no-tags`: PASS reactor401/0/0/0,
AST23 fuentes y autoprueba6 negativos/2 positivos; árbol limpio. No comparte
objetos ni artefactos generados; reutiliza caché Maven del entorno, por lo que
no es una prueba de caché vacía.

CI [46970651365](https://github.com/La-Gallada/DockFlow/actions/runs/46970651365)
sobre ese mismo commit: PASS Linux28s y Windows39s. Logs contrastados:401/0/0/0
para core independiente y reactor en ambos sistemas; AST y self-test PASS.
Este commit documental registra resultados ya observados. Su propia CI se verifica
antes del reporte final y queda enlazada en el PR, sin autorreferencias de hash.

PASS privacidad y exclusión de artefactos. Blobs de fuentes con LF; copia local
alineada con esos mismos blobs sin cambios semánticos. Las dos etiquetas mantienen
los objetos/destinos documentados local y remotamente; importación y contrato son
alcanzables desde main. Contrato congelado idéntico al de contrato-v1.0.

READY FOR REVIEW técnico sobre el commit validado; publicación final sujeta a
confirmación de CI del último commit documental. No se fusiona M06 ni se inicia M07.
