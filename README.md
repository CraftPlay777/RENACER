# RENACER — campaña de bienestar de 4 meses

Aplicación Android nativa ligera (Java, sin dependencias externas) y plan personal para el período **1 de diciembre de 2026 a 1 de abril de 2027**.

## Incluye
- Panel de campaña y etapa según fecha.
- Cuatro misiones diarias: movimiento, fuerza, alimentación y confianza.
- XP persistente y registro diario local.
- Recordatorios diarios de mañana y tarde (por defecto 08:00 y 17:00).
- Configuración de horarios dentro de la app.
- Reprogramación de recordatorios al reiniciar el teléfono.
- GitHub Actions para compilar el APK debug.

## Compilar con GitHub Actions
1. Creá un repositorio nuevo llamado `RENACER` en GitHub.
2. Subí el contenido de este proyecto a la rama `main`.
3. Abrí la pestaña **Actions**.
4. Ejecutá **Build RENACER APK** con `Run workflow` (o hacé un push).
5. Descargá el artefacto `RENACER-debug-apk` al finalizar.

No necesita keystore para instalar la versión debug. Para publicar una versión release habría que configurar firma.

## Compilar localmente
Requiere JDK 17 y Gradle 8.9:
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Recordatorios
Los valores iniciales son 08:00 y 17:00, editables desde la app. Android puede retrasar alarmas inexactas por ahorro de batería. En Android 13 o posterior se solicita permiso para notificaciones. Si se fuerza la detención de la app desde Ajustes, Android puede pausar sus alarmas hasta que se vuelva a abrir.

## Plan RENACER — 1 dic 2026 a 1 abr 2027

### Principios
- No hay dietas extremas, ayunos impuestos, pesajes diarios ni ejercicios para compensar comidas.
- La meta es mejorar fuerza, resistencia, energía, confianza y libertad cotidiana.
- Descansar o adaptar una misión es válido.
- No se puede elegir de qué zona se pierde grasa; fortalecer abdomen y piernas no elimina grasa localizada.
- Dolor, mareo o falta de aire inusual son señales para detenerse y descansar.

### Etapa 1 — El refugio (1–31 diciembre)
**Objetivo:** crear regularidad sin agotamiento.
- Fuerza en casa 2 días por semana: sentadilla a silla, flexiones contra pared, puente de glúteos y dead bug, 1–2 series cómodas.
- Caminatas suaves de 10–20 minutos, 3–5 días por semana, según tolerancia.
- Practicar una pausa antes de comer por costumbre: ¿tengo hambre, sed, aburrimiento o simplemente es el horario? Si hay hambre, comer.
- Una misión de confianza privada: probar una prenda que te guste en casa sin inspeccionar el cuerpo.

### Etapa 2 — El explorador (1–31 enero)
**Objetivo:** aumentar gradualmente el movimiento y explorar.
- Fuerza 2–3 días no consecutivos por semana.
- Caminatas de 15–25 minutos o bicicleta tranquila en lugares conocidos, con casco y condiciones seguras.
- Una salida breve elegida por gusto, no para quemar calorías.
- Probar una remera de corte cómodo fuera de casa si te sentís preparado.

### Etapa 3 — Nuevos horizontes (1–28 febrero)
**Objetivo:** desarrollar resistencia y autonomía.
- Mantener fuerza 2–3 días por semana, ajustando repeticiones de a poco.
- Alternar bicicleta y caminatas; aumentar duración gradualmente, no distancia por obligación.
- Elegir una actividad social o paseo que antes evitabas.
- Practicar sentarte y moverte sin tirar de la remera repetidamente; empezar en situaciones de baja ansiedad.

### Etapa 4 — Libertad (1–31 marzo)
**Objetivo:** consolidar hábitos que puedan continuar.
- Mantener una combinación sostenible de fuerza, caminatas y bicicleta.
- Elegir ropa por comodidad y gusto, no solo por cuánto oculta.
- Revisar qué hábitos te dan energía y cuáles necesitás adaptar.
- Preparar una rutina de mantenimiento para después de la campaña.

### Cierre — 1 abril
Registrar tres logros físicos, tres momentos de confianza y tres hábitos que quieras conservar. No se evalúa el éxito por un número de la balanza ni por una medida abdominal.

## Alimentación cotidiana: guía flexible
- **Guiso:** disfrutalo; si se puede, sumá verduras y alguna proteína (carne, huevo o legumbres).
- **Arroz o fideos:** acompañá con huevo, legumbres, pollo u otra proteína y verduras cuando haya.
- **Arroz con tomate y cebolla:** buena base; agregá una fuente de proteína para que sea más completo.
- **Pan:** no está prohibido. Servite una cantidad que disfrutes y observá si realmente querés más; no hace falta eliminarlo.
- **Al llegar del colegio:** si tenés hambre, comé una comida o colación suficiente. Si no tenés hambre, no es obligatorio comer por rutina; tampoco te restrinjas si el hambre aparece después.
- Tomá agua regularmente y evitá reglas rígidas o culpa por comer.

Si la preocupación por el cuerpo te hace evitar actividades, cambiar de postura para esconder el abdomen o revisar la ropa constantemente, puede ser útil trabajar esto con un profesional de salud mental. El acompañamiento psicológico puede avanzar en paralelo al ejercicio.

## Importante sobre esta primera versión
Esta es una base funcional inicial: panel, misiones, XP y recordatorios. Todavía no incluye sincronización en la nube, mapas GPS, registro detallado de comidas ni estadísticas avanzadas. Los datos quedan en el teléfono.
