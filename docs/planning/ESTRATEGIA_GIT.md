# Estrategia Git

## 1. Estado de partida (verificado el 2026-12-02)

- Repositorio local inicializado; rama `main` **sin commits**.
- Remoto `origin` = `https://github.com/La-Gallada/DockFlow.git`; `git ls-remote origin` no devuelve referencias (**remoto vacío**).
- Repositorio remoto **público** (dato del director). No se modifica la visibilidad; riesgo R-04.
- `core.autocrlf=true` en la configuración global de esta máquina.

## 2. Ramas

| Rama | Uso | Dueño |
|---|---|---|
| `main` | Estable; sólo recibe PR revisados (salvo la excepción de arranque) | — |
| `backend/mXX-descripcion` | Trabajo de E1 en un milestone | E1 |
| `ui/mXX-descripcion` | Trabajo de E2 en un milestone (o prototipado sin integrar) | E2 |
| `docs/mXX-descripcion` | Documentación de un milestone | según `DIVISION_RESPONSABILIDADES.md` |

- No se crea rama `develop`.
- Las ramas viven sólo lo que dura su milestone y se eliminan tras el merge.
- Nombres en minúsculas, con guiones, sin acentos. Ejemplo: `backend/m01-preservacion-original`.

## 3. Excepción de arranque (sólo M01)

Como el remoto está vacío, un PR no tiene rama base. Por eso:

1. El **único** commit que se hace directamente sobre `main` es el de la planificación M00 (`docs(m00): …`).
2. Todo lo demás de M01 se hace en `backend/m01-preservacion-original` y se integra por PR.

Esta excepción no se repite en ningún otro milestone.

## 4. Commits

- Formato: `tipo(mXX): descripción en español, en imperativo y minúsculas`.
- Tipos: `feat`, `fix`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`.
- Un commit = un cambio coherente. Los **movimientos de archivos** (`git mv`) van en commits separados de los cambios de contenido cuando sea viable, para que `git log --follow` conserve el historial.
- La autoría de cada commit es la de quien lo ejecuta con su configuración Git existente. **No** se usa `--author`, ni se inventan nombres o correos, ni se agregan trailers `Co-authored-by` sin consentimiento explícito de la persona.
- El cuerpo del commit referencia el milestone y, si aplica, el hallazgo (`H-xx`) o decisión (`DT-xx`).

## 5. Pull requests

- Uno por milestone (o por sub-entrega de un milestone grande).
- Requisitos para integrar:
  - CI en verde (desde M03).
  - Aprobación del otro estudiante; para archivos compartidos o el contrato, aprobación de **ambos**.
  - Descripción con: milestone, alcance, exclusiones respetadas, criterios de aceptación con su evidencia, pruebas ejecutadas con su resultado real.
- Tipo de merge:
  - **PR de M01: "Create a merge commit" obligatorio.** Nunca *squash* ni *rebase*, para que el commit etiquetado `original-import` quede en la historia de `main`.
  - PR que contengan commits de sólo `git mv` (M03): *merge commit* o *rebase merge*, nunca *squash*, para preservar la separación entre movimiento y contenido.
  - Resto de PR: *squash* permitido.

## 6. Etiquetas

| Etiqueta | Milestone | Significado |
|---|---|---|
| `original-import` | M01 | Importación fiel del código original. Anotada. **Nunca se mueve ni se elimina.** |
| `contrato-v1.0` | M04 | Contrato de integración aprobado por ambos. |
| `backend-v1.0` | M08 | BACKEND READY. |
| `v1.0` | M15 | Entrega académica. |

## 7. Reglas de protección

- Prohibido `git push --force` y `--force-with-lease` sobre `main` y sobre etiquetas.
- Prohibido reescribir la historia de `main` (rebase, amend, reset) una vez publicada.
- La protección de `main` en GitHub (PR obligatorio, CI requerida, sin force-push) y `CODEOWNERS` quedan **pendientes** hasta confirmar los usuarios de GitHub de E1 y E2 y los permisos de administración (DT-33). Mientras tanto, estas reglas se aplican por disciplina y revisión.

## 8. Finales de línea

- M01 importa el código original **sin normalizar**: el `git add` de la importación se ejecuta con `git -c core.autocrlf=false add …` para que los blobs sean byte-idénticos al ZIP (verificable por SHA-256).
- M02 introduce `.gitattributes` (`* text=auto eol=lf`, scripts `.cmd`/`.bat` con `eol=crlf`) y un commit **separado** de renormalización (`git add --renormalize .`) que sólo cambia finales de línea.

## 9. Archivos que no se versionan

`target/`, `*.class`, `*.jar` generados, `*.lst` de `maven-status`, configuraciones de IDE (`.idea/`, `*.iml`, `.vscode/`, `nbproject/`, `nbactions.xml`, `.classpath`, `.project`, `.settings/`), archivos del sistema (`.DS_Store`, `Thumbs.db`), logs y el ZIP original.

## 10. Operaciones remotas

Push, creación de PR, configuración de protección de rama, CODEOWNERS y cambios de visibilidad requieren **autorización explícita del director** en la orden del milestone correspondiente.
