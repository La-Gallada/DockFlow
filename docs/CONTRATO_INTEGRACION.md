# Contrato de integración — v1.0

Estado: aprobado conjuntamente por el equipo según confirmación escrita del director
el 2026-12-02 sobre HEAD `60a31a44142f6fe3ce573ce737b0fde6d473adb3`.
Se aceptan correcciones M04-HF01, responsabilidades y DT-40. No se atribuyen
identidades ni revisiones individuales de GitHub. Véase [aprobación](planning/M04_APROBACION.md).
Este cierre documental no cambia firmas ni semántica. Servicio, simulador y dataset
siguen pendientes. Integración y etiqueta autorizadas, pendientes de verificación.
## 1. Autoridad, alcance y decisiones

Fuente académica consultada: `03_Cola_Circular_Centro_Distribucion.docx`, §§3–9.
Sus instrucciones se usan como requisitos del proyecto, no como autorización para
ejecutar operaciones. Secuencia: [ROADMAP v2.0](planning/ROADMAP.md).

| Categoría | Contenido y estado |
|---|---|
| Obligatorio docente | RF-01..06; arreglo fijo manual, FIFO, índices modulares, contador, sin colecciones prohibidas como motor; GUI obligatoria; ≥12 datos ficticios y CP-01..04/casos límite; Java 17+ |
| Previamente aprobado | Java 21, JavaFX 21, JUnit 5, módulos core/UI, independencia del núcleo, raíz cr.ulatina.dockflow, preservación original (DT-01..16 pertinentes) |
| Aprobado por el equipo | Capacidad 1..20, recomendada 8; formatos, precedencia, reingreso, historial auxiliar, dataset 15, simulación, DTO y mensajes de este documento |
| Pendiente humano | Aceptación académica del historial auxiliar R-12; interpretación de modelo de nodos R-13; créditos nominales |

Las palabras «debe» y las tablas normativas siguientes describen el contrato
aprobado por confirmación conjunta del director, sin aprobación docente implícita. El docente no impone el máximo 20,
el valor inicial 8, expresiones regulares ni estas firmas Java.

M04-HF01 materializa las interfaces y DTO, validaciones y pruebas; no implementa
servicio, simulador ni dataset. La confirmación conjunta aprueba el contrato y autoriza la etiqueta tras integrar; no implica aceptación docente.
La ubicación vigente es docs/CONTRATO_INTEGRACION.md. El roadmap M04 sólo se cierra
con revisión final, aprobación escrita de ambos estudiantes sobre HEAD final,
integración y etiqueta autorizadas por el director.
## 2. Superficie pública y ciclo de vida

Interfaces declaradas en `cr.ulatina.dockflow.servicio`; todos los tipos de §3 salvo
Vehiculo en `cr.ulatina.dockflow.servicio.dto`. Vehiculo permanece en
`cr.ulatina.dockflow.modelo`, con el único cambio autorizado de declarar la clase final.

```java
package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.*;

public interface PatioLogisticoService {
    int CAPACIDAD_MINIMA = 1;
    int CAPACIDAD_MAXIMA = 20;
    int CAPACIDAD_RECOMENDADA = 8;
    Resultado<Vehiculo> registrarVehiculo(SolicitudRegistro solicitud);
    Resultado<Vehiculo> llamarSiguiente();
    Resultado<Vehiculo> consultarFrente();
    Resultado<ResultadoBusqueda> buscarPorPlaca(String placa);
    Resultado<Void> reiniciar(int nuevaCapacidad);
    Resultado<Integer> cargarDatosDemostracion();
    EstadoPatio obtenerEstado();
    ReporteAtendidos generarReporte();
}
```

```java
package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.servicio.dto.EventoSimulacion;

public interface SimuladorPatio {
    EventoSimulacion pasoLlegada();
    EventoSimulacion pasoSalida();
    EventoSimulacion pasoAleatorio();
    void reiniciarSemilla(long semilla);
}
```

Instanciación **futura**, no utilizable en el código actual:

```java
PatioLogisticoService patio = new GestorPatioLogistico(PatioLogisticoService.CAPACIDAD_RECOMENDADA);
SimuladorPatio simulador = new SimuladorPatioDeterminista(patio, 42L);
```

En M06 se adaptará el Gestor existente para implementar la interfaz; no se añade
una fábrica, repositorio ni otra capa. Su constructor `public GestorPatioLogistico(int
capacidadInicial)` aceptará 1..20; fuera de rango: IllegalArgumentException por
configuración incorrecta del llamador. No confundirlo con reiniciar(int), que
retorna CAPACIDAD_INVALIDA ante una entrada normal del usuario. No hay constructor
sin argumentos ni capacidad implícita: UI pasa 8 como recomendación configurable.

En M07, `public SimuladorPatioDeterminista(PatioLogisticoService servicio, long semilla)`
vivirá en el mismo paquete servicio e implementará SimuladorPatio. Servicio null
es error de programación (IllegalArgumentException); cualquier long es semilla válida.
Una instancia de servicio y una de simulador por sesión. El simulador conserva
la misma referencia al servicio, no una copia de la cola. No hay singleton,
persistencia, recursos que cerrar ni hilos internos. Al terminar la sesión se
detiene el Timeline de UI y se descartan ambos objetos.

Servicio y simulador son de un solo hilo: pueden usarse desde consola o pruebas;
en JavaFX se invocan desde su hilo de aplicación. No importan JavaFX. UI retiene
el servicio por la interfaz; no usa getColaEspera(), arreglos internos ni casts
al motor. El getter original todavía existe, pero no pertenece al contrato y
M06 deberá retirar su exposición pública/adaptar la consola original.

El método legado registrarVehiculo(Vehiculo) no se conservará como sobrecarga
pública del método contractual: haría ambigua registrarVehiculo(null). M06 adapta
sus consumidores en el mismo cambio. No modificar esas firmas ni consumidores en M04.

## 3. Tipos Java exactos, nulabilidad e invariantes

Se materializan records públicos, salvo los tres enums y Vehiculo. Cada tipo tiene
archivo propio. Los componentes listados determinan exactamente el constructor
canónico y los accesores con esos nombres. Todos los contadores/índices son int;
las horas del modelo son java.time.LocalTime. No Optional ni colecciones como DTO.

| Tipo | Componentes o constantes exactos |
|---|---|
| SolicitudRegistro | `String placa, String transportista, String mercancia, String horaLlegada, String muelle` |
| CampoVehiculo (enum) | `PLACA, TRANSPORTISTA, MERCANCIA, HORA_LLEGADA, MUELLE`, en ese orden |
| ErrorCampo | `CampoVehiculo campo, String mensaje` |
| CodigoResultado (enum) | `OK, COLA_LLENA, COLA_VACIA, PLACA_DUPLICADA, DATOS_INVALIDOS, NO_ENCONTRADO, CAPACIDAD_INVALIDA` |
| Resultado<T> | `boolean exito, CodigoResultado codigo, String mensaje, T valor, ErrorCampo[] errores, EstadoPatio estado` |
| EstadoPatio | `int capacidad, int cantidad, int libres, int frente, int fin, int indiceUltimo, boolean llena, boolean vacia, CeldaArreglo[] celdas, Vehiculo[] ordenFifo, int totalAtendidos` |
| CeldaArreglo | `int indice, Vehiculo vehiculo, boolean ocupada, boolean esFrente, boolean esFin, boolean esUltimo, int posicionLogica` |
| ResultadoBusqueda | `Vehiculo vehiculo, int indiceFisico, int posicionLogica` |
| RegistroAtencion | `int orden, Vehiculo vehiculo, int indiceFisicoLiberado` |
| ReporteAtendidos | `int total, RegistroAtencion[] registros, String textoPlano` |
| EventoSimulacion | `TipoEvento tipo, Resultado<Vehiculo> resultado, SolicitudRegistro candidato` |
| TipoEvento (enum) | `LLEGADA, SALIDA` |

### 3.1 Reglas por tipo y ejemplos

| Tipo | Semántica, restricciones y ejemplo de consumo |
|---|---|
| SolicitudRegistro | Texto crudo: todos los campos pueden ser null, vacíos o inválidos. Constructor no valida negocio ni normaliza. Ej.: `new SolicitudRegistro(" cr-101 ", "Carga Norte", "Granos", "08:05", "m-01")`. Se valida al registrar. |
| CampoVehiculo | Enum no nulo cuando se usa en ErrorCampo; ordinal fija orden de errores. Ej.: marcar el control correspondiente a PLACA. |
| ErrorCampo | campo no null y mensaje no null/no blanco. Máximo uno por campo en Resultado. Ej.: PLACA / «Formato de placa inválido.» |
| CodigoResultado | Código no nulo; enum cerrado. Ej.: COLA_LLENA permite mostrar aviso sin analizar texto. |
| Resultado<T> | codigo, mensaje no blanco, errores y estado no null. exito ⇔ codigo==OK. No OK implica valor==null. errores sin nulls, campos únicos y ordenados; sólo DATOS_INVALIDOS puede contenerlos. OK y demás códigos: arreglo vacío. Ej.: consultar `r.estado()` incluso tras rechazo. |
| EstadoPatio | 1≤capacidad≤20; 0≤cantidad≤capacidad; libres=capacidad−cantidad; totalAtendidos≥0; índices y coherencia completa de §5. celdas.length=capacidad, ordenFifo.length=cantidad, sin elementos null en ninguno; los null de vehículos sólo están en celdas libres. Ej.: indicadores a partir de cantidad/libres. |
| CeldaArreglo | 0≤indice<20; ocupada ⇔ vehiculo!=null. Libre: posicionLogica=-1 y esUltimo=false. Ocupada: 0≤posicionLogica<20. Puede tener esFrente y esFin simultáneos. Rango relativo a capacidad, banderas y posición se validan al construir EstadoPatio. Ej.: celda libre 0 con FRENTE y FIN al iniciar. |
| ResultadoBusqueda | vehiculo no null; 0≤indiceFisico<20, 0≤posicionLogica<20. M06 garantiza que una búsqueda exitosa coincida con su estado en ambos órdenes; no lo infiere el constructor genérico. Ej.: índice 0, posición lógica 2 tras circular. No usa -1: ausencia es NO_ENCONTRADO, valor null. |
| RegistroAtencion | orden≥1, vehiculo no null, 0≤indiceFisicoLiberado<20. Orden cronológico, base 1, reinicia en 1 tras reset. Índice histórico, no posición actual. Ej.: atención 1 de A liberó índice 0. |
| ReporteAtendidos | total≥0; registros/textoPlano no null; registros.length=total; elementos no null con orden i+1. Misma placa puede aparecer varias veces por reingreso. Texto de §4. Ej.: total=0, registros vacíos. |
| EventoSimulacion | tipo/resultado no null; candidato según §3.3; tipo describe el intento, también cuando falla. Ej.: LLEGADA con COLA_LLENA o NO_ENCONTRADO. |
| TipoEvento | No incluye ALEATORIO: el evento comunica la elección efectiva LLEGADA/SALIDA. |

Salvo SolicitudRegistro, construir un DTO con una referencia obligatoria null o
invariantes imposibles deberá lanzar IllegalArgumentException con explicación.
Las validaciones locales corresponden al propio constructor; EstadoPatio valida
coherencia global, orden físico/lógico, banderas,
contenido completo de vehículos e invariantes estructurales. La unicidad de placas
es invariante garantizada por el servicio y probada en M06; no se hace un barrido
cuadrático adicional en el constructor del snapshot. Resultado valida sólo invariantes genéricas; la coherencia valor/estado depende de la operación y se prueba en M06. RegistroAtencion aislado no conoce
la capacidad histórica: el servicio garantiza indiceFisicoLiberado<c vigente
en esa atención; el reporte no puede inferirla sólo a partir del DTO.

En Resultado<Void>, OK lleva **valor null**, errores vacíos y estado posterior
no null. En el resto de operaciones con Resultado, OK exige valor no null.
El constructor genérico no puede inferir Void por borrado de tipos: acepta null
con OK; la operación y sus pruebas garantizan la regla específica. No usar null
en una implementación vacía como sustituto de un resultado real.

### 3.2 Copias e igualdad semántica

Resultado copia errores; EstadoPatio copia celdas y ordenFifo; ReporteAtendidos
copia registros. Copias obligatorias en constructor **y en cada accesor**. No
exponer jamás el arreglo de la cola. Un record no hace inmutabilidad profunda.
Los elementos de estos arreglos deben ser inmutables y los DTO validados.

Vehiculo es final por autorización expresa AUD-04, con campos finales y sin setters.
No se modifican constructor, métodos, equals/hashCode ni atribuciones. No hay
comprobaciones getClass() redundantes. Strings y LocalTime son inmutables; los
arreglos se copian y sus elementos de salida son inmutables. Resultado<T> no puede
prometer inmutabilidad profunda de un T arbitrario: las operaciones usan únicamente
los tipos inmutables declarados. Los formatos canónicos de Vehiculo se garantizan
en M06, no se reimplementa aquí el validador de solicitudes.

No usar equals de arrays, ni equals de records que contienen arrays, para validar
atomicidad. Arrays.equals tampoco basta si sus elementos Vehiculo comparan sólo
por placa. Comparar cada campo: placa, transportista, mercancia, horaLlegada,
muelleSolicitado; además capacidad, cantidad, libres, índices, banderas, celdas,
orden FIFO, totalAtendidos y cada registro del reporte. Comparar texto del reporte
también. TotalAtendidos por sí solo no acredita que el historial esté intacto.

### 3.3 Precisiones HF01: fábricas, eventos y costo de acceso

Firmas estáticas de Resultado (E=ErrorCampo[], S=EstadoPatio sólo en esta explicación):

```java
public static <T> Resultado<T> ok(T valor, String mensaje, EstadoPatio estado);
public static Resultado<Void> okSinValor(String mensaje, EstadoPatio estado);
public static <T> Resultado<T> rechazo(CodigoResultado codigo, String mensaje, EstadoPatio estado);
public static <T> Resultado<T> datosInvalidos(ErrorCampo[] errores, String mensaje, EstadoPatio estado);
```

ok exige valor no null; okSinValor construye OK/null; rechazo rechaza OK y construye
fallo/null/errores vacíos (DATOS_INVALIDOS permitido sin errores para solicitud null).
datosInvalidos fija código DATOS_INVALIDOS y copia errores, admitiendo arreglo vacío.
Constructor público sólo comprueba invariantes genéricas: referencias obligatorias,
mensaje no blank, exito iff OK, fallo implica valor null, errores sin nulls/duplicados
ordenados por ordinal, sólo DATOS_INVALIDOS permite errores. Constructor OK/null
es legal incluso para T distinto de Void; no puede inferir T ni operación. M06
usa fábricas y prueba correspondencia valor/estado por operación.

| TipoEvento | candidato | Códigos permitidos | Reglas verificables del DTO |
|---|---|---|---|
| LLEGADA | no null | OK, COLA_LLENA, PLACA_DUPLICADA, DATOS_INVALIDOS | OK exige Vehiculo no null; no valida campos crudos ni equivalencia candidato/valor |
| LLEGADA | null | NO_ENCONTRADO únicamente | Agotamiento; Resultado fallido ya obliga valor null |
| SALIDA | null | OK, COLA_VACIA | OK exige Vehiculo no null |
| SALIDA | no null | Ninguno | IllegalArgumentException |

Tipo/resultado no null. No se admite NO_ENCONTRADO con candidato. M07 verifica
que el dataset válido no genere DATOS_INVALIDOS, que el candidato sea exactamente
la fila intentada y que el cursor/PRNG avancen según contrato. La política de
consumir rechazos representa llegadas logísticas rechazadas, no pérdida accidental.
Con c=8, cargar previamente8 filas provoca PLACA_DUPLICADA en los primeros8 intentos
de llegada, con candidato visible; cursor avanza. Prueba integral obligatoria M07
y advertencia de UI, sin cambiar precedencia ni inventar reintentos.

Cada acceso copia: errores() O(e), celdas() O(c), ordenFifo() O(n), registros() O(h).
Obtener una sola copia antes de iterar; llamar al accesor en cada iteración produce
costo cuadrático. Ejemplo (consumo de DTO disponible, no aplicación gráfica):

```java
CeldaArreglo[] celdas = estado.celdas();
for (CeldaArreglo celda : celdas) { /* presentar celda */ }
Vehiculo[] fifo = estado.ordenFifo();
RegistroAtencion[] registros = reporte.registros();
```

AUD-15: en M10 incluir leyenda «FRENTE indica próxima atención; con cola vacía
apunta a una celda libre». AUD-16: M06 adapta consola por SolicitudRegistro y prueba
Locale turco; no modificar Vehiculo.toUpperCase en HF01. AUD-13: historial manual
auxiliar justificado por RF-06; aprobación académica sigue pendiente, sin lista enlazada.


## 4. Operaciones, resultados y atomicidad

Precondición común: instancia válida y acceso secuencial desde un único hilo.
Entradas del usuario inválidas son negocio normal, nunca excepciones. Excepciones
de programación de DTO/constructor, fallo de memoria u otros fallos de JVM no se
convierten artificialmente en códigos de negocio ni forman garantía transaccional.

Cada Resultado incluye snapshot posterior no null. Si código!=OK, permanecen
idénticos cola, capacidad, índices, todos los campos de los vehículos e historial.
consultarFrente/buscarPorPlaca/obtenerEstado/generarReporte nunca mutan, incluso OK.
Resultado.errores vacío salvo las dos validaciones de campos indicadas abajo.
Mensajes exactos propuestos, sin incorporar la entrada inválida en el texto:

| Operación y condición (en orden) | Código / valor | Mensaje y errores | Efecto |
|---|---|---|---|
| registrar: solicitud null | DATOS_INVALIDOS / null | «La solicitud es obligatoria.»; errores vacíos | Ninguno |
| registrar: algún campo inválido | DATOS_INVALIDOS / null | «Revise los campos indicados.»; todos los errores de §4.1 | Ninguno |
| registrar: placa en espera | PLACA_DUPLICADA / null | «La placa ya está en espera.» | Ninguno |
| registrar: llena | COLA_LLENA / null | «La cola está llena.» | Ninguno |
| registrar: resto | OK / Vehiculo normalizado | «Vehículo registrado.» | Inserta al final; historial intacto |
| llamarSiguiente: vacía | COLA_VACIA / null | «La cola está vacía.» | Ninguno |
| llamarSiguiente: resto | OK / Vehiculo retirado | «Vehículo atendido.» | Retira frente, limpia referencia, agrega un RegistroAtencion |
| consultarFrente: vacía | COLA_VACIA / null | «La cola está vacía.» | Ninguno |
| consultarFrente: resto | OK / Vehiculo del frente | «Vehículo del frente consultado.» | Ninguno |
| buscarPorPlaca: null/formato inválido | DATOS_INVALIDOS / null | «Revise los campos indicados.»; un error PLACA | Ninguno |
| buscarPorPlaca: no está en espera, incluida cola vacía | NO_ENCONTRADO / null | «La placa no está en espera.» | Ninguno |
| buscarPorPlaca: resto | OK / ResultadoBusqueda | «Vehículo encontrado.» | Ninguno; recorre FIFO |
| reiniciar: c fuera de 1..20 | CAPACIDAD_INVALIDA / null | «La capacidad debe estar entre 1 y 20.» | Ninguno; no son errores de CampoVehiculo |
| reiniciar: válido | OK / null (Void) | «Patio reiniciado.» | Nueva cola vacía, frente=fin=0, ultimo=-1; historial vacío, total=0 |
| cargarDatos: llena al inicio | COLA_LLENA / null | «La cola está llena.» | Ninguno |
| cargarDatos: espacio pero todos candidatos duplicados | PLACA_DUPLICADA / null | «Todos los vehículos de demostración están en espera.» | Ninguno |
| cargarDatos: incorpora k>0 | OK / Integer k | «Se incorporaron k vehículos de demostración.» (k decimal sustituido) | Sólo encola k; conserva historial |
| obtenerEstado | EstadoPatio, sin envoltorio/código/mensaje | Snapshot actual no null | Ninguno |
| generarReporte | ReporteAtendidos, sin envoltorio/código/mensaje | Copia completa no null | Ninguno |

Reiniciar con la misma capacidad también limpia cola/historial. La confirmación
pertenece a UI: al cancelar **no invoca** reiniciar. El servicio no pregunta.
Una placa atendida puede registrarse de nuevo; duplicados sólo entre espera.
Llamar siguiente incrementa totalAtendidos; no interpreta muelle como dispositivo
real. El reporte vacío es un resultado válido, no COLA_VACIA.

TextoPlano se genera determinísticamente, con LF (`\n`), sin fecha del sistema:
primera línea `REPORTE DE ATENDIDOS`, segunda `Total: h` (h decimal).
Por registro: `orden | placa | transportista | mercancia | HH:mm | muelle | indiceFisicoLiberado`.
Siempre termina en LF. Para h=0 agrega `Sin atenciones.` y LF. Si un campo contiene
barra vertical o barra inversa se escapa como `\|` o `\\`; los controles se
rechazan en entrada. El reporte usa datos estructurados, no Vehiculo.toString().

### 4.1 Validación y normalización

Política por campo (los cinco campos, incluyendo placa, hora y muelle), primera
condición gana; máximo un error por campo y recopilación conjunta en orden de enum:

1. null → mensaje obligatorio del campo.
2. Inspeccionar la cadena **cruda**, antes de trim/isBlank: cualquier punto de
   código Character.isISOControl, categoría Character.FORMAT o sustituto UTF-16
   sin pareja → mensaje de caracteres inválidos. La regla incluye bordes C0/C1,
   tabulador, CR/LF, DEL, bidi y ancho cero (AUD-01/AUD-17).
3. `valor.isBlank()` → obligatorio, compatible con el modelo. Incluye vacío,
   ASCII U+0020, U+2003, U+3000, U+2028 y U+1680, sin controles por paso2.
4. Política adicional explícita: si todos los puntos son Character.isWhitespace
   o Character.isSpaceChar → obligatorio. Incluye NBSP U+00A0, U+2007 y U+202F,
   que isBlank no cubre. No afirmar que cubre todo carácter visualmente invisible.
5. String.trim() (no strip), sin modificar espacios internos; validar longitud
   UTF-16; validar formato. Para placa/muelle comprobar ASCII antes de mayúsculas
   Locale.ROOT, evitando expansiones Unicode como ß→SS. Transportista/mercancía
   conservan acentos y caja; espacios Unicode junto con texto visible se conservan.

| Campo | Obligatorio | Caracteres inválidos (prioridad2) | Longitud/formato después de trim |
|---|---|---|---|
| PLACA | La placa es obligatoria. | La placa contiene caracteres inválidos. | 3..11: «La placa debe tener entre 3 y 11 caracteres.»; luego ASCII y `^[A-Z0-9]{1,4}-[A-Z0-9]{1,6}$`: «Formato de placa inválido.» |
| TRANSPORTISTA | El transportista es obligatorio. | El transportista contiene caracteres inválidos. | 2..40: «El transportista debe tener entre 2 y 40 caracteres.» |
| MERCANCIA | La mercancía es obligatoria. | La mercancía contiene caracteres inválidos. | 2..40: «La mercancía debe tener entre 2 y 40 caracteres.» |
| HORA_LLEGADA | La hora de llegada es obligatoria. | La hora de llegada contiene caracteres inválidos. | Exactamente5 ASCII `[0-9]{2}:[0-9]{2}`, 00..23/00..59: «Use una hora válida en formato HH:mm.»; LocalTime sin segundos/nanos |
| MUELLE | El muelle es obligatorio. | El muelle contiene caracteres inválidos. | ASCII `[Mm]-[0-9]{2}` antes de normalizar, `^M-[0-9]{2}$` después; M-00..M-99: «Use un muelle con formato M-00.» |

Casos de aceptación M06 (no validador productivo en M04): para **cada campo**, null,
"", "  ", U+2003×2/U+3000/U+2028/U+1680/NBSP×2 → obligatorio. Tab solo, control
con espacios, `\u0007Carga`, `Carga\t`, DEL/C1 y U+202E → caracteres inválidos,
aunque además esté vacío, exceda longitud o falle formato. Un sustituto aislado
rechaza; un par válido no se rechaza por esa causa. Texto demasiado largo y formato
inválido sin controles → longitud antes de formato. Placa `ß-1` → formato inválido.
` i-01 ` bajo locale turco → I-01. Hora23:59 válida;24:00/12:60/8:05/08:05:00 inválidas.
Solicitud null produce DATOS_INVALIDOS sin errores, antes de evaluar campos.
Precedencia global: null/campos inválidos → duplicado → lleno → OK. Ejemplos:
cola llena + placa existente válida → PLACA_DUPLICADA; llena + hora 24:00 →
DATOS_INVALIDOS; solicitud null → DATOS_INVALIDOS sin ErrorCampo; placa válida
ausente → NO_ENCONTRADO al buscar; capacidad 0/21 → CAPACIDAD_INVALIDA. En todos
estos rechazos, snapshot y reporte conservan íntegro su contenido.

## 5. Arreglo circular y presentación

Sea c=capacidad y n=cantidad. Invariantes propuestas:

| ID | Regla | Responsable de validación |
|---|---|---|
| I1 | c>0, 0≤n≤c | Motor; EstadoPatio añade límites públicos1..20 del servicio |
| I2 | 0≤frente,fin<c; fin=(frente+n)%c | Motor y EstadoPatio |
| I3 | Ocupación física iff (i-frente+c)%c<n; libres null | Motor; EstadoPatio con CeldaArreglo |
| I4 | FIFO k corresponde a posición física (frente+k)%c | Motor; EstadoPatio compara contenido por I11 |
| I5 | último=-1 si n=0; si no (fin-1+c)%c | EstadoPatio; cálculo motor en M05 |
| I6 | libres=c-n, llena iff n=c, vacia iff n=0; celdas.length=c, fifo.length=n, celdas[i].indice=i; totalAtendidos≥0 | EstadoPatio |
| I7 | esFrente iff i==frente; esFin iff i==fin | EstadoPatio |
| I8 | esUltimo iff n>0 e i==indiceUltimo | EstadoPatio; celda libre prohíbe esUltimo |
| I9 | posicionLogica=(i-frente+c)%c si ocupada, -1 si libre | EstadoPatio; CeldaArreglo valida rango local |
| I10 | ocupada iff vehiculo!=null | CeldaArreglo |
| I11 | ordenFifo[k] coincide por placa, transportista, mercancia, hora y muelle con celdas[(frente+k)%c].vehiculo | EstadoPatio, sin usar equals basado sólo en placa |

No null en celdas ni ordenFifo; cada índice y posición ocupada local es0..MAX-1.
Las banderas simultáneas son válidas cuando corresponden. CeldaArreglo no conoce
capacidad/frente/fin globales; esas comprobaciones pertenecen a EstadoPatio.
Unicidad de placas y formatos de negocio son restricciones del servicio M06,
no búsquedas adicionales en DTO. No se impone límite20 al motor original.
FIN es **siguiente posición de inserción**, no sinónimo de libre: si está llena,
no se puede insertar y FIN apunta a una celda ocupada, la misma que FRENTE.
Índice físico base cero: posición del arreglo. Posición lógica base cero: lugar
FIFO, -1 sólo en celda libre. Turno mostrado = posición lógica+1, nunca mostrar
turno 0 para una celda libre. Una celda puede exhibir FRENTE, FIN y ÚLTIMO a la vez.
Las banderas esFrente/esFin dependen del índice, no de ocupación; esUltimo sólo
cuando hay vehículo. No colapsar etiquetas coincidentes.

Ejemplo c=3; A..D representan vehículos de placas distintas:

| Paso | Celdas [0,1,2] | frente | fin | n | último | FIFO |
|---|---|---:|---:|---:|---:|---|
| Inicial | [null,null,null] | 0 | 0 | 0 | -1 | [] |
| Entra A | [A,null,null] | 0 | 1 | 1 | 0 | [A] |
| Entra B | [A,B,null] | 0 | 2 | 2 | 1 | [A,B] |
| Entra C | [A,B,C] | 0 | 0 | 3 | 2 | [A,B,C] |
| Rechazo D: llena | [A,B,C] | 0 | 0 | 3 | 2 | [A,B,C] |
| Sale A | [null,B,C] | 1 | 0 | 2 | 2 | [B,C] |
| Entra D | [D,B,C] | 1 | 1 | 3 | 0 | [B,C,D] |
| Sale B | [D,null,C] | 2 | 1 | 2 | 0 | [C,D] |
| Sale C | [D,null,null] | 0 | 1 | 1 | 0 | [D] |
| Sale D | [null,null,null] | 1 | 1 | 0 | -1 | [] |

D reutiliza índice físico 0 con posición lógica 2 y turno 3. Vaciar mediante
desencolar no obliga a resetear punteros a cero; reiniciar sí. Para c=1: siempre
frente=fin=0; vacía n=0/último=-1, llena n=1/último=0 con las tres etiquetas.
No se desplazan elementos. La UI no deduce llena/vacía sólo de frente==fin.

## 6. Dataset y carga masiva

Dataset propuesto fijo, orden de filas 0..14, sólo datos ficticios válidos:

| i | placa | transportista | mercancia | horaLlegada | muelle |
|---:|---|---|---|---|---|
| 0 | DF-001 | Carga Norte | Granos | 08:00 | M-01 |
| 1 | DF-002 | Carga Sur | Frutas | 08:05 | M-02 |
| 2 | DF-003 | Ruta Este | Papel | 08:10 | M-03 |
| 3 | DF-004 | Ruta Oeste | Madera | 08:15 | M-04 |
| 4 | DF-005 | Puerto Azul | Envases | 08:20 | M-01 |
| 5 | DF-006 | Valle Verde | Verduras | 08:25 | M-02 |
| 6 | DF-007 | Sierra Clara | Textiles | 08:30 | M-03 |
| 7 | DF-008 | Costa Dorada | Herramientas | 08:35 | M-04 |
| 8 | DF-009 | Camino Central | Libros | 08:40 | M-01 |
| 9 | DF-010 | Transporte Roble | Cerámica | 08:45 | M-02 |
| 10 | DF-011 | Transporte Cedro | Café | 08:50 | M-03 |
| 11 | DF-012 | Transporte Pino | Cacao | 08:55 | M-04 |
| 12 | DF-013 | Ruta del Sol | Empaques | 09:00 | M-01 |
| 13 | DF-014 | Ruta de Luna | Semillas | 09:05 | M-02 |
| 14 | DF-015 | Patio Horizonte | Repuestos | 09:10 | M-03 |

Definición futura compartida: `cr.ulatina.dockflow.demo.DatosDemostracion`, método
`public static SolicitudRegistro[] crearSolicitudes()`, devuelve arreglo nuevo
con estas filas. Sin dependencia del servicio hacia el simulador. No se implementa
el dataset en este hotfix; M06 lo materializa con DatosDemostracionTest y carga real.
M07 consume esa única definición y prueba simulación e interacción; DT-40 resuelta por el director.

cargarDatosDemostracion comienza **desde la fila 0 en cada invocación**, sin cursor
persistente y sin afectar el cursor del simulador. Si llena inicialmente, retorna
COLA_LLENA antes de recorrer. Recorre como máximo d=15 filas, omite placas ya en
espera, selecciona en orden hasta ocupar los libres. Sólo se omiten duplicados,
no se reemplazan datos de vehículos existentes ni se consulta historial para excluir.
Determina los candidatos antes de mutar; si no seleccionó ninguno, PLACA_DUPLICADA
sin cambios. Si seleccionó k>0, encola exactamente esos k y retorna OK/Integer k,
incluso si k es menor que los libres por agotamiento de candidatos. No es una
operación «todo el dataset o nada». Un No OK nunca esconde inserciones parciales.

Repetición: c=8 vacío carga DF-001..008; repetir llena→COLA_LLENA. Tras atender
DF-001, otra carga vuelve a encolar DF-001 (reingreso permitido), no necesariamente
DF-009. c=20 vacío carga15; repetir con5 libres→PLACA_DUPLICADA. Con placa externa
y sitio disponible se omiten sólo los duplicados de espera y se cargan las otras.
Dataset normal no contiene fixtures inválidos: éstos pertenecen a pruebas de M06/M07.

## 7. Simulación por pasos

Estado propio: referencia al servicio, dataset fijo §6, cursor int q en 0..d,
`java.util.Random` inicializado con semilla long. Random no es una colección ni
motor FIFO. Un evento siempre representa **un intento**; resultado nunca es null, candidato sí según tabla de §3.3.

| Operación | Semántica exacta |
|---|---|
| pasoLlegada con q<d | Captura candidato q, incrementa q exactamente una vez y delega registrarVehiculo. Se consume también si devuelve COLA_LLENA o PLACA_DUPLICADA. Retorna LLEGADA con ese Resultado y el candidato intentado. No toca PRNG. |
| pasoLlegada con q==d | LLEGADA/NO_ENCONTRADO, candidato null, valor null, errores vacíos, mensaje «Dataset de simulación agotado.», snapshot actual; q y patio intactos. No toca PRNG. |
| pasoSalida | SALIDA con resultado de llamarSiguiente; vacía→COLA_VACIA. q y PRNG intactos. |
| pasoAleatorio | Consume exactamente un Random.nextBoolean(): true→pasoLlegada, false→pasoSalida. No reintenta ni altera elección por lleno/vacío/agotamiento. |
| reiniciarSemilla(s) | Equivalente a nuevo Random(s) y q=0; no cambia patio, historial ni dataset. Retorna void, no Resultado. |
| servicio.reiniciar(c) | Si válido reinicia sólo patio/historial. El simulador conserva q y PRNG; si inválido ambos también permanecen intactos. |

Misma semilla, mismo estado inicial, mismo dataset y misma secuencia de llamadas
(incluidas acciones manuales de UI) producen mismos eventos y contenido de estados.
No consultar reloj del sistema ni Math.random(). Reiniciar semilla sobre un patio
no vacío puede producir duplicados: es deliberado. Para repetir desde cero, UI
detiene Timeline, confirma, llama reiniciar(c), y **sólo si OK** llama
reiniciarSemilla(s). Si cancelado o capacidad inválida, no reinicia semilla.

Atomicidad del patio no implica rollback del cursor/PRNG: llegada rechazada
consume candidato, y pasoAleatorio siempre consume un booleano. El patio no cambia
si No OK. q es privado, no se agrega un DTO de control adicional. M07 verificará
su comportamiento por la siguiente placa intentada, no exponiendo el cursor.

No hay bucles, esperas, Timeline ni parada automática en backend. UI invoca un paso
por tick y puede detenerse por orden del usuario o límite de pasos configurado.
Propuesta de política UI: pausar ante LLEGADA/NO_ENCONTRADO (dataset agotado), o
COLA_LLENA/COLA_VACIA para mostrar la condición; el usuario puede continuar con
otra operación o reiniciar. Esta pausa no modifica el estado del simulador.
Agotamiento no impide llamar pasoSalida manualmente para vaciar lo pendiente.

## 8. Complejidad y memoria

c=capacidad; n=vehículos en espera (n≤c); h=atendidos; d=tamaño del dataset;
n₀=ocupación inicial de la carga; ℓ=longitud total de cada fila (o máxima para la cota);
k≤min(d,c−n₀) incorporados. L=suma de longitudes de entrada sin validar. Los análisis no tratan c≤20/d=15
como constantes para ocultar el algoritmo. Longitudes válidas quedan acotadas.

| Operación | Tiempo previsto y alcance |
|---|---|
| Motor encolar/desencolar/frente/llena/vacía | O(1) cada una; sin desplazamientos |
| Búsqueda FIFO en motor | O(n) para placas válidas acotadas |
| Snapshot físico / lógico | O(c) / O(n) |
| Estado completo | O(c), no copia el historial; sólo totalAtendidos |
| Validar texto crudo | O(L) por trim, inspección y normalización; comprobar longitud antes de regex/parseo no elimina el costo de leer/recortar |
| Registrar mediante servicio | O(L+n+c); tras entrada acotada O(n+c)=O(c) |
| Consultar/buscar mediante servicio | O(c) / O(L+n+c), por incluir snapshot aun ante error |
| Atender mediante servicio | O(c) amortizado; O(h+c) en una expansión individual del historial |
| Crecer historial | O(h) copiando a arreglo del doble; insertar sin crecer O(1); memoria auxiliar O(h) |
| Reporte | O(h) con campos acotados; en general O(h+longitud del texto emitido); memoria O(h) más texto |
| Reiniciar válido | O(c_nueva) por asignar e inicializar cola y snapshot; descartar referencias a cola/historial O(1). Recolección de memoria vieja O(c_anterior+h) eventualmente por JVM, fuera del costo síncrono garantizado |
| Reiniciar inválido | O(c_actual) por snapshot, sin descartar nada |
| Carga masiva prevista | Validar/normalizar filas O(d·ℓ); seleccionar contra cola inicial sin mutarla O(d·n₀) con placas acotadas; selección O(d), encolar O(k), snapshot O(c). Total O(d·ℓ+d·n₀+d+k+c), simplificable a O(d·ℓ+d·n₀+d+c). Memoria O(d+c). |
| Llegada simulada | O(c) para dataset válido, más O(1) cursor; agotada O(c) por snapshot |
| Salida simulada / aleatorio | O(c) amortizado; peor expansión O(h+c); PRNG/elección O(1) |
| Reiniciar semilla | O(1), sin reconstruir patio/dataset |

La carga masiva prevista no llama registrarVehiculo repetidamente construyendo k
snapshots. Si se cambia a buscar e insertar intercaladamente, n aumenta hasta n₀+k y la cota pasa a O(d·ℓ+d·(n₀+k)+k·c+d+c); se deberá
revisar esta decisión; no ocultar el cambio. Copias defensivas adicionales siguen
siendo lineales en el tamaño copiado. Validar la coherencia física/lógica de un
EstadoPatio puede hacerse O(c); comprobar unicidad por doble bucle sería O(n²),
por lo que no debe atribuirse O(c) al constructor si se elige ese algoritmo.
Propuesta: garantía de unicidad por servicio y validación explícita en tests;
el constructor valida coherencia estructural en O(c), sin segunda búsqueda de
duplicados. Esa garantía de unicidad es invariante de servicio, no validación
duplicada del constructor. Ver aclaración de §9 para revisión independiente.

## 9. Matriz académica y criterios de aceptación visual

| RF | Operación | DTO | Control esperado (futuro E2) | Éxito | Error | Criterio visual |
|---|---|---|---|---|---|---|
| RF-01 | registrarVehiculo | SolicitudRegistro, ErrorCampo, Resultado | Formulario de cinco campos | OK, vehículo normalizado | DATOS_INVALIDOS, PLACA_DUPLICADA, COLA_LLENA | Todos los errores junto al campo, orden estable; conservar entrada al fallar |
| RF-02 | registrarVehiculo, obtenerEstado | EstadoPatio, CeldaArreglo | Botón registrar, indicadores y tabla | Inserción al final, cantidad+1 | COLA_LLENA sin cambios | Ocupación/libres se actualizan; no desplazar celdas |
| RF-03 | llamarSiguiente, consultarFrente | Resultado<Vehiculo>, RegistroAtencion | Llamar siguiente, frente, tabla/historial | FIFO y liberación | COLA_VACIA | Retirado aparece en historial; celda liberada se distingue |
| RF-04 | obtenerEstado, buscarPorPlaca | EstadoPatio, ResultadoBusqueda | Indicadores, búsqueda, vista física y FIFO | Índice físico/turno y banderas | DATOS_INVALIDOS / NO_ENCONTRADO | FRENTE/FIN/ÚLTIMO simultáneos visibles; vacío/lleno distinguibles; orden físico separado de FIFO |
| RF-05 | pasos de SimuladorPatio; cargarDatosDemostracion como preparación | EventoSimulacion, TipoEvento, Resultado<Integer> | Iniciar/pausar/paso, semilla, cargar datos | Evento efectivo y reutilización | Lleno/vacío/duplicado/agotamiento | Un tick=un intento; mostrar rechazo sin inventar movimiento; CP-02 reutiliza índice0 |
| RF-06 | reiniciar, generarReporte | Resultado<Void>, ReporteAtendidos | Confirmación, capacidad, historial y reporte | Reset limpio o reporte cronológico | CAPACIDAD_INVALIDA | Cancelar no llama servicio; error conserva vista e historial; reporte vacío legible |

Todos los paneles se repintan desde el **mismo** Resultado.estado; no mezclar
snapshots de distintas llamadas. La tabla de historial se actualiza mediante
generarReporte después de atender/reset; obtenerEstado sólo da totalAtendidos.
UI puede convertir las copias en ObservableList para presentación. No almacena
negocio alternativo ni modifica objetos internos. Mensaje visible: simulación
académica, no controla equipos físicos, accesos ni seguridad real.

Cobertura documental no equivale a cumplimiento gráfico: la rúbrica mantiene
30 puntos estructura/invariantes, 25 operaciones, 15 UI, 15 pruebas, 10 arquitectura,
5 demostración/complejidad. Dataset15 cubre mínimo12, pero casos inválidos, estados
diversos y demostración de5–8 minutos aún requieren evidencias posteriores.

## 10. Auditoría y aprobación

Checklist contractual: firmas y paquetes aprobados; nulos/valores
especiales; errores ordenados; precedencia con condiciones concurrentes; reset
atómico; casos c=1/3/20; carga repetida; cursor agotado/rechazado; PRNG separado;
copias defensivas; igualdad por contenido; complejidad de snapshot e historial.

La implementación deberá mantener O(c) para construir estado. Para resolver
definitivamente la tensión entre validación exhaustiva de DTO y costo lineal,
la propuesta es: constructor valida rangos, índices, banderas y correspondencia
por todos los campos en O(c); **unicidad de placas es obligación del servicio**
y sus tests, no un barrido cuadrático adicional del constructor. Esta precisión
aplica a la regla de EstadoPatio en §3 y queda incluida en la aprobación conjunta.

Validaciones reales: ESTADO_PROYECTO §15 y trazabilidad M04_HF01. Interfaces/DTO
materializados no equivalen a servicio/simulador implementado. Auditoría original
M04-AUD01: APPROVED WITH CONDITIONS; sus100000 operaciones pertenecen a un arnés
externo, no a pruebas versionadas. Revisión técnica aceptada y aprobación conjunta confirmada por el director. Merge y etiqueta autorizados; su resultado se registra en ESTADO_PROYECTO.

| Revisión | Estado |
|---|---|
| Auditoría independiente M04-AUD01 | Realizada, APPROVED WITH CONDITIONS |
| Revisión final M04-HF01 | Aceptada por supervisión arquitectónica y director |
| Aprobación E1 y E2 | Confirmación conjunta escrita del director; no revisiones individuales de GitHub |
| Integración/contrato-v1.0 | Autorizadas expresamente; verificar ejecución |
No se presupone compatibilidad de cambios futuros: modificar firmas/campos o
semántica tras aprobación requiere PR revisado por ambos; después de M08 sólo
cambios aditivos compatibles. Cambios incompatibles requieren versión mayor.
