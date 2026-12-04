========================================================================
GUÍA RÁPIDA DE PRUEBA - FARMACIA HOSPITALARIA (JAVA + MYSQL + WEB/SWING)
========================================================================

1. BASE DE DATOS (MySQL):
   - Abre DBeaver, MySQL Workbench o phpMyAdmin (XAMPP/Laragon).
   - Ejecuta el archivo: db_farmacia_hospital.sql
   - Esto creará la base de datos 'db_farmacia_hospital', todas las tablas
     y datos de prueba iniciales (medicamentos, lotes, pacientes, médicos,
     farmacéuticos y recetas vigentes #1 y #2).
   - Verifica credenciales en: src/Datos/dConexion.java
     (Por defecto: localhost:3306, usuario: root, contraseña: "")

2. IMPORTAR EN ECLIPSE IDE:
   - File -> Import -> General -> Existing Projects into Workspace.
   - Selecciona la carpeta 'FarmaciaHospital'.
   - El conector JDBC ya está enlazado relativamente en:
     adds/mysql-connector-j-26.10.0.jar

3. EJECUTAR EL SISTEMA (Dos modos disponibles):
   - MODO WEB (Recomendado):
     Ejecuta la clase: src/Web/ServidorFarmacia.java
     Abre tu navegador en: http://localhost:8080
   - MODO ESCRITORIO (Swing):
     Ejecuta la clase: src/Presentacion/pInicio.java
========================================================================
