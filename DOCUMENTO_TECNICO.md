# DRAGON BALL · Saiyan Edition (proyecto RetroPet 90)
Programación Móvil I · Proyecto individual · Java + Android Studio · 100 % offline

## Cómo abrir el proyecto
1. Android Studio → File → Open → carpeta `DragonBall`.
2. **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK = temurin-21** (o cualquier JDK 17–21). El proyecto usa Gradle 8.9, que no corre con JDK 25.
3. Sync y Run. SDK mínimo 24, compileSdk 34. (`app/build.gradle` incluye `kotlin-bom` para evitar el error de clases duplicadas de Kotlin.)

## Persistencia y tiempo real
- Cuentas locales (usuario + contraseña con hash SHA-256) → `Auth`. El avance se guarda por usuario en SharedPreferences (JSON) → `GameState.save/load`.
- Se guarda `lastUpdate`. Al abrir la app (y cada 3 s mientras está abierta) `applyTime()` recalcula minuto a minuto el tiempo transcurrido (máximo 3 días).

## Tasas de cambio por minuto (despierto)
| Indicador | Regla |
|---|---|
| Alimentación | -2.0 |
| Felicidad | -1.2 |
| Energía | -0.8 |
| Higiene | -1.0 |
| Salud | -1.5 si alimentación < 20 o higiene < 20; +0.5 si alimentación > 50, higiene > 50 y felicidad > 40 |

Dormido (1 min de descanso): energía +40, salud +10, alimentación -1, higiene -0.5, felicidad -0.3. Valores limitados a 0–100.
Caso obligatorio: con 80 de alimentación, tras 15 min cerrada la app muestra 50 sin pulsar nada.

## Estados (6)
Normal, Feliz, Triste, Enfermo, Dormido, Hambriento. Prioridad: dormido > enfermo (salud < 35 o higiene < 15) > hambriento (alimentación < 25) > triste (felicidad < 35) > feliz (felicidad ≥ 75, alimentación ≥ 50, energía ≥ 30) > normal. Cada estado cambia ojos, boca y globo de diálogo.

## Acciones (6) y restricciones
Alimentar (alimento en inventario), Jugar (energía ≥ 15, espera 6 s), Dormir (energía < 90), Bañar (jabón, higiene < 95), Curar (medicina, salud < 90), Entrenar (energía según gravedad, alimentación ≥ 15, espera 5 s). Todas modifican ≥ 2 estadísticas, dan retroalimentación visual (partículas, salto, globo) y sonora, y se guardan. Extra: tocar a la mascota da una caricia (+2 felicidad).

## Economía y niveles
11 objetos: 3 alimentos, 2 de cuidado, 6 decoraciones. Niveles (XP): 1→0, 2→50, 3→120, 4→220, 5→350. Desbloqueos: tienda, gravedad x10 (nivel 3), evolución (nivel 4), rivales (niveles 1–5) y opciones del editor de avatar.
Recompensa diaria con racha: 10 monedas + 5 por día seguido (máx. +30).

## Minijuegos (3) · cada victoria = 1 Esfera del Dragón
1. Memoria de las Esferas (10 de energía): 6 parejas, máximo 14 movimientos.
2. Orbes de Ki (15 de energía): 15 s, 10 aciertos para ganar.
3. Kamehameha (12 de energía): timing de 5 rondas cada vez más rápidas, 3 aciertos para ganar.
Todos guardan el mejor resultado y dan monedas y XP proporcionales.

## Combate (por turnos) y personajes
- Rivales: Krilin, Yamcha, Raditz, Piccolo, Vegeta, Freezer, Cell y Broly (desbloqueo por nivel). Pelear cuesta 20 de energía y exige salud ≥ 20.
- Vida del jugador = 80 + 20·nivel + salud/2. Ataque = (10 + 3·nivel + poder/20) · (1 + 2 % por personaje coleccionado), +25 % en forma Guerrero. Defensa = 4 + 2·nivel, +25 % en forma Sabio.
- Movimientos: Golpe (+15 ki), Defensa (reduce 60 % el daño recibido, +25 ki), Kamehameha (50 ki, x2), Genkidama (100 ki, x3.4), Semilla del Ermitaño (cura 40 %, gasta el objeto). 10 % de críticos.
- El rival golpea, se cubre o carga un ataque devastador (x2) que se puede amortiguar defendiendo.
- Victoria: monedas + XP, **+1 Esfera del Dragón** y el **personaje desbloqueado**. Derrota: salud -8, felicidad -10.
- Colección de personajes: se puede usar la apariencia de cualquier personaje desbloqueado como avatar.

## Los 3 retos
- **Habitación**: ventana con cielo según la hora real (día, tarde, noche), posiciones Pared / Izquierda / Derecha, 6 decoraciones; solo se equipa lo que se posee; se guarda.
- **Misiones**: 4 diarias (se reinician al cambiar de día) y 4 de logro; reclamo único por cumplimiento.
- **Evolución** (nivel 4): *Guerrero* = entrenamientos + minijuegos ganados + combates ganados vs *Sabio* = cuidados (alimentar, bañar, curar, dormir). Gana el mayor; en empate decide el promedio de bienestar (≥ 70 Sabio, si no Guerrero).
  - Guerrero → Super Saiyan: +50 % poder al entrenar, +25 % monedas en minijuegos, +25 % ataque.
  - Sabio → Ultra Instinto: necesidades bajan 40 % más lento, +25 % defensa.
  - Cada forma cambia cabello y aura, con evento de destello.

## Mecánicas exclusivas (Goku)
1. **Cámara de Gravedad** (x1, x5, x10): más gravedad = más poder de pelea (afecta el ataque en combate) y más gasto de energía/hambre.
2. **Esferas del Dragón**: 1 esfera por cada minijuego o combate ganado; con 7 Shenlong concede un deseo (restaurar todo, +300 monedas, +150 XP o un personaje).

## Editor de avatar
Piel, peinado (4), color de cabello, traje, accesorio (banda, scouter, gafas, cola saiyan), aura y nombre. Muchas opciones se desbloquean por nivel. Incluye botón aleatorio y sonido on/off.

## Alertas locales
Fin de descanso y necesidad crítica (alimentación, higiene o felicidad llegando a 20 con la app cerrada). Se pide el permiso de notificaciones en Android 13+.

## Diseño visual
- Nombre de la app: **Dragon Ball** (icono propio: esfera de 4 estrellas, vector adaptable).
- Pantalla de inicio con el logo animado y las 7 esferas orbitando; fondo animado en todas las pantallas (cielo nocturno, estrellas que titilan, estrellas fugaces y esferas fantasma).
- Medidor de las 7 Esferas del Dragón: las conseguidas brillan, las que faltan están apagadas; al llegar a 7 se invoca a Shenlong.
- Scouter con el nivel de poder que sube contando; barras de estadísticas animadas con pulso rojo en estado crítico.
- Habitación con ventana según la hora real; mascota con parpadeo, salto, aura, partículas y globo de diálogo.
- Evolución con cinemática (rayos de luz, anillo expansivo y destello). Combate con letreros VS / ¡PELEA! / K.O., proyectiles, números de daño y sacudida de cámara.

## Efecto 3D y texturas
- **Personajes con volumen:** cada pieza (cabeza, torso, brazos, piernas, botas, cabello) se dibuja con sombreado toon: contorno, luz a la izquierda, sombra a la derecha y abajo, y brillo superior. Tienen pliegues y camiseta interior en la tela, mechones de luz en el cabello, ojos con iris y reflejos, cejas, nariz y mejillas, y accesorios con volumen.
- **Esferas del Dragón** con forma esférica: capas de luz, reflejo especular, sombra de estrellas y resplandor.
- **Escena en perspectiva:** suelo de madera con fuga hacia el horizonte, alfombra, papel tapiz, zócalo y ventana; la mascota tiene sombra y **reflejo en el suelo**.
- **Parallax con el acelerómetro:** al inclinar el celular, las capas (fondo, suelo y mascota; en el combate cielo, montañas y luchadores) se mueven a distinta velocidad. También se mueven las estrellas del fondo.
- **Interfaz con relieve:** botones biselados con canto de profundidad y brillo que se hunden al presionar, tarjetas con sombra y borde luminoso, barras de estadísticas con efecto tubo y logo con letras extruidas en 3D.
