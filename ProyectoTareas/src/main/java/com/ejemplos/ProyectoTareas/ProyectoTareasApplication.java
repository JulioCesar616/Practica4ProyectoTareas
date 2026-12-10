package com.ejemplos.ProyectoTareas;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import javafx.application.Application;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Optional;

@SpringBootApplication
public class ProyectoTareasApplication extends Application {
	private ConfigurableApplicationContext applicationContext;
	/*public static void main(String[] args) {
		SpringApplication.run(ProyectoTareasApplication.class, args);
	}*/
	@Override
public void init() throws Exception {
	String[] args = getParameters().getRaw().toArray(new String[0]);
	applicationContext = new SpringApplicationBuilder(ProyectoTareasApplication.class)
			.headless(false)
			.run(args);

}
@Override
//Carga la pantalla del FXML que tenemos hecho.
	public void start(Stage stage) throws Exception{
		FXMLLoader loader =
				new FXMLLoader(getClass().getResource("/VistaTarea.fxml"));
		//Controladores FXML obtenidos del contexto de Spring
	loader.setControllerFactory(applicationContext::getBean);
	Parent root = loader.load();
	stage.setTitle("Tareas");
	stage.setScene(new Scene(root, 600, 400));
	stage.setOnCloseRequest(event ->{
		//Cancela el evento de cierre hasta confirmar
	});
	stage.show();
 	}
	 @Override
	 //Cierra la aplicación y saliendo de ella
	 public void stop() throws Exception {
		applicationContext.close();
		Platform.exit();
	 }
	 private void mostrarDilConfirmCierre(Stage stage){
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmar cierre");
		alert.setHeaderText("¿Cerrar la aplicación de tareas?");
		alert.setContentText("Elige tu respuesta.");
		Optional<ButtonType> resp = alert.showAndWait();
		if (resp.isPresent() && resp.get() == ButtonType.OK){
			stage.close();
		}
	 }
}
