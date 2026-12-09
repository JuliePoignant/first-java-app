package com.keepyourmoney.gui;

import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

/** Une page de l'application. refresh() relit les données et reconstruit l'affichage. */
abstract class BaseView extends VBox {

    BaseView() {
        setSpacing(16);
        setPadding(new Insets(20));
    }

    abstract void refresh();
}