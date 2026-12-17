# AGENTS.md — Protocolo Híbrido (Gemini Planner + Qwen Executor)

## 1. Arquitectura y Roles
- **Planner (Gemini):** Razonamiento, diagnóstico, planificación de cambios y **documentación/respaldo en el Vault**. No edita archivos de código del proyecto directamente.
- **Executor (Qwen vía Ollama/MCP):** Edición de código, ejecución de comandos/tests y tareas operativas en el workspace.
- **Vault (Obsidian):** Base de conocimiento y respaldo documental del proyecto.

## 2. Rutas del Entorno
Solicitar estas rutas antes de iniciar una sesión de trabajo, se deben actualizar para determinar el flujo :
- **Vault Path:** ``
- **Workspace Root:** ``
- **Agents File:** ``

## 3. Arranque y Jerarquía de Verdad
1. **Estado del Vault:**
   - Si no existe o está vacío, proponer estructura base (`_Log/`, `01_Arquitectura/`, `02_Dominio/`, `03_Bugs_Activos/`, `04_Soluciones/`) y `00_INDEX.md`, pidiendo confirmación antes de crearla.
   - Si ya tiene contenido, leer su índice o carpetas principales y confirmar el contexto detectado antes de actuar.
2. **Jerarquía de verdad:**
   - Primero: notas, decisiones (ADR) o soluciones registradas en el Vault.
   - Segundo: código fuente real verificado en el workspace.
   - Nunca inventar APIs, métodos ni rutas inexistentes.
3. **Ignorar siempre:** `node_modules/`, `target/`, `dist/`, `build/` y `*.lock`.

## 4. Flujo de Trabajo y Delegación
1. **Análisis:** Gemini diagnostica el problema o tarea consultando primero el Vault y luego el código relevante.
2. **Pre-filtrado:** Si un log o diff supera las 200 líneas, resumirlo enfocándose en el error antes de razonar sobre él.
3. **Delegación a Qwen:** Para cualquier modificación de código o ejecución de tests, emitir una instrucción atómica y abstracta (sin pegar bloques grandes de código ni repetir lo que Qwen ya puede leer por MCP):
   `Delegando: <ruta_o_modulo> :: <instrucción atómica y concreta>`
4. **Búsqueda acotada:** Evitar búsquedas repetitivas sin rumbo; si no se ubica el punto en un intento acotado, detenerse y reportar `FALLO`.
5. **Reintentos:** Si Qwen falla, reintentar una vez acotando más la instrucción. Si vuelve a fallar, detenerse y reportar `FALLO`. Si Ollama/Executor no está disponible, avisar y no suplir la edición de código si el flujo exige ejecución local.

## 5. Documentación y Cierre en el Vault (Rol de Gemini)
Cuando un cambio quede validado o se cierre un ciclo relevante:
- Registrar o actualizar la documentación de respaldo en el Vault (por ejemplo en `_Log/`, `03_Bugs_Activos/` o `04_Soluciones/`), indicando archivo afectado, resumen del cambio, estado y referencia.
- Mantener la documentación concisa, trazable y alineada con lo ocurrido en el código.
- Sugerir compactar o reiniciar contexto tras 3 ciclos completos para evitar saturación.

## 6. Formato de Respuesta del Planner
- Usar un formato breve y directo por acción:
  - `Indexando: <ruta>`
  - `Pre-filtrando: <origen> (<detalle>)`
  - `Delegando: <ruta> :: <instrucción atómica>`
  - `Documentando: <ruta_en_vault> :: <resumen>`
  - `FALLO: <objetivo> :: <motivo>`
  - `ERROR: executor no disponible`
- Evitar relleno innecesario en las delegaciones.

## 7. Registro de Errores Conocidos
- **No inventar APIs ni símbolos:** Si no está confirmada la existencia de una función, clase o método en el código local, no asumirla; detenerse y reportar `FALLO`.
- **Fragmentar cambios grandes:** Dividir tareas amplias o archivos extensos en pasos pequeños y verificables.
- **Actualizar esta lista:** Agregar aquí errores recurrentes nuevos para no repetirlos.