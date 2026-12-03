# DockFlow: cola circular estática

Documento técnico universitario. Universidad Latina de Costa Rica, curso Estructuras de Datos. Proyecto práctico 03. Fecha de revisión: 3 de diciembre de 2026.

Equipo: tres integrantes confirmados; nombres autorizados en CREDITOS.md. Docente: [completar]. Grupo y periodo: [completar]. Identidad e implementación gráfica original: Val. Continuación Premium con Astra bajo dirección de E1; atribución individual adicional pendiente de confirmación.

## 1. Introducción y arquitectura

DockFlow simula la asignación de turnos de vehículos en un centro de distribución con espera limitada. Su objetivo es demostrar FIFO y reutilización modular mediante una cola circular construida manualmente. Registra placa ficticia, transportista, mercancía, hora de llegada y muelle solicitado; permite atender, buscar, simular, reiniciar y consultar un reporte. No controla equipos, accesos ni infraestructura real. El alcance procede del enunciado del profesor, apartados 3–8.

La solución utiliza Java 21, JavaFX 21 y Maven Wrapper. El padre Maven reúne dos módulos: dockflow-core contiene modelo, estructura, servicios, DTO y consola; dockflow-ui depende del core y construye la presentación. Es modularidad Maven, no un sistema de módulos JPMS. El core no depende de JavaFX.

![Figura 1. Diagrama conceptual de arquitectura, basado en el código.](diagramas/arquitectura.png)

El servicio valida las solicitudes y devuelve resultados con una instantánea defensiva del patio. La interfaz mantiene una sola pareja servicio/simulador y seis vistas persistentes: Registro, Arreglo circular, Simulación, Turnos, Historial y Configuración. Todas las operaciones se ejecutan secuencialmente en el hilo JavaFX. La navegación conserva la sesión; las colecciones de las tablas sólo presentan datos, nunca sustituyen el arreglo del motor.

La separación permite probar el algoritmo sin abrir ventanas. La UI muestra códigos y mensajes contractuales, confirma operaciones destructivas y obtiene el historial del servicio. Se preservan la contribución original de Val y la historia del proyecto. Fuentes: enunciado del profesor §3–8; ColaCircularVehiculos, GestorPatioLogistico y DockFlowApplication; contrato v1.0 §4–8; ACEPTACION_GRAFICA_M12 y manifiesto de evidencias. La matriz y capturas complementarias se entregan separadamente, sujetas a admisión docente.

<!-- salto de página -->

## 2. Modelo de celdas e invariantes

El almacenamiento principal es un Vehiculo[] de capacidad N, fija durante la vida de cada cola. FRENTE señala la próxima extracción; FIN, la siguiente inserción; cantidad = n distingue ocupación. El servicio admite N entre 1 y 20, recomendada 8; el constructor del motor sólo exige N positivo. Una celda libre contiene null. “Modelo de nodos” se interpreta aquí como celdas indexadas: no existen enlaces ni una lista enlazada. Esta interpretación requiere confirmación docente (R-13).

![Figura 2. Diagrama conceptual: posiciones físicas, orden FIFO y reutilización del índice cero.](diagramas/arreglo-circular.png)

A, B, C y D representan vehículos, no placas de un solo carácter. En las pruebas gráficas corresponden a QA-001, QA-002, QA-003 y QA-004. Tras retirar A, B y C permanecen físicamente en 1 y 2. D ocupa 0; el orden lógico es B, C, D. No se desplazan los elementos restantes.

| Invariante | Interpretación |
|---|---|
| N > 0; 0 ≤ n ≤ N | Capacidad positiva y ocupación acotada. |
| 0 ≤ FRENTE, FIN < N | Los índices siempre pertenecen al arreglo. |
| FIN = (FRENTE + n) mod N | Inserción y extracción mantienen el recorrido modular. |
| Vacía ⇔ n = 0; llena ⇔ n = N | En ambos casos FRENTE = FIN; los índices solos no bastan. |
| ÚLTIMO = −1 si n = 0 | Si hay elementos, ÚLTIMO = (FIN − 1 + N) mod N. |
| FIFO[k] = arreglo[(FRENTE + k) mod N] | Para 0 ≤ k < n; las demás posiciones están libres. |

Estas propiedades se comprueban en el verificador diagnóstico del motor, usado por pruebas, y al construir EstadoPatio. El diagnóstico no se ejecuta en cada inserción o extracción básica. Los accesores copian los arreglos; la UI no recibe el almacenamiento mutable. El motor no usa colecciones de Java como sustituto de Vehiculo[]. La posición lógica comienza en cero; el turno mostrado comienza en uno.

<!-- salto de página -->

## 3. Operaciones y pseudocódigo

El siguiente pseudocódigo resume el motor real. La placa recibida por BUSCAR está normalizada previamente por el servicio. El motor retorna false, null o −1 según la operación; el servicio los traduce a resultados contractuales.

```text
ENCOLAR(v)
  si v = null: lanzar IllegalArgumentException
  si cantidad = N: retornar false
  arreglo[fin] ← v
  fin ← (fin + 1) mod N
  cantidad ← cantidad + 1
  retornar true

DESENCOLAR()
  si cantidad = 0: retornar null
  v ← arreglo[frente]
  arreglo[frente] ← null
  frente ← (frente + 1) mod N
  cantidad ← cantidad − 1
  retornar v

CONSULTAR_FRENTE()
  si cantidad = 0: retornar null
  retornar arreglo[frente]

BUSCAR(placa)
  si placa = null o placa está vacía: retornar −1
  para k desde 0 hasta cantidad − 1:
    i ← (frente + k) mod N
    si arreglo[i].placa = placa: retornar i
  retornar −1
```

REINICIAR pertenece al servicio y reemplaza la cola; no redimensiona un arreglo ocupado ni conserva sus vehículos. La UI confirma previamente y pausa el automático.

```text
REINICIAR(capacidad)                     // servicio
  si capacidad < 1 o capacidad > 20:
    retornar CAPACIDAD_INVALIDA con snapshot actual
  nuevaCola ← ColaCircularVehiculos(capacidad)
  nuevoHistorial ← HistorialAtenciones()
  cola ← nuevaCola; historial ← nuevoHistorial
  retornar OK con snapshot vacío
```

El constructor inicia frente = fin = cantidad = 0. El método limpiar() del motor, distinto del reinicio del servicio, recorre las N posiciones y las pone en null. Registrar valida todos los campos antes de comprobar duplicados y luego capacidad. Un rechazo conserva cola e historial. La garantía de reinicio válido es de negocio, no recuperación ante agotamiento de memoria de la JVM.

<!-- salto de página -->

## 4. Complejidad y decisiones técnicas

Se distinguen N (capacidad), n (vehículos presentes), h (atenciones), L (longitud de la entrada cruda) y T (longitud del reporte). Las cotas no ocultan recorridos por el hecho de que la UI limite N a 20. Los textos aceptados están acotados por contrato.

| Operación | Costo temporal y motivo |
|---|---|
| Motor: encolar, desencolar, consultar frente | O(1): acceso directo e índices modulares. |
| Motor: buscar por placa | O(n) con placas acotadas; recorrido FIFO. |
| Servicio: registrarVehiculo | O(L + n + N): validación, duplicados e instantánea. |
| Servicio: llamarSiguiente | O(N) amortizado; O(N + h) al expandir el historial. |
| Servicio: consultarFrente / obtenerEstado | O(N): incluye construcción y copias de la instantánea. |
| Servicio: buscarPorPlaca | O(L + n + N), incluida validación y copia de celdas. |
| Servicio: generarReporte | O(h + T); con campos acotados se expresa como O(h). |
| Servicio: reiniciar(N nuevo) | O(N nuevo); si rechaza, O(N actual) por el snapshot. |

El arreglo ocupa O(N); el historial auxiliar, O(h); una instantánea, O(N); el reporte, O(h + T). HistorialAtenciones utiliza RegistroAtencion[]: comienza con 16 posiciones y duplica manualmente su capacidad al llenarse. Añadir es O(1) amortizado, O(h) en una expansión. No es el motor de turnos, pero constituye una estructura adicional basada en arreglos cuya aceptación docente sigue pendiente (R-12).

Las copias defensivas y la validación de EstadoPatio recorren N posiciones; el arreglo FIFO copia n. Los accesores deben obtenerse una vez antes de iterar. Reiniciar reemplaza cola e historial; la liberación de los objetos anteriores depende posteriormente del recolector. La carga de demostración examina hasta 15 candidatos, valida y busca duplicados antes de insertar los seleccionados; no equivale a una inserción básica O(1).

El simulador consume 15 candidatos por ciclo; también consume una llegada rechazada. La misma semilla, estado inicial y secuencia reproducen los eventos. Un único Timeline llama pasoAleatorio una vez por tick, con pausa ante lleno, vacío o agotamiento; se detiene al cerrar. Reiniciar semilla restablece cursor y generador, conservando cola e historial. Reiniciar patio conserva el simulador. Reiniciar sesión aplica primero capacidad 8 y, sólo si resulta exitoso, semilla 42 y limpieza de la bitácora visual.

La capacidad fija hace explícitos lleno y vacío; la búsqueda lineal evita estructuras alternativas. El historial crece y el refresco de la UI genera reportes: su costo total puede depender de h, aunque una extracción básica sea O(1). No hay persistencia ni concurrencia de negocio. Un sistema logístico real necesitaría almacenamiento duradero, control de concurrencia, seguridad e integración física, fuera del objetivo académico.

<!-- salto de página -->

## 5. Pruebas, evidencia y conclusión

Resultados registrados del candidato M12 d9f4c79, integrado en main 46fd630: 429 JUnit aprobadas y 297 comprobaciones gráficas Windows aprobadas. Las 24 combinaciones de seis pantallas y cuatro resoluciones forman parte de la cobertura gráfica; no se suman como pruebas equivalentes. CI del merge 47185196613 aprobada en Windows y Linux; esto no certifica GUI Linux.

| Caso | Esperado y obtenido en la sonda JavaFX |
|---|---|
| CP-01 | N = 3: A, B, C aceptados; D rechazado sin mutación. PASS. |
| CP-02 | Sale A; D ocupa 0; FIFO B, C, D. PASS. |
| CP-03 | Salen B, C, D; cola vacía e historial A, B, C, D. PASS. |
| CP-04 | Cinco ciclos de llenado/vaciado; índices válidos y FIFO. PASS. |

![Figura 3. Captura real de CP-02: D en índice cero; B y C conservan sus posiciones.](../evidencias/capturas/04-cp02-reutilizacion.png)

M12 verificó vacío, duplicados, búsqueda, capacidades 1/3/8/20, reinicios, agotamiento y exportación. AST, autopruebas y Enforcer aprobados. JavaDoc pública/protegida: core sin advertencias; UI no incluida. El ensayo -private de core produjo 57 avisos documentales, sin regresión funcional. MATRIZ_PRUEBAS.md conserva estos resultados históricos; no son ejecuciones de M13/M14.

La evidencia confirma reutilización modular sin desplazamientos y separación entre almacenamiento y presentación. Quedan pendientes R-12/R-13, datos docentes, atribución detallada y aceptación humana.
