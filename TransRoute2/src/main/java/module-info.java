module com.transroute {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens com.transroute            to javafx.fxml;
    opens com.transroute.view       to javafx.fxml;
    opens com.transroute.model      to javafx.base;
    opens com.transroute.controller to javafx.fxml;

    exports com.transroute;
    exports com.transroute.model;
    exports com.transroute.controller;
    exports com.transroute.view;
    exports com.transroute.util;
}
