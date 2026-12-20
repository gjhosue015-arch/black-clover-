# Black Clover Grimoires — Forge 1.20.1

## Requisitos
- Minecraft 1.20.1
- Forge 47.2.0 (cualquier Forge 47.x compatible debe revisarse)
- Java 17
- Gradle wrapper recomendado: generarlo con `gradle wrapper` usando Gradle 8.x.

## Qué incluye
- Registro DeferredRegister de cinco grimorios.
- Perfil visual por hoja (paleta, intensidad, identificador de aura).
- Renderer procedural 3D con bloque de páginas, dos tapas, lomo, marco y glifo de hojas.
- BEWLR para renderizado de ítem; partículas client-side diferenciadas por grimorio.
- Estado cliente HIDDEN -> PAGE_SWEEP (9 ticks) -> READY al volver al slot.
- Tecla R y overlay radial de ocho nodos vacíos + barra de maná de demostración.

## Instalación
1. Copia el proyecto en un workspace Forge MDK 1.20.1.
2. Ejecuta `gradle genIntellijRuns` o `gradle genEclipseRuns`, luego `gradle runClient`.
3. La textura `assets/blackclover/textures/entity/grimoire_atlas.png` debe crearse en el pase artístico; hasta entonces el renderer usa geometría y color, pero la textura del atlas no estará presente.
4. El modelo JSON `builtin/entity` activa el BEWLR.

## Integración del loader
El registro y los eventos usan Forge 1.20.1. Si el proyecto real ya tiene un `@Mod` principal, fusiona `ModItems.ITEMS.register(modBus)` en ese constructor y no dupliques la clase `BlackClover`.

## Importante: alcance del scaffold
Esto es una base funcional de arquitectura, no un build certificado. Revisa los imports/eventos del workspace exacto y ejecuta Gradle para resolver cualquier ajuste de mappings o dependencias. El renderer actual dibuja volúmenes procedurales sin atlas UV final ni shader emissive real. Los efectos usan partículas vanilla como transporte visual inicial; el siguiente pase debe incorporar partículas propias, texturas, sonidos y shader de glow.
El render flotante se dibuja en RenderPlayerEvent.Post; para producción hay que cancelar/ocultar el render del ítem de mano en el pipeline de render del jugador y añadir render en mano izquierda/tercera persona, además de sincronización para jugadores remotos.
La interacción de nodos y hover queda expuesta como `GrimoireClientState.selectNode(int)`; conectar mouse ray/radial mapping en `RenderGuiOverlayEvent` o Screen. No hay hechizos ni ejecución de poderes.
## Carpetas previstas para el siguiente pase
- `client/shader/`: GLSL de glow, distortion y rune field.
- `client/sound/`: page flutter, mana hum, selector tick.
- `network/`: sincronización server-authoritative del grimorio equipado y selección.
- `data/`: capacidades/datos persistentes para afinidad, maná y progresión (sin implementar aún).

## Compilar el JAR en GitHub (sin instalar Java ni Gradle en tu PC)
1. Crea un repositorio vacío en GitHub.
2. Descomprime este ZIP y sube **el contenido** a la raíz del repositorio (no subas el ZIP como único archivo).
3. En GitHub abre la pestaña **Actions** y habilita workflows si GitHub lo solicita.
4. El workflow `Build Forge mod` se ejecuta al hacer push. También puedes iniciarlo desde Actions → Build Forge mod → Run workflow.
5. Cuando termine en verde, abre la ejecución y descarga el artefacto `blackclover-grimoires-forge-1.20.1`. Dentro estará el `.jar` compilado.

El workflow instala Java 17 y Gradle 8.8 automáticamente. Este paquete no incluye credenciales ni crea un repositorio remoto: para publicar archivos en tu cuenta de GitHub debes iniciar sesión y subirlos tú.
