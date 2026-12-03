# Entrega documental M13

## Actualización confirmada durante M15-A

El director confirmó Universidad Latina de Costa Rica, Ingeniería en Sistemas,
Estructuras de Datos, profesor Leandro Arturo Castillo Rivera, III cuatrimestre
de 2026 y Proyecto Práctico 03: DockFlow Premium. Los integrantes son Alejandro
Marin, Christopher Phillips y Allison Valeria Sancho, en ese orden por apellido.
La fuente Markdown, los créditos y Acerca de DockFlow incorporan estos datos.
Se omite el grupo: no está confirmado y el enunciado no lo exige.

La nueva versión privada se abrió y exportó mediante Word: DOCX y PDF conservan
exactamente cinco páginas. Se renderizaron y revisaron las cinco páginas, sin
recortes, tablas incompletas ni imágenes deformadas; no quedan marcadores
`[completar]` en el documento técnico. Se preservan las evidencias históricas M12.
La atribución individual detallada y las aceptaciones humanas siguen pendientes.
Los apartados siguientes conservan el estado histórico de M13/M14 y no sustituyen
esta actualización de datos confirmados.

Fecha de revisión: 2026-12-03. **M13 READY WITH CONDITIONS**: documentos preparados
para revisión humana; no constituye aceptación docente, cierre de M08 ni auditoría M14.

## Archivos públicos

- [DOCUMENTO_TECNICO.md](DOCUMENTO_TECNICO.md): fuente del documento de cinco páginas.
- [MATRIZ_PRUEBAS.md](MATRIZ_PRUEBAS.md): matriz editable, esperado/obtenido y límites.
- [diagramas/](diagramas/): dos diagramas conceptuales propios, PNG y SVG editable.
- [Evidencias](../evidencias/README.md): 15 capturas intactas, manifiesto y extracto de resultados.
- [generar_documento.py](generar_documento.py): autoría DOCX desde Markdown con python-docx y Pillow; no es código productivo ni dependencia Maven.

## Entrega privada para revisión

`DockFlow-Documento-Tecnico.docx` y `DockFlow-Documento-Tecnico.pdf` se entregan al
director fuera del repositorio, junto con el paquete de revisión. Contienen campos
nominales identificados para completar; no se han inferido nombres de cuentas,
rutas personales o identificadores Git. Mantener fuera de Git la versión con datos
personales hasta obtener consentimiento. No se publica el original del profesor,
el ZIP M12 completo, UI-AUD01 ni las hojas de contacto privadas.

El documento completo ocupa **cinco páginas**, sin portada ni anexos adicionales.
El enunciado §8 exige 3–5 y no aclara exclusiones; se aplica la interpretación
conservadora. La matriz extensa y las 15 capturas se entregan como complementos
separados, cuya admisión debe confirmar el docente. La figura 3 del documento
contiene una captura real; las figuras 1 y 2 son diagramas conceptuales.

## Fuentes y verificación

Se leyeron el enunciado original íntegro, README, ARCHITECTURE, BUILD, TESTING,
contrato, UI_REQUIREMENTS, ROADMAP, MATRIZ_TRAZABILIDAD, REGISTRO_RIESGOS,
ACEPTACION_GRAFICA_M12 y M14_AUDIT_BRIEF. Se contrastaron motor, servicio,
historial manual, simulador, DTO y las veinte clases de la interfaz definitiva.
El enunciado no identifica nominalmente estudiantes/docente; CREDITOS.md tampoco
confirma sus nombres. Universidad y curso se corroboran en README/CREDITOS.

Base documental: main `46fd63064e2fd6a9267f5d227778b7778d11d57b`, que integra PR #14
y candidato `d9f4c79b85beed0761495eb25a9f5f4d483d750b`. Core, UI, POM y contrato
son idénticos entre esos dos commits. La CI real del merge
[47185196613](https://github.com/La-Gallada/DockFlow/actions/runs/47185196613)
concluyó satisfactoriamente en Windows y Linux. La CI del PR documental se
consulta separadamente en sus checks; no se atribuyen sus resultados al candidato M12.

Se verificaron SHA-256 de las 212 capturas y archivos declarados en el manifiesto
privado. Se inspeccionó todo el conjunto en hojas de contacto y la selección a
resolución original. Las 297 líneas PASS y cero FAIL proceden del registro real,
no de repetir las pruebas en M13. Las capturas públicas suman 7 851 163 bytes.

Pseudocódigo cotejado con los métodos reales; inserción/extracción básicas O(1),
búsqueda O(n), servicio con snapshots O(N), entrada cruda O(L), historial manual
O(h) y reporte O(h+T). El verificador de invariantes es diagnóstico y no se llama
en cada operación básica. No se ha simplificado el servicio completo a O(1).

La apertura y exportación del DOCX se verificaron mediante Microsoft Word 16 local:
cinco páginas. No había LibreOffice incluido disponible en el runtime Windows;
se utilizó el procesador instalado, sin subir archivos a servicios externos.
El PDF se abrió, contó y renderizó con bibliotecas del runtime; se revisaron las
cinco páginas completas, tablas, imágenes, índices, pseudocódigo y numeración.
La fuente y los metadatos no contienen rutas personales. La paginación puede variar
al editar nombres o abrir el DOCX en otro procesador: volver a exportar y revisar.

## Regeneración de la versión editable

Ejecutar con herramientas de autoría disponibles, sin cambiar POM:

```text
python docs/tecnico/generar_documento.py --salida <directorio-privado> --fuentes <directorio-con-Segoe-UI>
```

La carpeta de fuentes debe contener `segoeui.ttf` y `segoeuib.ttf`. El generador
produce DOCX y actualiza los diagramas a partir de sus primitivas; después se debe
exportar a PDF y revisar todas las páginas. No contiene rutas personales fijas.

## Condiciones pendientes

- R-12: aceptación docente del historial auxiliar basado en arreglos manuales.
- R-13: confirmación de interpretar «modelo de nodos» como celdas del arreglo.
- Completar estudiantes, docente, grupo y periodo; confirmar créditos y consentimiento.
- Revisión humana del documento y de las capturas; no inventar aceptación de E2/Val.
- Aceptación humana M08 y revisión visual M11/M12 continúan pendientes según el registro.
- 57 advertencias del ensayo JavaDoc `-private`: límite documental adicional, no regresión funcional.
- M14 y M15 no ejecutados; sin certificación GUI Linux ni calificación oficial.

La rama documental no modifica funcionalidades, contrato, dependencias ni etiquetas.
El PR se deja abierto para revisión; no se autoriza ni ejecuta merge desde M13.

## Continuidad M14-HF01

Las 15 capturas, sus hashes y el candidato M12 se conservan intactos. Las nuevas
capturas del foco y corridas M14-HF01 forman un paquete privado independiente;
véase AUDITORIA_FINAL.md en planning. El documento nominal privado se regenera
con los tres nombres confirmados; docente, grupo y periodo permanecen pendientes.
La autorización pública de nombres se limita a CREDITOS.md y Acerca de DockFlow.
