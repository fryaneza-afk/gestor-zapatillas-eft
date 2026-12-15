# SneakerHub — Sistema de Gestión de Inventario

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX** y **MySQL** bajo arquitectura en capas (**MVC + DAO + Repository**), aplicando Programación Orientada a Objetos (herencia, polimorfismo, interfaces y excepciones personalizadas).

## Integrantes
- **Integrante 1: Francisco Yañez A.
- **Repositorio GitHub:** [Pega aquí el link de tu repositorio]

## Requisitos Previos
- JDK 17 o superior
- Apache Maven
- XAMPP (MySQL activo en el puerto `3306`, usuario `root`, sin contraseña)

## Instrucciones de Ejecución
1. Iniciar el servicio **MySQL** desde el panel de control de **XAMPP**.
2. Importar el archivo `database/sneakerhub_db.sql` desde **phpMyAdmin** (incluye creación de esquema y datos iniciales).
3. Ejecutar la aplicación desde IntelliJ (**Maven $\rightarrow$ Plugins $\rightarrow$ javafx $\rightarrow$ `javafx:run`**) o por consola con:
   ```bash
   mvn clean javafx:run
   