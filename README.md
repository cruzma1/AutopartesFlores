Autopartes Flores
Sistema local de inventario y ventas de autopartes usadas.



Problema y alcance
La empresa utiliza la memoria del personal para conocer las piezas disponibles, realiza búsquedas físicas entre vehículos y registra las ventas en libretas.
El sistema permite administrar los vehículos, el catálogo de autopartes, el inventario y las ventas, facilitando la búsqueda de piezas y el control de su disponibilidad.



Tecnologías utilizadas
- Java 21
- Java Swing
- Apache NetBeans 29
- Apache Maven
- SQLite
- JDBC
- Git y GitHub
- GitHub Actions



Instalación y ejecución
1. Descargar o clonar el repositorio.
2. Abrir NetBeans 29.
3. Seleccionar File > Open Project.
4. Seleccionar la carpeta del proyecto que contiene el archivo `pom.xml`.
5. Verificar que se encuentre configurado Java 21.
6. Hacer clic derecho sobre el proyecto y seleccionar Clean and Build.
7. Seleccionar Run Project para ejecutar la aplicación.

La primera compilación requiere conexión a internet para descargar las dependencias de Maven.
La clase principal del sistema es `com.autopartesflores.AutopartesFlores`.
En el primer inicio se debe crear y confirmar una contraseña de al menos ocho caracteres. El nombre de usuario es `admin`. El sistema no cuenta con una contraseña predeterminada.



Funcionalidades
-Vehículos
Permite registrar, consultar y editar los vehículos mediante su marca, modelo, año y color.
-Catálogo
Permite administrar los tipos de autopartes, agregar nuevos registros, modificar sus nombres y activar o desactivar su disponibilidad en el catálogo.
-Inventario
Permite registrar las autopartes asociadas a cada vehículo, incluyendo su descripción, precio y disponibilidad. También permite actualizar la información de las piezas disponibles.
-Búsqueda
Permite localizar autopartes mediante filtros e identificar el vehículo del cual proceden.
-Ventas
Permite registrar la venta de una autoparte indicando su fecha y precio. El sistema actualiza automáticamente su disponibilidad para evitar ventas duplicadas y conserva un historial de las operaciones realizadas.
-Cerrar sesión
Permite cerrar la sesión del administrador mediante un cuadro de diálogo de confirmación. Al aceptar, el sistema regresa a la pantalla de inicio de sesión, al cancelar, permanece en el menú principal.



Base de datos
El sistema utiliza SQLite para almacenar la información de manera local y conservar los registros entre ejecuciones.
La base de datos se genera automáticamente en la siguiente ubicación:
`~/AutopartesFloresDatos/autopartes.db`



Seguridad
El acceso al sistema requiere autenticación mediante usuario y contraseña. La contraseña se almacena utilizando PBKDF2-HMAC-SHA256 con una sal aleatoria.
La base de datos y las credenciales no forman parte del repositorio.



Respaldo de información
Para realizar un respaldo:
1. Cerrar la aplicación.
2. Localizar el archivo `autopartes.db`.
3. Copiar el archivo a una ubicación segura.
Para restaurar la información, cerrar la aplicación, respaldar la base de datos actual y reemplazarla por la copia correspondiente.



Arquitectura
El sistema utiliza una arquitectura monolítica local, con separación de los componentes de presentación, autenticación y persistencia de datos.
La interfaz gráfica está desarrollada con Java Swing y la conexión con SQLite se realiza mediante JDBC.
No requiere un servidor web ni un servidor de aplicaciones.

Administrador -> VentanaAcceso -> VentanaPrincipal (menú y 5 pantallas)
                      |                   |
                   Seguridad        BaseDatos (JDBC)
                                          |
                                     SQLite local

![Arquitectura de Autopartes Flores](docs/diagramaarquitectura.png)


Control de versiones
GitHub se utiliza como repositorio del código fuente. El proyecto cuenta con dos ramas principales:
- `master`: versión estable del sistema.
- `develop`: integración de avances y mejoras.
GitHub Actions permite automatizar la compilación del proyecto mediante Maven.



Pruebas
La compilación se verifica mediante Maven y GitHub Actions.
Las pruebas funcionales se realizan manualmente para comprobar el inicio de sesión, el registro de vehículos, la administración del catálogo, el inventario, la búsqueda de autopartes y el registro de ventas.

Limitaciones del sistema

- El sistema funciona de manera local
- El acceso está limitado a una cuenta de administrador
- No requiere conexión a internet para su funcionamiento habitual
- No incluye facturación electrónica ni procesamiento de pagos
- No permite el acceso simultáneo desde diferentes dispositivos
- No incluye fotografías ni ubicación física exacta de las autopartes
