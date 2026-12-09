# ParkiaÓ - Sistema de Parqueos

Proyecto final - Equipo 1

## Integrantes

| Nombre | Correo | Aporte al proyecto |
|--------|--------|--------------------|
| José Alberto Domínguez| dinguezjose88@gmail.com| Interfaz y documentación del desarrollador |
| Jocabed Peña Valenzuela | jocabedpenav@gmail.com| Interfaz y vista de los parqueos |
| Rayan Pimentel Ventura  | Pimentelventurarayan@gmail.com | Creación de la base de datos y conexión en el proyecto |
| Jimmy Daniel Mármol  | jimmy.dmh@gmail.com| Apartado de historial |
| Rainiel Catalino Hernandez | raycata0711@gmail.com | Generación de tickets y salida de estos |

## Capturas

### Pantalla principal
![Principal](imagenes/principal.jpeg)

### Vista de parqueos
![Vistas](imagenes/vistas.jpeg)

### Historial
![Historial](imagenes/historial.jpeg)

---

# Manual de usuario

## Introducción
El presente manual de usuario tiene como finalidad orientar a las personas sobre el funcionamiento y uso de la aplicación. En este documento se explica cómo utilizar el sistema, sus diferentes opciones y funcionalidades, así como los pasos necesarios para aprovechar correctamente las herramientas que ofrece.

## Objetivos

### Objetivo general
Proporcionar una guía clara y sencilla que te permita conocer el funcionamiento de la aplicación y aprender a utilizar correctamente sus diferentes opciones y funcionalidades.

### Objetivos específicos
- Explicar cómo acceder y navegar por las diferentes secciones de la aplicación.
- Mostrar los pasos necesarios para realizar las diferentes operaciones dentro del sistema.
- Facilitar la comprensión del funcionamiento de la aplicación y resolver posibles dudas durante su uso.

## Requisitos para usar la aplicación
- **Sistema operativo:** Windows 10 o Windows 11.
- **Java:** Tener instalado Java (JRE o JDK) compatible con la aplicación.
- **Base de datos:** MySQL instalado y configurado.
- **Laragon:** Utilizado para iniciar y administrar el servidor MySQL.
- **Almacenamiento:** Espacio disponible para los archivos de la aplicación y la base de datos.

## Cómo usar la aplicación

### Pantalla principal
Al iniciar la aplicación, en la pantalla principal aparecen cuatro campos de texto: uno para ingresar el nombre, otro para el teléfono, otro para introducir el código del ticket (su uso se explicará más adelante) y, por último, el campo de pago, que muestra el total a pagar.

También cuenta con cuatro botones: uno para generar el ticket, otro para consultar el historial, uno para visualizar los parqueos disponibles y otro para registrar la salida y liberar el parqueo utilizado. Por último, se encuentra un recuadro donde se muestra la información del ticket generado.

### Generar un ticket
Para generar un ticket, primero se deben completar los campos de nombre y teléfono con la información correspondiente. Una vez ingresados los datos, se debe presionar el botón "Ticket".

Si todo sale bien, aparecerá un mensaje indicando "Guardado con éxito". Después de presionar el botón aceptar, se generará el ticket.

Es necesario completar los campos de nombre y teléfono cada vez que ingrese una persona al parqueo. De lo contrario, el sistema mostrará un mensaje indicando que se deben llenar todos los campos de texto para poder continuar.

### Registrar la salida
El campo de código del ticket se utiliza para registrar la salida de un cliente y mostrar la cantidad que deberá pagar. Al introducir el código correspondiente, el sistema liberará el parqueo si se encuentra ocupado. En caso de ingresar un código que ya esté disponible o que no exista, se mostrará un mensaje indicando que el código no existe o que el parqueo está disponible.

### Historial
En el apartado de historial se encuentra un menú con dos botones: uno para regresar a la pantalla principal y otro para limpiar los campos de texto. Además, cuenta con un campo de búsqueda que permite consultar los registros de las personas que han ingresado al parqueo. En los resultados se muestra el código del parqueo, el nombre y teléfono del cliente, el monto a pagar, la fecha de entrada y el estado del parqueo, indicando si se encuentra disponible u ocupado.

Si al realizar una búsqueda el cliente no aparece en los registros, el sistema mostrará un mensaje acompañado de un icono debajo del campo de búsqueda, indicando que no se encontró ningún usuario.

### Parqueos
En el apartado de parqueos se muestra una vista general de los espacios disponibles y ocupados. Los parqueos de color verde indican que están disponibles, mientras que los de color rojo representan los que se encuentran ocupados. Además, cuenta con un menú que incluye un botón para regresar a la pantalla principal.
