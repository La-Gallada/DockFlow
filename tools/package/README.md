# Distribución Windows de DockFlow Premium

M15-A genera una imagen portable Windows x64, versión de candidato `1.0.0`.
No crea instalador, release ni etiqueta Git. El lanzador requiere las carpetas
`app` y `runtime`; no es un ejecutable autónomo de archivo único.

## Construcción

Requisitos: Windows x64, PowerShell 7, Git, JDK 21 completo con jpackage/jlink,
Maven Wrapper del repositorio y las dependencias declaradas. La primera resolución
Maven puede necesitar Internet. JavaFX permanece en 21.0.13.

Desde la raíz, con `JAVA_HOME` apuntando al JDK:

```powershell
./tools/package/package-windows.ps1 -OutputDirectory '<directorio-privado-nuevo>'
```

También acepta `-JavaHome` y `-MavenRepository`. La salida debe ser nueva: el script
no borra resultados anteriores. Dentro del repositorio sólo admite una subcarpeta
de `target`; es preferible una ubicación privada externa. La limpieza es manual,
tras conservar las evidencias necesarias y comprobar el directorio a eliminar.

El proceso ejecuta `clean verify` del reactor, instala core para resolver la
dependencia interna y copia las dependencias de runtime. Selecciona exclusivamente
los JAR Windows de JavaFX base, graphics y controls. No cambia POM ni versiones.
La verificación independiente de core y la sonda gráfica son controles separados.

`jlink` incluye java.desktop, java.logging, java.xml y jdk.unsupported, con sus
dependencias transitivas. El runtime no incorpora comandos de desarrollo,
cabeceras ni páginas de manual. Se conservan los avisos legales del JDK.
El manifiesto registra el proveedor y versión mediante el archivo `release`.

El proyecto conserva su organización Maven no modular. Core/UI permanecen en el
classpath; los módulos oficiales JavaFX se resuelven desde `$APPDIR/modules`
con `--add-modules=javafx.controls`. La clase principal sigue siendo
`cr.ulatina.dockflow.ui.DockFlowApplication`; no se añade otro launcher ni sesión.
El ICO existente se entrega a jpackage. Los demás recursos viajan en el JAR UI.

## Salidas

```text
<salida>/
  build/                       registros, JAR y runtime de construcción
  portable/DockFlow/
    DockFlow.exe
    app/
    runtime/
    LEEME.txt
  DockFlow-1.0.0-windows-x64.zip
  DockFlow-1.0.0-windows-x64.zip.sha256
  manifest-package.json
  metrics.json
```

El manifiesto identifica HEAD, estado modificado del árbol y SHA-256 de cada
archivo. Un paquete con `working_tree_dirty: true` es experimental: su contenido
no queda identificado únicamente por el commit. Los resultados finales deben
registrar el candidato realmente empaquetado y probado. No versionar estos
binarios ni publicar automáticamente el ZIP privado.

Para usarlo, extraer el ZIP completo y abrir DockFlow.exe. No requiere Java,
JavaFX, Maven, Git ni conexión a Internet en el equipo de destino. No necesita
privilegios administrativos. Al no tener firma comercial, Windows puede mostrar
avisos de firma o reputación; no desactivar protecciones. Una prueba aislada en el
equipo de desarrollo no certifica compatibilidad en una máquina limpia.

Las pruebas JUnit, sonda JavaFX, pruebas del lanzador y CI se registran por separado.
El éxito de jpackage por sí solo no acredita funcionamiento de la distribución.
Consultar LEEME.txt para el uso y la demostración académica.

Referencias oficiales: [jpackage de JDK 21](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html)
y [opciones de aplicación](https://docs.oracle.com/en/java/javase/21/jpackage/support-application-features.html).

Para candidatos Motion Edition puede indicarse `-AppVersion 1.1.0`.
El valor predeterminado sigue siendo 1.0.0. Usar un OutputDirectory nuevo y privado;
no sobrescribir las distribuciones estables. M16 es un candidato de revisión,
no la entrega final Motion Edition ni una etiqueta Git.

## Motion Edition 1.1.0

Construcción final: `./tools/package/package-windows.ps1 -OutputDirectory <directorio-nuevo> -AppVersion 1.1.0`. Se preserva la versión histórica M15; el valor predeterminado del script pasa a 1.1.0 sin cambiar los POM ni dependencias. Java Sound utiliza java.desktop, ya incluido en jlink. El paquete conserva cinco WAV y los avisos legales del runtime/JavaFX.

Contenedores de entrega compactos: App, Src, Docs y Evidencias. No anidar ZIP adicionales. Extraer en una carpeta corta y conservar todos los paquetes Java. El lanzador sin firma queda pendiente de validación nativa en equipo autorizado si Smart App Control lo bloquea. No cambiar ni eludir políticas de seguridad.
