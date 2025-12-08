package com.dam.cris;

import Model.FichajeModel;
import Model.TrabajadorModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.dam.cris.Trabajador;
import Service.FichajeService;
import Service.WeatherService;
import Model.HibernateUtil;

import java.io.InputStream;
import java.util.List;

public class MainApp extends Application {

    private static TrabajadorModel trabajadorModel = new TrabajadorModel();
    private static FichajeModel fichajeModel = new FichajeModel();
    public static FichajeService fichajeService = new FichajeService(trabajadorModel, fichajeModel);
    public static WeatherService weatherService = new WeatherService(); // pon API key si tienes

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Cargar datos de ejemplo si no existen trabajadores
        List<Trabajador> all = trabajadorModel.findAll();
        if (all.isEmpty()) {
            Trabajador t1 = new Trabajador("María García", "1001", "1234", "Administración");
            Trabajador t2 = new Trabajador("Juan Pérez", "1002", "1234", "Operaciones");
            Trabajador t3 = new Trabajador("Ana López", "1003", "1234", "IT");
            trabajadorModel.save(t1);
            trabajadorModel.save(t2);
            trabajadorModel.save(t3);
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dam/cris/login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setTitle("Control de Presencia - Fichador");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        HibernateUtil.shutdown();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}