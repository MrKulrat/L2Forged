```markdown
# GEMINI.md — Project Context

## Stack
- **Frontend:** N/A (Servidor de juego Lineage 2 / herramientas Swing/Java en `tools/dashboard` si aplica)
- **Backend:** Java 25 (JDK 25, L2jMobius - Essence Forged in Battle 591)
- **Estado / IPC:** Red TCP/IP binaria (paquetes L2 LoginServer / GameServer) + MySQL/MariaDB (JDBC)
- **Estilos:** N/A
- **Lint / Formateo:** Eclipse JDT (`org.eclipse.jdt.core.javabuilder`)
- **Testing:** Sin framework de tests automatizados configurado en `build.xml` (verificación por compilación Ant `javac`)

## Arquitectura
- **Contexto Pesado Local:** `bin/`, `../build/`, `dist/libs/*.jar`, logs y dumps. No indexar.
- **Estructura del Workspace (`Essence_ForgedInBattle_591`):**
  - `java/`: Código fuente Java principal (LoginServer, GameServer, `tools/dashboard`, etc.).
  - `dist/`: Datapack, librerías (`dist/libs/`), configuraciones y datos del servidor.
  - `launcher/`: Scripts/lanzadores del servidor.
  - `tools/`: Utilidades y `db_installer`.
  - `bin/`: Clases compiladas localmente por Eclipse.
- **Decisiones clave:**
  - Compilación con Apache Ant (`build.xml`) hacia `../build/bin` y empaquetado en `../build/dist/libs/` (`LoginServer.jar`, `GameServer.jar`, etc.).
  - Requiere JDK 25 y Ant >= 1.8.2.

## Convenciones
- **Lenguaje:** Java 25 (`source="25"`, `target="25"`, `encoding="UTF-8"`).
- **Imports:** Gestionados por Eclipse JDT.
- **Formato / Lint:** Eclipse JDT (`org.eclipse.jdt.core.javabuilder`).
- **Generación de Código:** Archivos compilados en `bin/` y `../build/` NO deben editarse manualmente. Regenerar vía Ant.

## Comandos
- **Install:** `N/A` (dependencias `.jar` incluidas en `dist/libs/`)
- **Dev:** Ejecutar desde `launcher/` o Eclipse
- **Build:** `ant` (ejecuta `build.xml`, target por defecto `cleanup` tras `compile` y `jar`)
- **Test:** `ant compile` (verificación de compilación)
- **Lint / Typecheck:** `ant compile`
- **Fix & Doc:** `ant compile` + actualización en Vault (`D:\App-Pensadero\Pensadero\Pensadero\L2_Essence_Dev`)

## 3. Operaciones del Executor (MCP Only)
> ⚠️ REGLA: El Planner NO usa comandos shell directamente. Solo invoca estas herramientas.

- **read_file:** Leer archivos específicos (máx 50 líneas por llamada).
- **write_file:** Aplicar cambios de código vía instrucción atómica.
- **run_tests:** Ejecutar suite de tests asociada al archivo modificado.
- **log_fix:** Actualizar Vault Obsidian con metadatos del fix.
    - Params: `{file_path, action_type, status, impact}`
    - Reemplaza completamente cualquier comando shell de logging.

## 4. Comandos de Referencia (Solo para run_tests)
> Estos comandos son SOLO parámetros internos para la herramienta `run_tests`.
> El Planner NUNCA los escribe en el chat.

- **Test Suite:** `ant compile`
- **Lint:** `ant compile`
- **Build:** `ant`

## Restricciones
- **No datos sensibles/privados en commits:** Prohibido incluir claves, credenciales, dumps de DB, arte privativo o código desensamblado. Mantener archivos sensibles en `.gitignore`.
- **Abstracción de Entornos:** No nombrar targets externos o aplicaciones de terceros específicas en el código fuente. Usar interfaces genéricas o `"the target"` para referenciarlas.
- **Referencias Internas:** Nombres de entidades, flags o entidades del dominio deben referenciarse con constantes/enum internos (`known::*` o similar), nunca como strings planos (validado por guard de tests).
- **Tests sin Dumps:** Cualquier test que requiera entorno de ejecución o datos externos debe usar mocks o dev-dumps locales y retornar temprano si no están disponibles (no hacer panic en CI).
- **No editar archivos autogenerados:** Si cambia una definición de esquema o interfaz, regenerar los archivos dependientes ejecutando los comandos oficiales.