module Examen.Transversal.DSY1102 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens cl.duoc.tecnorescate to javafx.fxml;
    opens cl.duoc.tecnorescate.controller to javafx.fxml;
    exports cl.duoc.tecnorescate;
    exports cl.duoc.tecnorescate.controller;
}