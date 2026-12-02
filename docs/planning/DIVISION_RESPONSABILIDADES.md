# División de responsabilidades

## 1. Roles

| Rol | Responsabilidad |
|---|---|
| **Director del proyecto** | Aprueba milestones, decisiones abiertas, cambios de contrato, pushes y configuración remota. |
| **E1 — Backend** | Motor algorítmico, arquitectura, infraestructura Maven, servicios, validaciones, simulador, datos de demostración, pruebas automatizadas, CI y consolidación técnica. |
| **E2 — Interfaz gráfica** | Diseño e implementación JavaFX: vistas, FXML (si se usa), CSS, controladores, experiencia de usuario, accesibilidad y capturas. |
| **Autor original** | Autor de la implementación del ZIP. Identidad formal pendiente de confirmación; en el código aparece el identificador `alejandro` como paquete y `groupId`. |

## 2. Reglas para agentes de IA

- Los agentes que trabajen para E1 **no** implementan vistas gráficas, FXML, hojas CSS ni controladores de producción.
- Pueden preparar únicamente la infraestructura Maven de `dockflow-ui` (pom, plugin, propiedades y estructura vacía de directorios) para que E2 trabaje.
- Ningún agente realiza commits, pushes, cambios de configuración remota ni de visibilidad sin autorización explícita del director en la orden del milestone.
- Ningún agente inventa nombres, correos, resultados de pruebas ni evidencias.
- Cada agente ejecuta un solo milestone por orden y se detiene al terminarlo.

## 3. Propiedad de archivos

| Ruta | Dueño | Puede modificar | Revisión requerida |
|---|---|---|---|
| `CentroDistribucionColaCircular/**` (importación original, hasta M03) | Autor original | Nadie (sólo `git mv` en M03) | Director |
| `pom.xml` (padre), `mvnw`, `mvnw.cmd`, `.mvn/**` | E1 | E1 | E2 |
| `dockflow-core/**` | E1 | E1 | E2 (si afecta el contrato) |
| `dockflow-ui/pom.xml` | E1 crea en M03; E2 desde M09 | E1 hasta M08; E2 después | el otro estudiante |
| `dockflow-ui/src/**` (Java, FXML, CSS, recursos) | E2 | E2 | E1 |
| `.github/workflows/**` | E1 | E1 | E2 |
| `docs/planning/CONTRATO_INTEGRACION_PRELIMINAR.md` y su versión final | Compartido | Ambos | **Ambos** |
| `README.md`, `.gitignore`, `.gitattributes`, `CODEOWNERS` | Compartido | Ambos | **Ambos** |
| `docs/planning/**` (resto) | Director / E1 | E1 | Director |
| `docs/tecnico/**` | Dividido | E1: estructura, pseudocódigo, invariantes, complejidad · E2: diseño de interfaz | Ambos |
| `docs/evidencias/**` | Dividido | E1: reportes de pruebas · E2: capturas | Ambos |

Defectos del backend detectados por E2 se reportan como *issue* o comentario de PR; E2 no edita `dockflow-core` directamente.

## 4. Secuencia de trabajo

1. **Fases I–II (M00–M08):** E1 lidera. E2 revisa y aprueba el contrato en M04 y puede prototipar visualmente en paralelo **sin integrar a `main`** y sin alterar la numeración oficial.
2. **M08 — BACKEND READY:** traspaso formal; E2 firma la aceptación.
3. **Fase III (M09–M12):** E2 lidera. E1 da soporte corrigiendo defectos del backend por PR sin romper el contrato.
4. **Fase IV (M13–M15):** trabajo conjunto según la tabla de propiedad.

## 5. Preservación y atribución

- El ZIP original se conserva fuera del repositorio, sin modificaciones (SHA-256 `8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971`).
- La importación fiel queda marcada con la etiqueta `original-import`.
- Los archivos originales conservan su contenido en ese commit; los movimientos se hacen con `git mv` en commits separados de los cambios funcionales.
- Los créditos del autor original quedan **pendientes de confirmación** y se registran en `CREDITOS.md` (M01). No se usa `--author` ni trailers con correo sin consentimiento explícito.
