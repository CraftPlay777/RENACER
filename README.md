# RENACER v2
App Android nativa para la campaña 1 dic 2026 – 1 abr 2027.

## Vídeo del encabezado
El vídeo local no puede ser leído directamente por GitHub Actions desde el almacenamiento del teléfono. Copialo al proyecto antes de hacer push:
```bash
cd ~/Github/Apps/RENACER_v2
mkdir -p app/src/main/assets
cp /storage/emulated/0/Download/remember_dic.mp4 app/src/main/assets/remember_dic.mp4
ls -lh app/src/main/assets/remember_dic.mp4
```
Si falta el archivo, la app muestra una portada alternativa. Si supera 100 MB, comprimilo o configurá Git LFS.

## Compilar
Subí el contenido a `CraftPlay777/RENACER`, rama `main`, y abrí Actions → Build RENACER APK. Descargá `RENACER-debug-apk`.

## Funciones
- Inicio con vídeo, campaña mensual y XP/rangos.
- Meses con semanas, días y misiones.
- Registro de comida/bebida con cantidad, tipo, fecha y hora.
- Calendario mensual.
- Cuatro JSON privados locales: diciembre.json, enero.json, febrero.json y marzo.json.
- Recordatorios de mañana y tarde configurables.

Los registros se guardan dentro del almacenamiento privado de la app; no se suben a GitHub. Desinstalar o borrar datos de la app los elimina.

La app no restringe alimentos ni decide si el usuario tiene permitido comer o beber más. El registro es neutral y sirve para observar hábitos. No se otorgan XP por bajar de peso.
