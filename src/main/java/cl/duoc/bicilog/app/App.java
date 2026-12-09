package cl.duoc.bicilog.app;

import cl.duoc.bicilog.controller.MainController;
import cl.duoc.bicilog.dao.OrdenEnvioMySQLDAO;
import cl.duoc.bicilog.dao.RemitenteMySQLDAO;
import cl.duoc.bicilog.repository.BiciLogRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        BiciLogRepository repository = new BiciLogRepository(
                new OrdenEnvioMySQLDAO(),
                new RemitenteMySQLDAO()
        );

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/bicilog/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1020, 620);
        scene.getStylesheets().add(Objects.requireNonNull(
                App.class.getResource("/cl/duoc/bicilog/view/bicilog.css")).toExternalForm());

        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("BiciLog · Gestión de Transporte en Bicicleta");
        stage.setMinWidth(920);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
