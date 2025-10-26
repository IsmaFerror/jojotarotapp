module com.jojotarot {
    // Requerimos los controles (botones, etiquetas)
    requires javafx.controls;
    
    // Requerimos los gráficos (animaciones, ventana, escena)
    requires transitive javafx.graphics;

    // Exportamos nuestro paquete para que JavaFX pueda ejecutarlo
    exports com.jojotarot;
}
