module com.duoc.bicirutaetf {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.duoc.bicirutaetf to javafx.fxml;
    opens com.duoc.bicirutaetf.controller to javafx.fxml;
    opens com.duoc.bicirutaetf.model to javafx.base;

    exports com.duoc.bicirutaetf;
}