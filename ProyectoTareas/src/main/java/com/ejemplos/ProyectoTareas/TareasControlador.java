package com.ejemplos.ProyectoTareas;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class TareasControlador {
    @Autowired
    private ApplicationContext applicationContext;
    public Button BtnGuardar;
    public Button btnRegresar;


    @Autowired
    private TareasServicio tareasServicio;
    @FXML
    public ListView<Tarea> lstVwListaDeTareas;
    @FXML
    public TextField txtFldTitulo;
    @FXML
    public TextArea txtArDescripcion;
    @FXML
    public CheckBox ChkBxRealizada;
    @FXML
    public Button BtnNTarea;
    @FXML
    public Button BtnModificar;
    @FXML
    public Button BtnEliminar;
    @FXML
    public Button BtnSalir;
    @FXML
    public CheckBox chkBxRealizada;

    ObservableList<Tarea> observableList;
    @FXML
    public void onActionBtnNuevaTarea(ActionEvent actionEvent) {
        Tarea nuevaTarea = new Tarea("Nueva Tarea", "Descripción de la nueva tarea", false);
        observableList.add(nuevaTarea);
        lstVwListaDeTareas.getSelectionModel().select(nuevaTarea);
        lstVwListaDeTareas.scrollTo(nuevaTarea);
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        BtnNTarea.setDisable(true);
        BtnModificar.setDisable(true);
        BtnEliminar.setDisable(true);
        BtnGuardar.setDisable(false);
    }
    @FXML
    public void onActionBtnModificar(ActionEvent actionEvent) {
    txtFldTitulo.setDisable(false);
    txtArDescripcion.setDisable(false);
    chkBxRealizada.setDisable(false);
    txtFldTitulo.requestFocus();
    BtnNTarea.setDisable(true);
    BtnModificar.setDisable(true);
    BtnGuardar.setDisable(false);
    BtnEliminar.setDisable(true);
    }
    @FXML
    public void onActionBtnEliminar(ActionEvent actionEvent) {
    Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
    if (confirmarAccion("Eliminar tarea " + tareaSeleccionada.getTitulo()))
        observableList.remove(tareaSeleccionada);
    }
    @FXML
    public void onActionBtnSalir(ActionEvent actionEvent) {
    if(confirmarSalida());
        Platform.exit();
    }
    @FXML
    public void onActionBtnGuardar(ActionEvent actionEvent) {
        /*
        Debido a un error al momento de presionar guardar sin antes
        haber presionado Nueva Tarea decidimos agregar una validación para
        evitar que se rompa y notifique al usuario la causa.
         */
        Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada == null){
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Aviso");
            alerta.setHeaderText(null);
            alerta.setContentText("Por favor presiona crear 'Nueva tarea' o selecciona una tarea antes de guardar");
            alerta.showAndWait();
            return;
        }

    tareaSeleccionada.setTitulo(txtFldTitulo.getText());
    tareaSeleccionada.setDescripcion(txtArDescripcion.getText());
    tareaSeleccionada.setRealizada(chkBxRealizada.isSelected());
    //1. Encontrar el índice del elemento modificado
    int index = observableList.indexOf(tareaSeleccionada);
    //2. Notificar a la lista que elemento fue actualizado
    //Forzar la notificación que dispara change.wasUpdated()
    if(index != -1)
        observableList.set(index, tareaSeleccionada);
    //NOTA: 'set´con el mismo objeto con el mismo índice dispara el evento de actualización
    BtnGuardar.setDisable(true);//Deshabilita el botón de guardar
    reseleccionar();//Forzar la actualización de la selección actual
    }

    /**
     * initialize es un método del controlador que es invocado
     * automáticamente inmediatamente después de haberse creado
     * la ventana del formulario y cargado la vista del formulario fxml
     * de JavaFx
     */
    public void initialize(){
        //1.Inicial la ObservableList
        observableList = FXCollections.observableArrayList();
        //Vincular la observableList con el ListView
        lstVwListaDeTareas.setItems(observableList);
        //2. Cargar los datos iniciales (opcional, pero recomendado
        List<Tarea> tareasIniciales = tareasServicio.findAll();//Carga todas las tareas al observableList
        observableList.addAll(tareasIniciales);
        //3.Añadir un escuchador ListChangeListener al observableList para detectar cambios en la lista
        observableList.addListener((ListChangeListener<Tarea>) change -> {
            while (change.next()){
                if (change.wasAdded()){
                    //Alterar sobre todos los elementos agregados en este cambio
                    for(Tarea tareasAgregada : change.getAddedSubList()){
                        //Llamar al servicio para guardar en la BD
                        tareasServicio.save(tareasAgregada);
                        System.out.println("Tarea guardada automáticamente en la BD: " +  tareasAgregada.getTitulo());
                    }
                }else if (change.wasRemoved()){
                    //Lógica de eliminación, si es necesario (ej. cuando el usuario presiona "Eliminar")
                    for (Tarea tareaRemovida : change.getRemoved()){
                        tareasServicio.delete(tareaRemovida.getId());
                        lstVwListaDeTareas.getSelectionModel().clearSelection();
                    }

                } else if (change.wasUpdated()){
                    System.out.println("--- Detección de Actualización de Tarea ---");
                    //change.getFrom() y change.getTo() definen el rango de índices actualizados
                    //Itera sobre el rango actualizado (generalmente será un solo índice)
                    for (int i = change.getFrom(); i < change.getTo(); i++){
                        //Obtener el elemento que fue modificado
                        Tarea tareaModificada = observableList.get(i);
                        //Lógica de Persistencia
                        //1. Guardar el cambio en la base de datos
                        tareasServicio.update(tareaModificada.getId(), tareaModificada);
                        System.out.println("Tarea con índice " + i +
                                "actualizada en la BD: " + tareaModificada.getTitulo());
                        //2. (Opcional) forzar el refresco de la celda especifica en el ListView
                        //Esto es redundante si se llama a ListViee.refresh() en el controlador,
                        //pero se asegura la actualización si solo se confía en el Listener.
                        lstVwListaDeTareas.refresh();

                    }//Puede agregarse más lógica para change.wasReplaced(), aquí no es necesario
                }
            }
        });
      //Añadir un escuchador de evento que será notificado cuando haya cambios en la selección
      //del control de lista lstVwListaDeTareas
      lstVwListaDeTareas.getSelectionModel().selectedItemProperty().addListener(
              (observable, oldValue, newValue) ->
              {
                  if(newValue != null){
          txtFldTitulo.setText(newValue.getTitulo());//Mostrar el titulo de la tarea seleccionada en el TextField
          txtArDescripcion.setText(newValue.getDescripcion());// Mostrar el titulo de la tarea seleccionada en el textField
          chkBxRealizada.setAllowIndeterminate(false);
          chkBxRealizada.setIndeterminate(false);
          //El error en.getRealizada era debido a que en la clase Tarea, estaba escrito como isRealizada()
          chkBxRealizada.setSelected(newValue.getRealizada());//Mostrar el estado de realizada de la tarea
          txtFldTitulo.setDisable(true);
          txtArDescripcion.setDisable(true);
          chkBxRealizada.setDisable(true);
          BtnNTarea.setDisable(false);
          BtnModificar.setDisable(false);
          BtnEliminar.setDisable(false);
          BtnGuardar.setDisable(true);
              } else {
          //Si no hay selección
                  txtFldTitulo.setText("");
                  txtArDescripcion.setText("");
                  chkBxRealizada.setIndeterminate(true);
                  BtnNTarea.setDisable(false);//Habilitar el botón de ueva tarea
                  BtnModificar.setDisable(true);//Deshabilitar el control de realizada
                  BtnEliminar.setDisable(true);//Deshabilitar el botón de eliminar
                  BtnGuardar.setDisable(true);//Deshabilitar el botón de guardar
              }
              }
      );
        Platform.runLater(()->{
            //Pregunta sobre la escena a la que pertenece
            //Stage es el escenario donde se coloca la escena
            Stage stage = (Stage)BtnSalir.getScene().getWindow();
            // Este evento se invocará cada que se quiera cerrar la ventana
            //:: Indica que se va a referir a la acción
            stage.setOnCloseRequest(this::cerrarFormulario);
        });
    }
    private boolean confirmarAccion(String pregunta){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Por favor confirma la acción");
        alert.setHeaderText("¿" + pregunta + "?");
        alert.setContentText("Elige tu respuesta.0");
        Optional<ButtonType> resp = alert.showAndWait();
        if (resp.isPresent() && resp.get()==ButtonType.OK)
            return true;
        return false;
    }
    //--FORZAR NOTIFICACIÓN A selectedItemProperty---
    public void reseleccionar(){
        int selectedIndex = lstVwListaDeTareas.getSelectionModel().getSelectedIndex();
        if(selectedIndex >= 0){
            //1. Forzar la deselección (Dispara el evento con newValue=null)
            lstVwListaDeTareas.getSelectionModel().clearSelection();
            //2.Forzar la re-selección (Dispara el evento con newValue=Tarea Actualizada)
            lstVwListaDeTareas.getSelectionModel().select(selectedIndex);
            //3. Redibujar el ListView (para mostrar los nuevos textos)
            lstVwListaDeTareas.refresh();
        }
        else
            lstVwListaDeTareas.getSelectionModel().clearSelection();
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
    private void cerrarFormulario(WindowEvent windowEvent){
        //! Significa "NO"
        if(!confirmarSalida())
            windowEvent.consume();

    }

    /**
     * Función que hara el botón de regresar al ser presionado
     * @param actionEvent
     */
    public void onActionBtnRegresar(ActionEvent actionEvent) {
        /*
        FXMLLoader se configura con loader.setControllerFactory
        una vez que es cargada la vista de inicio
        se llama a actualizarResumenPendientes sobre el controlador obtenido
        esto antes de cambiar la escena en stage.
         */
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VistaInicio.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            InicioControlador inicioControlador = loader.getController();
            if (inicioControlador != null){
                inicioControlador.actualizarResumenPendientes();
            }

            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
