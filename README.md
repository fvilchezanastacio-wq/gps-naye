# Ubicación fija (módulo LSPatch)

Módulo Xposed sin root. Fija la ubicación que recibe **solo la app parcheada** en `-12.004673, -77.071536`, con variación suave de hasta 2 m.

- Requisitos: Android 9 o superior y LSPatch (https://github.com/JingMatrix/LSPatch/releases).
- No funciona en Twoyi (Android 8.1).
- Cambiar el punto: `LAT` y `LON` en `app/src/main/java/io/twoyi/location/lspatch/FixedPoint.java`; volver a compilar.
- Compilar: GitHub Actions → **Compilar modulo** → artefacto **UbicacionLSPatch-apk**.
- El módulo no tiene ícono ni pantalla: se selecciona desde LSPatch.
- La Ubicación del teléfono debe estar activada.
- No cambia la IP ni los datos de red móvil o Wi-Fi.
