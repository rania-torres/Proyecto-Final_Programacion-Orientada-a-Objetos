module com.unah {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.unah to javafx.fxml;
    exports com.unah;
}
