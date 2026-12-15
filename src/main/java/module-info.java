module cl.duoc.taller {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.taller.controller to javafx.fxml;

    exports cl.duoc.taller.app;
}
