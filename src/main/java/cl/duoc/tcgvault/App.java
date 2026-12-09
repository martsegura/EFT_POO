package cl.duoc.tcgvault;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml y aplica la hoja de estilos.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1220, 760);
        scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());

        stage.setTitle("TCG Vault | Gestión de cartas coleccionables");
        stage.setMinWidth(1100);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }
}
