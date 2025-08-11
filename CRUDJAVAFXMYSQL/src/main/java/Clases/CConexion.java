package Clases;

import java.sql.Connection;
import java.sql.DriverManager;
import javafx.scene.control.Alert;

public class CConexion {
   Connection conectar = null;
   
    String usuario = "root"; 
    String contrasenia = "050206"; 
    String bd = "busuarios"; 
    String ip = "localhost"; 
    String puerto = "3306"; 

    String cadena = "jdbc:mysql://"+ip+":"+puerto+"/"+bd;

    public Connection estblecerCenexion() {
        try {
            Class.forName("com.mysql.jdbc.Driver");
            conectar = DriverManager.getConnection(cadena, usuario, contrasenia);
           // showAlert("Mensaje", "Se conectó a la base de datos");
        } catch (Exception e) {
            showAlert("Mensaje", "No se conectó: "+e.toString());
        }
        return conectar;
    }

    public void cerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) {
                conectar.close();
               // showAlert("Mensaje", "Conexión Cerrada");
            }
        } catch (Exception e) {
        //    showAlert("Mensaje", "Error de conexión "+e.toString());
        }
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}