# FinanzasPersonales

Aplicación Android en español para registrar ingresos y gastos en soles peruanos (PEN). Guarda los movimientos en el dispositivo con Room y funciona sin conexión. Incluye siete movimientos de ejemplo del mes actual, cargados una sola vez al crear la base de datos. Puedes editarlos o eliminarlos desde Movimientos.

## Abrir en Android Studio

1. Descomprime el ZIP y abre la carpeta `FinanzasPersonales` con **File → Open**. Selecciona la carpeta que contiene `settings.gradle.kts`.
2. En **SDK Manager**, instala **Android 14 (API 34)** y **Android SDK Build-Tools 34.0.0**. Configura un **JDK 17** en **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**. Android Studio 2024.1.1 (Koala) es compatible con AGP 8.5.2.
3. Espera la sincronización de Gradle. La primera sincronización necesita conexión para descargar Gradle y las dependencias.
4. Selecciona la configuración **app** y pulsa **Run** con un emulador o dispositivo Android 7.0 (API 24) o superior.

## Generar el APK localmente

Desde la raíz del proyecto, con JDK 17 y el SDK de Android configurados:

```powershell
.\gradlew.bat assembleDebug
```

```bash
chmod +x gradlew
./gradlew assembleDebug
```

El archivo generado se guarda en `app/build/outputs/apk/debug/app-debug.apk`. Es un APK de depuración instalable. Con un dispositivo conectado, también puedes usar `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Subir a GitHub y descargar el APK

1. Crea en GitHub un repositorio vacío, sin README inicial. En una terminal en la raíz del proyecto, ejecuta lo siguiente y sustituye `TU_USUARIO` y `TU_REPOSITORIO` por los datos del repositorio:

   ```bash
   git init -b main
   git add .
   git commit -m "Proyecto inicial FinanzasPersonales"
   git remote add origin https://github.com/TU_USUARIO/TU_REPOSITORIO.git
   git push -u origin main
   ```

2. Abre **Actions → Compilar APK**. GitHub ejecuta el workflow con cada push a `main` o `master` y con los pull requests. Para lanzarlo manualmente, usa **Run workflow**.
3. Abre una ejecución exitosa y baja a **Artifacts**. Descarga **app-debug-apk** y descomprime el artefacto para obtener `app-debug.apk`. Inicia sesión en GitHub con una cuenta que tenga acceso al repositorio.

## Uso

- **Inicio** muestra el balance histórico, los totales del mes y los últimos cinco movimientos.
- **Movimientos** permite filtrar por tipo, editar al tocar una fila y eliminar con confirmación.
- El botón **+** abre el formulario. Usa coma o punto como separador decimal y elige una categoría del tipo correspondiente.
- **Reportes** permite cambiar de mes y ver el balance, la comparación de ingresos y gastos y la distribución de gastos por categoría.
- **Categorías** muestra el catálogo fijo, agrupado por tipo, con el número de movimientos registrados en cada categoría.

## Versiones y estructura

JDK 17 · Gradle 8.7 · Android Gradle Plugin 8.5.2 · Kotlin 1.9.24 · Compose Compiler 1.5.14 · Room 2.6.1. El proyecto compila para API 34, apunta a API 34 y admite API 24 como mínimo.

La interfaz Compose recoge un `StateFlow` del ViewModel. El repositorio delega la lectura y las escrituras al DAO de Room. Los montos se guardan como céntimos enteros y las fechas como días de calendario local. El archivo [ARBOL.txt](ARBOL.txt) enumera todos los archivos del proyecto.

