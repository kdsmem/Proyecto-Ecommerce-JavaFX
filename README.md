# 🛒 E-Commerce JavaFX + PostgreSQL

## 📋 Descripción

Este proyecto consiste en una aplicación de escritorio desarrollada en Java utilizando JavaFX para la interfaz gráfica y PostgreSQL como sistema de gestión de bases de datos.

La aplicación simula una tienda virtual de comercio electrónico donde los usuarios pueden gestionar productos, clientes, pedidos y otras operaciones relacionadas con la administración de una tienda online.

---

## 🎯 Objetivos del Proyecto

* Aplicar los principios de Programación Orientada a Objetos (POO).
* Implementar una interfaz gráfica moderna utilizando JavaFX.
* Gestionar información mediante una base de datos PostgreSQL.
* Utilizar el patrón de acceso a datos para la conexión con la base de datos.
* Desarrollar un sistema funcional de gestión para una tienda virtual.

---

## 🛠 Tecnologías Utilizadas

* Java 21
* JavaFX
* PostgreSQL
* Maven
* Visual Studio Code
* Git
* GitHub

---

## 📚 Conceptos Aplicados

### Programación Orientada a Objetos

* Clases
* Objetos
* Encapsulamiento
* Herencia
* Polimorfismo
* Métodos
* Constructores

### Estructuras de Datos

* ArrayList
* Colecciones

### Base de Datos

* Conexión JDBC
* Consultas SQL
* Inserción de registros
* Actualización de registros
* Eliminación de registros

---

## 🗂 Estructura General del Proyecto

src/
├── main/
│ ├── java/
│ │ ├── controller/
│ │ ├── model/
│ │ ├── dao/
│ │ ├── database/
│ │ └── app/
│ └── resources/
│ └── fxml/

---

## ⚙️ Configuración de la Base de Datos

### Crear la base de datos

```sql
CREATE DATABASE ecommerce;
```

### Configurar la conexión

Modificar los datos de conexión según la configuración local:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/ecommerce";
private static final String USER = "postgres";
private static final String PASSWORD = "password";
```

## ▶️ Ejecución del Proyecto

1. Clonar el repositorio.
2. Abrir el proyecto en Visual Studio Code.
3. Configurar PostgreSQL.
4. Restaurar la base de datos.
5. Ejecutar el proyecto utilizando Maven.

```bash
mvn clean javafx:run
```


## 🚀 Funcionalidades

* Inicio de sesión.
* Gestión de productos.
* Gestión de clientes.
* Gestión de pedidos.
* Conexión a PostgreSQL.
* Interfaz gráfica con JavaFX.
* Operaciones CRUD.

## 👨‍💻 Autor

Kevin Sanchez

Proyecto académico desarrollado como práctica de Programación Orientada a Objetos, Bases de Datos y Desarrollo de Aplicaciones de Escritorio con JavaFX.
