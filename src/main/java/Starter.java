import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import utill.HibernateUtil;

public class Starter extends Application {
    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage) throws Exception {
        // initialize Hibernate first - this creates all tables
        HibernateUtil.getSession().close();
        System.out.println("Database tables created successfully.");

        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("view/login_form.fxml"))));
        stage.setResizable(true);
        stage.show();
    }
}
