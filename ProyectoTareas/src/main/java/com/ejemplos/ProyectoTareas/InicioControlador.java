package com.ejemplos.ProyectoTareas;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 *
 */
@Component
public class InicioControlador {
    public Button btnIniciar;
    public Button btnSalir;
    public Button btnInfo;
    //Agregado para la práctica final de tareas pendientes

    @FXML
    private Label lblTareasPendientes;
    /**
     *
     */
    @Autowired
    private TareasServicio tareasServicio;
    @FXML
    public void initialize(){
        actualizarResumenPendientes();
    }

    /**
     * Al invocar esta función se recorren las tareas gracias al findAll().stream()
     * cuenta aquellas por hacer/pendientes y posterior actualizar el texto del label
     * que añadimos con el fx:id
     */
    public void actualizarResumenPendientes(){
        if (tareasServicio != null && lblTareasPendientes != null){
            long pendientes = tareasServicio.findAll().stream()
                    .filter(t -> t.getRealizada() == null || !t.getRealizada())
                    .count();
            lblTareasPendientes.setText("Tareas pendientes: " + pendientes);
        }
    }

    /**
     * Este método pertenece al botón de información
     * donde se encuentra la informacion del proyecto y los autores
     * mediante un Alert de tipo information.
     * @param actionEvent
     */
    public void onActionInfo(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información del proyecto");
        alert.setHeaderText("Programa de gestión de tareas - Practica 4");
        alert.setContentText(
                "CBTis 182 \"José Vasconcelos\"\n" +
                        "M2SM1 - Emplea frameworks para el desarrollo de software\n" +
                        "Integrantes: Senyasen Reyes Cornejo, Nataly Vieyra Vieyra, Eduardo Peréz Peréz, Julio César González Rubio\n"+
                        "Grupo: 3° B\n" +
                        "Práctica Final - Punto 6 Regresar con resumen"
        );
        alert.showAndWait();
    }


    public void onActionBtnIniciar(ActionEvent actionEvent) {
      try{
          FXMLLoader loader = new FXMLLoader(getClass().getResource("/VistaTarea.fxml"));
          loader.setControllerFactory(ProyectoTareasApplication.getContext()::getBean);
          Parent root = loader.load();

          Stage stage = (Stage) btnIniciar.getScene().getWindow();
          stage.setTitle("Tareas");
          stage.setScene(new Scene(root));
          stage.show();
      } catch (IOException e){
          e.printStackTrace();
      }

    }

    public void onActionSalir(ActionEvent actionEvent) {
        if(confirmarSalida());
        Platform.exit();
    }

    public boolean confirmarSalida(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        /**
         * Null, puede referirse a que se desconoce o no hay
         * nombre en esa cadena
         */
        alert.setHeaderText(null);
        alert.setContentText("¿Estas seguro que quieres salir?");
        /**
         * Clases párame trisadas
         */
        Optional<ButtonType> resp = alert.showAndWait();
        /**
         *  res. Present regresa un valor verdadero si el usuario da clic a uno de los botones
         */
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }


}
