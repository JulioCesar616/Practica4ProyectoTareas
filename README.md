# Gestor de Tareas — Spring Boot + JavaFX

Aplicación de escritorio para la gestión de tareas personales desarrollada con **Java 27**, **Spring Boot**, **JavaFX** y base de datos **H2** embebida en modo archivo.

##Nueva funcionalidad implementada (Alternativa 6 de la práctica final)

Se rediseñó la forma de navegación entre inicio e inicio tareas mediante los siguientes componentes.
* **Pantalla de Inicio ('VistaInicio.fxml'/'InicioControlador'):**
* **Diseño reinventado:** Incorporación de logotipo ('tareas.png') además de una distribución más clara e intuitiva.
* **Contador dinámico de tareas pendientes:** Consulta y actualiza en tiempo real gracias a 'TareasServicio.findAll().stream()'
* **Botón de información ('!'):** Abre una ventana emergente del tipo ('Alert') con los datos generales.
* **Navegación de Regreso ('VistaTarea.fxml'/'TareasControlador'):**
* **Botón "Regresar":** Permite volver desde vistaTareas a VistaInicio sin cerrar la aplicación.
* **Integración con Spring('ApplicationContext'):** Al recargar el inicio con 'FXMLLoader', se utiliza 'setControllerFactory(applicationContext::getBean)' para que se mantengan las dependencias y se ejecute 'ActualizarResumenPendientes()', reflejando inmediatamente cualquier modificación en las tareas.
* 
## Tecnologías utilizadas
* Java 27/ JavaFX
* Spring Boot / Spring Context
* Base de datos H2 (`jdbc:h2:file:./data/tareasdb`)
* Maven


  