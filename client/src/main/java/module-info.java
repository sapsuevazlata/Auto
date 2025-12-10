module com.example.client {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;
    requires java.logging;


    opens Main to javafx.fxml;
    exports Main;
    opens Controller to javafx.fxml;
    exports Controller;
}