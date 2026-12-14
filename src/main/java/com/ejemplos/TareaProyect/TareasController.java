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
import java.util.stream.Collector;
import java.util.stream.Collectors;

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
    @FXML
    public TextField txtBuscarTitulo;
    @FXML
    public Button btnTodas;
    @FXML
    public Button btnPendientes;
    @FXML
    public Button btnRealizada;
    @FXML
    public Label lblFiltroActivo;
     ObservableList<Tarea> observableList;
     private boolean ignorarListener = false;
     private String filtroActivo= "TODAS";

    @FXML
    public void onActionChkBxRealizada(ActionEvent actionEvent) {
        if (ignorarListener) {
            return;
        }
        Tarea tareaSeleccionada = listVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada == null) {
            return;
        }
        boolean marcada = ChkBxRealizada.isSelected();
        tareaSeleccionada.setRealizada(marcada);
        //Guardar el cambio de estado en el repositorio a traves de TareaServicio
        tareaServicio.update(tareaSeleccionada.getId(),tareaSeleccionada);
        if (marcada) {
            filtroActivo = "REALIZADAS";
        }
        aplicarFiltroActivo();
        listVwListaDeTareas.refresh();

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
            if (confirmarAccion("Eliminar tarea" + tareaSeleccionada.getTitulo()))
                observableList.remove(tareaSeleccionada);


    }
    @FXML
    public void onActionBtnGuardar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = listVwListaDeTareas.getSelectionModel().getSelectedItem();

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
            aplicarFiltroActivo();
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
                if (ignorarListener) return;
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
                        btnModificar.setDisable(false);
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
        @FXML
    public void onActionBuscarPorTitulo(ActionEvent actionEvent) {
        String texto = txtBuscarTitulo.getText();
        //si esta vacio se muestran todas
            if (texto == null || texto.isBlank()){
                mostrarTodas();
                return;
            }
            List<Tarea> resultado = tareaServicio.buscarPorTitulo(texto.trim());
            if (resultado.isEmpty()){
                mostrarAlerta("sin resultados", "no se encontraron tareas con el titulo:\""+ texto.trim() + "\"");
            } else {
                //actualiza la lista de tareas
                actualizarListaTareas(resultado);
            }
    }
    @FXML

    public void onActionMostrarTodas(ActionEvent actionEvent) {
        txtBuscarTitulo.clear();
        List<Tarea> todas = tareaServicio.listarTodas();
        actualizarListaTareas(todas);
    }
    public void mostrarAlerta(String titulo, String mensaje){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
     private void mostrarTodas() {
        txtBuscarTitulo.clear();
        List<Tarea> todas = tareaServicio.listarTodas();
        actualizarListaTareas(todas);
     }
     private void actualizarListaTareas(List<Tarea> tareas) {
        ignorarListener = true;
        observableList.setAll(tareas);
        ignorarListener = false;
     }
     public void
    onActionFiltrarTodas(ActionEvent actionEvent){
        mostrarTodas();
        lblFiltroActivo.setText("Filtro:Todas");
     }
     public void
             onActionFiltrarPendientes(ActionEvent actionEvent){
        List<Tarea> todas= tareaServicio.listarTodas();
        List<Tarea> pendientes= todas.stream().filter(tarea -> ! tarea.getRealizada()).collect(Collectors.toList());
         actualizarListaTareas(pendientes);
         lblFiltroActivo.setText("Filtro:Pendientes");
     }
     public void onActionFiltrarRealizadas(ActionEvent actionEvent){
        List<Tarea> todas = tareaServicio.listarTodas();
        List<Tarea> realizadas = todas.stream().filter(tarea -> tarea.getRealizada()).collect(Collectors.toList());

        actualizarListaTareas(realizadas);
        lblFiltroActivo.setText("Filtro:Realizadas");
     }
    private void aplicarFiltroActivo() {
       if ("PENDIENTES".equals(filtroActivo)) {
           List<Tarea> todas = tareaServicio.listarTodas();
           List<Tarea> realizadas = todas.stream()
                   .filter(Tarea::getRealizada)
                   .collect(Collectors.toList());
            actualizarListaTareas(realizadas);
           lblFiltroActivo.setText("Filtro: Realizadas");
       }else  if("REALIZADAS".equals(filtroActivo)) {
           List<Tarea> todas = tareaServicio.listarTodas();
           List<Tarea> realizadas = todas.stream()
                   .filter(Tarea::getRealizada).collect(Collectors.toList());
           actualizarListaTareas(realizadas);
           lblFiltroActivo.setText("Filtro: Realizadas");
       } else {
           filtroActivo = "TODAS";
           mostrarTodas();
           lblFiltroActivo.setText("Filtro: Todas");
        }
    }
}




