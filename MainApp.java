package mainApp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class MainApp extends Application {

    @Override
    public void start(Stage Stage) throws Exception {

       
        FXMLLoader loader = new FXMLLoader(getClass().getResource("MainView.fxml"));

        
        Scene scene = new Scene(loader.load(), 900, 750);

        
        Stage.setTitle("Job Application System");
        Stage.setScene(scene);
        Stage.setResizable(true);
        Stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
