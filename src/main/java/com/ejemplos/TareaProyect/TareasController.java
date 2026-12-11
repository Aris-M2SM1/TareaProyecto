package com.ejemplos.TareaProyect;

import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control. TextField;
import org.springframework.stereotype.Component;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component

public class TareasController {
    @Autowired
    private TareaServicio tareaServicio;
    @FXML
    public ListView<Tarea> listVwListaDeTareas;

    @FXML
    public TextField txtFldTitulo;

    @FXML
    public TextArea txtArDescripcion;

    @FXML
    public Button btnEliminar;

    @FXML
    public Button btnGuardar;

    @FXML
    public Button btnModificar;

    @FXML
    public Button btnNuevaTarea;

    @FXML
    public Button btnSalir;

    @FXML
    public CheckBox ChkBxRealizada;

    private ObservableList<Tarea> observableList;

    @FXML
    public void onActionChkBxRealizada(ActionEvent actionEvent) {
    }

    @FXML
    public void onActionBtnNuevaTarea(ActionEvent actionEvent) {
        Tarea nuevaTarea = new Tarea("Nueva tarea", "Descripción de la nueva tarea", false);
        observableList.add(nuevaTarea);
        listVwListaDeTareas.getSelectionModel().select(nuevaTarea);
        listVwListaDeTareas.scrollTo(nuevaTarea);
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        ChkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnEliminar.setDisable(true);
        btnGuardar.setDisable(false);
    }

    @FXML
    public void onActionBtnModificar(ActionEvent actionEvent) {
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        ChkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnGuardar.setDisable(false);
        btnEliminar.setDisable(true);
    }

    @FXML
    public void onActionBtnEliminar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = listVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada != null) {

            if (confirmarAccion("Eliminar tarea" + tareaSeleccionada.getTitulo())) {
                observableList.remove(tareaSeleccionada);
            }
        }
    }
    @FXML
    public void onActionBtnGuardar(ActionEvent actionEvent) { String titulo= txtFldTitulo.getText();
        Tarea tareaSeleccionada = listVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada != null) {
            tareaSeleccionada.setTitulo(txtFldTitulo.getText());
            tareaSeleccionada.setDescripcion(txtArDescripcion.getText());
            tareaSeleccionada.setRealizada(ChkBxRealizada.isSelected());
            // 1. Encontrar el indice del elemento modificado
            int index = observableList.indexOf(tareaSeleccionada);
            listVwListaDeTareas.refresh();
            //
            //
            if (index != -1)
                observableList.set(index, tareaSeleccionada);
            //
            btnGuardar.setDisable(true);//
            reseleccionar();// Forzar la actualización
        }
        listVwListaDeTareas.getItems().add(tareaSeleccionada);
        tareaServicio.update(tareaSeleccionada.getId(), tareaSeleccionada);
    }

    @FXML
    public void onActionBtnSalir(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        WindowEvent closeEvent = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        stage.fireEvent(closeEvent);
    }

    /**
     * initialize es un método del controlador que es invocado
     */

    public void initialize() {

        // 1. Inicializa la ObservableList
        observableList = FXCollections.observableArrayList();
        //Vincular la observavleList con el ListView
        listVwListaDeTareas.setItems(observableList);
        // 2. Cargar los datos inicializados
        List<Tarea> tareasIniciales = tareaServicio.findAll();
        observableList.addAll(tareasIniciales);
        // 3. Añadir un escuchador ListChangeListener

        observableList.addListener((ListChangeListener<Tarea>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    //Iterar sobre todos los elementos agregados en este cambio
                    for (Tarea tareaAgregada : change.getAddedSubList()) {
                        //llamar al servicio para guardar en la BD
                        tareaServicio.save(tareaAgregada);
                        System.out.println("Tarea guardada automaticamente en la BD:" + tareaAgregada.getTitulo());
                    }
                } else if (change.wasRemoved()) {
                    //Logica de eliminación, si es necesario (ej. cuando el usuario presiona "Eliminar")
                    for (Tarea tareaRemovida : change.getRemoved()) {
                        tareaServicio.delete(tareaRemovida.getId());
                        listVwListaDeTareas.getSelectionModel().clearSelection();
                    }
                } else if (change.wasUpdated()) {
                    System.out.println("--- Detección de Actualizacion de Tarea ---");
                    //change.getForm() y change.getTo define el rango de índices actualizados
                    //Itera sobre el rango actualizado (generalmente solo sera un indice)
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        //Obtener elemento que fue modificado
                        Tarea tareaModificada = observableList.get(i);
                        //Logica de persistencia
                        //1. Guardar el cambio en la base de datos
                        tareaServicio.update(tareaModificada.getId(), tareaModificada);
                        System.out.println("Tarea con índice" + i + "actualizada en la BD" + tareaModificada.getTitulo());
                        //2. (opcional) Forzar rl refresco de la celda especifica en el ListView
                        //Estoves redundante si se llama a ListView.refresh() en el controlador,
                        //pero asegura la actualizacion si solo se confia en el Listener.
                        listVwListaDeTareas.refresh();
                        //puede agregarse mas logica para change.wasReplaced(), aquino es necesario
                    }
                }
            }
        });
        //Añadir un escruchador de evento que sera notificado cuando haya cambios en la seleccion
        //del control de lista listVwListaDeTareas
        listVwListaDeTareas.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Tarea> observable, Tarea oldValue, Tarea newValue) ->
                {
                    if (newValue != null) {
                        txtFldTitulo.setText(newValue.getTitulo()); // Mostrar el titulo de la tarea seleccionada en el TextField
                        txtArDescripcion.setText(newValue.getDescripcion());//
                        ChkBxRealizada.setAllowIndeterminate(false);
                        ChkBxRealizada.setIndeterminate(false);
                        ChkBxRealizada.setSelected(newValue.getRealizada());
                        txtFldTitulo.setDisable(true);
                        txtArDescripcion.setDisable(true);
                        btnNuevaTarea.setDisable(false);
                        btnModificar.setDisable(true);
                        btnEliminar.setDisable(false);
                        btnGuardar.setDisable(true);
                    } else {
                        //Si no hay seleccion
                        txtFldTitulo.setText("");
                        txtArDescripcion.setText("");
                        ChkBxRealizada.setAllowIndeterminate(true);
                        ChkBxRealizada.setIndeterminate(true);
                        btnNuevaTarea.setDisable(false); // Habilitar el boton de nueva tarea
                        btnModificar.setDisable(true); //Deshabilitar el boton de modificar
                        btnEliminar.setDisable(true); // Deshabilitar el boton de eliminar
                        btnGuardar.setDisable(true); //Deshabilitar el boton de guardar

                    }
                }
        );
    }
        private boolean confirmarAccion (String pregunta){
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Por favor confirme la acción");
            alert.setHeaderText("¿" + pregunta + "?");
            alert.setContentText("Elige tu pregunta.0");
            Optional<ButtonType> resp = alert.showAndWait();
            if (resp.isPresent() && resp.get() == ButtonType.OK)
                return true;
            return false;
        }

        //---FORZAR NOTIFICACIÓN A selectedItemProperty---
        public void reseleccionar(){
            int selectedIndex = listVwListaDeTareas.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                //1. Forzar la deseleccion
                listVwListaDeTareas.getSelectionModel().clearSelection();
                //2. Formzar la reselección
                listVwListaDeTareas.getSelectionModel().select(selectedIndex);
                //3. Redibujar el ListView
                listVwListaDeTareas.refresh();
            }
            else
                listVwListaDeTareas.getSelectionModel().clearSelection();
        }
    }



