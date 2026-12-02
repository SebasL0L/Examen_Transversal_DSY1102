
package cl.duoc.tecnorescate;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        URL ruta = App.class.getResource(
                "/cl/duoc/tecnorescate/view/view.fxml"
        );
        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró view.fxml. Revisa la carpeta resources."
            );
        }

        FXMLLoader loader = new FXMLLoader(ruta);

        Parent root = loader.load();

        stage.setScene(new Scene(root));
        stage.setTitle("TecnoRescate");
        stage.show();
    }
}
