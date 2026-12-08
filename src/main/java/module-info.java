module com.duoc.bicirutaetf {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.duoc.bicirutaetf to javafx.fxml;
    exports com.duoc.bicirutaetf;
}