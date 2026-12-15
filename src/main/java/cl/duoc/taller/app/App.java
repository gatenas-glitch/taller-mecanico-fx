package cl.duoc.taller.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/taller/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("/cl/duoc/taller/css/estilos.css").toExternalForm());
        stage.setTitle("Taller Mecánico — Órdenes de servicio");
        stage.setMinWidth(980);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }
}
