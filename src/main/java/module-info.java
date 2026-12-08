module com.example.modulonoticias {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.modulonoticias.controller to javafx.fxml;

    exports com.example.modulonoticias;
}
