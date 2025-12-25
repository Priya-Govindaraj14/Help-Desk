module helpdesk {
    // JavaFX modules
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive javafx.base;
    
    // Java modules
    requires transitive java.sql;
    requires java.prefs;
    
    // External dependencies
    requires org.xerial.sqlitejdbc;
    requires java.mail;
    requires org.apache.commons.lang3;
    requires org.slf4j;
    
    // Export packages
    exports com.helpdesk;
    exports com.helpdesk.ui;
    exports com.helpdesk.ui.admin;
    exports com.helpdesk.ui.agent;
    exports com.helpdesk.ui.user;
    exports com.helpdesk.ui.components;
    exports com.helpdesk.database;
    exports com.helpdesk.model;
    exports com.helpdesk.service;
    exports com.helpdesk.util;
    exports com.helpdesk.dao.impl;
    
    // Open packages to JavaFX for reflection
    opens com.helpdesk to javafx.fxml;
    opens com.helpdesk.ui to javafx.fxml;
    opens com.helpdesk.ui.admin to javafx.fxml;
    opens com.helpdesk.ui.agent to javafx.fxml;
    opens com.helpdesk.ui.user to javafx.fxml;
    opens com.helpdesk.ui.components to javafx.fxml;
    opens com.helpdesk.model to javafx.base;
}