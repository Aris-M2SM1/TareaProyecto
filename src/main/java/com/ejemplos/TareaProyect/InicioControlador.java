package com.ejemplos.TareaProyect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;

    @Component
    public class InicioControlador {
        @Autowired
        private ApplicationContext applicationContext;
        @FXML
        private void onActionContinuar(ActionEvent event) throws IOException {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("/TareasVista.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) ((Node)
                    event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 600, 400));
        }
        @FXML
        private void onActionSalir(ActionEvent event) {
            Stage stage = (Stage) ((Node)
                    event.getSource()).getScene().getWindow();
            // Dispara el evento de cierre para mostrar el diálogo de confirmación
            stage.fireEvent(new WindowEvent(stage,
                    WindowEvent.WINDOW_CLOSE_REQUEST));
        }
    }


