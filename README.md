# Autopartes Flores

Sistema local de inventario y ventas de autopartes usadas

## Resumen ejecutivo

### Descripción

Autopartes Flores es una empresa ubicada en Chihuahua, Chihuahua, dedicada a la comercialización de autopartes usadas obtenidas de vehículos siniestrados o de segunda mano

### Problema identificado

La empresa utiliza la memoria del personal para conocer las piezas disponibles, realiza búsquedas físicas entre vehículos y registra las ventas en libretas

Esta situación dificulta el control del inventario, la localización de autopartes y el seguimiento de las ventas realizadas

### Solución

Se desarrolló una aplicación de escritorio en Java que permite administrar los vehículos, el catálogo de autopartes, el inventario y las ventas, facilitando la búsqueda de piezas y el control de su disponibilidad

## Tabla de contenidos

- [Arquitectura](#arquitectura)
- [Requerimientos](#requerimientos)
- [Instalación](#instalación)
- [Configuración](#configuración)
- [Uso del sistema](#uso-del-sistema)
- [Pruebas](#pruebas)
- [Contribución](#contribución)
- [Roadmap](#roadmap)
- [Limitaciones](#limitaciones)

## Arquitectura

El sistema utiliza una arquitectura monolítica local, con separación de los componentes de presentación, autenticación y persistencia de datos

La interfaz gráfica está desarrollada con Java Swing y la conexión con SQLite se realiza mediante JDBC

No requiere un servidor web ni un servidor de aplicaciones

![Arquitectura de Autopartes Flores](docs/diagramaarquitectura.png)

## Requerimientos

### Tecnologías utilizadas

| Tecnología | Función |
| --- | --- |
| Java 21 | Lenguaje de programación |
| Java Swing | Interfaz gráfica |
| Apache NetBeans 29 | Ambiente de desarrollo |
| Apache Maven | Gestión de dependencias y compilación |
| SQLite | Base de datos local |
| JDBC | Conexión con la base de datos |
| Git | Control de versiones |
| GitHub | Repositorio de código fuente |
| GitHub Actions | Integración continua |

### Requerimientos de software

- Java Development Kit (JDK) 21
- Apache NetBeans 29 para el desarrollo
- Apache Maven, integrado en NetBeans o instalado por separado
- Git para la administración del código fuente
- Sistema operativo compatible con Java 21

### Servidores y paquetes adicionales

No se requiere un servidor web, servidor de aplicaciones ni un servidor de base de datos

Las dependencias del proyecto se encuentran definidas en el archivo `pom.xml` y son administradas mediante Maven

La conexión a internet es necesaria para descargar inicialmente las dependencias y acceder a GitHub, pero no para el funcionamiento habitual del sistema

## Instalación

### Ambiente de desarrollo

1. Instalar Java Development Kit 21
2. Instalar Apache NetBeans 29
3. Instalar Git
4. Clonar el repositorio:

   ```bash
   git clone https://github.com/cruzma1/AutopartesFlores.git
   ```

5. Abrir Apache NetBeans
6. Seleccionar File > Open Project
7. Seleccionar la carpeta que contiene el archivo `pom.xml`
8. Verificar que se encuentre configurado Java 21
9. Hacer clic derecho sobre el proyecto y seleccionar Clean and Build
10. Seleccionar Run Project para ejecutar la aplicación

La clase principal del sistema es:

`com.autopartesflores.AutopartesFlores`


#### Implementación en producción

La aplicación está diseñada para implementarse de manera local en un equipo de cómputo de la empresa.

1. Instalar Java 21 en el equipo
2. Descargar el archivo `AutopartesFlores.jar` desde la sección Releases del repositorio
3. Guardar el archivo en una carpeta destinada a la aplicación
4. Abrir la terminal desde dicha carpeta
5. Ejecutar el siguiente comando:

   ```bash
   java -jar AutopartesFlores.jar
   ```

6. Crear la contraseña del administrador durante el primer inicio
7. Registrar los vehículos y las autopartes de la empresa

El archivo JAR incluye las dependencias necesarias para el funcionamiento del sistema

No es necesario instalar Apache NetBeans, Maven ni SQLite por separado en el equipo destinado al usuario final

### Generación del ejecutable

El proyecto utiliza Maven Shade Plugin para generar un archivo JAR que integra las dependencias de la aplicación.

Para generar el ejecutable, seleccionar Clean and Build desde Apache NetBeans o ejecutar:

```bash
mvn clean package
```

El archivo generado se encuentra en:

`target/AutopartesFlores.jar`


## Configuración

### Configuración del producto

El archivo `pom.xml` contiene la configuración de Maven, las dependencias y los parámetros de compilación del proyecto

La aplicación no requiere configurar manualmente una conexión a un servidor de base de datos

### Base de datos

El sistema utiliza SQLite para almacenar la información de manera local y conservar los registros entre ejecuciones

La base de datos se genera automáticamente en la siguiente ubicación del directorio personal del usuario:

`~/AutopartesFloresDatos/autopartes.db`

### Configuración del acceso

En el primer inicio de la aplicación se debe crear y confirmar una contraseña de al menos ocho caracteres

El nombre de usuario es `admin`

El sistema no cuenta con una contraseña predeterminada

### Seguridad

El acceso al sistema requiere autenticación mediante usuario y contraseña

La contraseña se almacena utilizando PBKDF2-HMAC-SHA256 con una sal aleatoria

La base de datos y las credenciales no forman parte del repositorio

## Uso del sistema

### Manual de usuario final

#### Inicio de sesión

1. Ejecutar la aplicación
2. Introducir el usuario y la contraseña
3. Ingresar al menú principal

#### Vehículos

Permite registrar, consultar y editar los vehículos

1. Seleccionar Vehículos
2. Presionar Agregar
3. Introducir marca, modelo, año y color
4. Confirmar el registro

Para modificar un vehículo, seleccionar el registro correspondiente y presionar Editar

#### Catálogo

Permite administrar los tipos de autopartes

1. Seleccionar Catálogo
2. Presionar Agregar para registrar un nuevo tipo de autoparte
3. Seleccionar Editar para modificar un registro existente
4. Activar o desactivar los tipos de autopartes según sea necesario

#### Inventario

1. Seleccionar Inventario
2. Presionar Agregar
3. Seleccionar el vehículo correspondiente
4. Seleccionar el tipo de autoparte
5. Introducir la descripción y el precio
6. Confirmar el registro

También es posible actualizar la información de las piezas disponibles

#### Búsqueda de autopartes

1. Seleccionar Buscar autopartes
2. Presionar Buscar
3. Introducir los filtros correspondientes
4. Consultar los resultados y las características del vehículo de procedencia

La opción Ver todas permite eliminar los filtros establecidos

#### Ventas

1. Seleccionar una autoparte disponible en Inventario
2. Presionar Vender
3. Introducir o confirmar la fecha y el precio de venta
4. Confirmar la operación
5. Consultar el registro en el módulo Ventas

El sistema actualiza automáticamente la disponibilidad de la pieza para evitar ventas duplicadas

#### Cerrar sesión

1. Seleccionar Cerrar sesión
2. Confirmar la operación
3. El sistema regresará a la pantalla de inicio de sesión

### Manual de administrador

El sistema cuenta con una única cuenta de administrador, que también realiza las operaciones habituales del usuario final

El administrador tiene acceso a todas las funcionalidades de la aplicación y es responsable de:

- Administrar los vehículos
- Administrar el catálogo de autopartes
- Mantener actualizado el inventario
- Registrar y consultar las ventas
- Proteger las credenciales de acceso
- Realizar respaldos de la información

#### Respaldo de información

1. Cerrar todas las instancias de la aplicación
2. Localizar el archivo `autopartes.db`
3. Copiar el archivo a una ubicación segura

#### Restauración de información

1. Cerrar la aplicación
2. Respaldar la base de datos actual
3. Reemplazar el archivo `autopartes.db` por la copia correspondiente
4. Ejecutar nuevamente la aplicación
5. Verificar que los registros se encuentren disponibles

## Pruebas

La compilación del proyecto se verifica mediante Maven y GitHub Actions

Las pruebas funcionales se realizan manualmente utilizando datos de prueba para comprobar el comportamiento de la aplicación

### Ejecución de pruebas manuales

1. Abrir el proyecto en Apache NetBeans
2. Ejecutar Clean and Build
3. Ejecutar la aplicación
4. Realizar los casos de prueba
5. Comparar los resultados obtenidos con los resultados esperados

### Resultados de las pruebas funcionales

| ID | Caso de prueba | Resultado |
| --- | --- | --- |
| CP01 | Inicio de sesión incorrecto | Aprobada |
| CP02 | Inicio de sesión correcto | Aprobada |
| CP03 | Registro de vehículo | Aprobada |
| CP04 | Validación de campos | Aprobada |
| CP05 | Edición de vehículo | Aprobada |
| CP06 | Administración del catálogo | Aprobada |
| CP07 | Registro de inventario | Aprobada |
| CP08 | Búsqueda de autopartes | Aprobada |
| CP09 | Registro de venta | Aprobada |
| CP10 | Prevención de doble venta | Aprobada |
| CP11 | Historial de ventas | Aprobada |
| CP12 | Persistencia de datos | Aprobada |
| CP13 | Cerrar sesión | Aprobada |

Se aprobaron los 13 casos de prueba funcionales realizados

## Contribución

El proyecto utiliza Git y GitHub para gestionar el código fuente y controlar las modificaciones

### Ramas principales

- `master`: versión estable del sistema
- `develop`: integración de avances y mejoras
- `feature/*`: desarrollo de funcionalidades, correcciones y documentación

### Guía de contribución

1. Clonar el repositorio. Los colaboradores sin permisos de escritura deberán crear primero un fork y clonar su copia

   ```bash
   git clone https://github.com/cruzma1/AutopartesFlores.git
   ```

2. Acceder al directorio:

   ```bash
   cd AutopartesFlores
   ```

3. Cambiar a la rama de desarrollo:

   ```bash
   git switch develop
   ```

4. Actualizar la rama de desarrollo:

   ```bash
   git pull origin develop
   ```

5. Crear una nueva rama de trabajo:

   ```bash
   git switch -c feature/nueva-funcionalidad
   ```

6. Realizar las modificaciones y verificar el funcionamiento.

7. Agregar los cambios:

   ```bash
   git add .
   ```

8. Crear un commit:

   ```bash
   git commit -m "Descripción de los cambios"
   ```

9. Enviar la rama a GitHub:

   ```bash
   git push -u origin feature/nueva-funcionalidad
   ```

10. Crear un Pull Request hacia la rama `develop` del repositorio principal
11. Esperar la revisión de los cambios y la validación de GitHub Actions
12. Una vez aprobados los cambios, realizar el merge
13. Integrar los cambios validados en la rama `master` cuando se encuentre lista una nueva versión estable

## Roadmap

Se consideran las siguientes funcionalidades para futuras versiones del sistema:

| ID | Funcionalidad | Estado |
| --- | --- | --- |
| F01 | Acceso web y móvil | Pendiente |
| F02 | Almacenamiento en la nube | Pendiente |
| F03 | Fotografías y ubicación de autopartes | Pendiente |
| F04 | Clientes, facturación y pagos | Pendiente |
| F05 | Administración de empleados y permisos | Pendiente |

El seguimiento de las actividades y mejoras futuras se realiza mediante GitHub Issues y GitHub Projects.

[Consultar tablero del proyecto](https://github.com/users/cruzma1/projects/3)

## Limitaciones

- El sistema funciona de manera local
- El acceso está limitado a una cuenta de administrador
- No requiere conexión a internet para su funcionamiento habitual
- No incluye facturación electrónica ni procesamiento de pagos
- No permite el acceso simultáneo desde diferentes dispositivos
- No incluye fotografías ni ubicación física exacta de las autopartes
