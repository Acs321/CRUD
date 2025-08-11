package Clases;

import java.io.File;
import java.io.FileInputStream;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CUsuarios {

    private int usuarioId; // Para almacenar el ID del usuario seleccionado

    public void MostrarSexoCombo(ComboBox<String> comboSexo) {
        Clases.CConexion objetoConexion = new Clases.CConexion();
        comboSexo.getItems().clear();

        comboSexo.setValue("Seleccione sexo");

        String sql = "select * from sexo;";

        try {
            Statement st = objetoConexion.estblecerCenexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                int idSexo = rs.getInt("id");
                String nombreSexo = rs.getString("sexo");
                comboSexo.getItems().add(nombreSexo);
                comboSexo.getProperties().put(nombreSexo, idSexo);
            }

        } catch (Exception e) {
            // Mensaje de error eliminado
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void AgregarUsuario(TextField nombres, TextField apellidos, ComboBox<String> combosexo, 
                               TextField edad, DatePicker fnacimiento, File foto) {

        CConexion objetoCConexion = new CConexion();
        String consulta = "insert into usuarios(nombres,apellidos,fksexo,edad,fnacimiento,foto) values (?,?,?,?,?,?);";

        try (FileInputStream fis = new FileInputStream(foto); 
             CallableStatement cs = objetoCConexion.estblecerCenexion().prepareCall(consulta)) {

            cs.setString(1, nombres.getText());
            cs.setString(2, apellidos.getText());
            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);
            cs.setInt(3, idSexo);
            cs.setInt(4, Integer.parseInt(edad.getText()));
            LocalDate fechaSeleccionada = fnacimiento.getValue();
            Date fechaSQL = Date.valueOf(fechaSeleccionada);
            cs.setDate(5, fechaSQL);
            cs.setBinaryStream(6, fis, (int)foto.length());
            cs.execute();

        } catch (Exception e) {
            showAlert("Error","Error al guardar usuario: "+e.toString());
        } finally {
            objetoCConexion.cerrarConexion();
        }
    }

    public void CargarUsuarios(TableView<Usuario> tablaUsuarios) {
        CConexion objetoConexion = new CConexion();
        String sql = "SELECT u.id, u.nombres, u.apellidos, s.sexo, u.edad, u.fnacimiento "
                   + "FROM usuarios u INNER JOIN sexo s ON u.fksexo = s.id";
        
        try {
            Statement st = objetoConexion.estblecerCenexion().createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
            tablaUsuarios.getItems().clear();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String sexo = rs.getString("sexo");
                int edad = rs.getInt("edad");
                Date fnacimiento = rs.getDate("fnacimiento");
                
                usuarios.add(new Usuario(id, nombres, apellidos, sexo, edad, fnacimiento));
            }
            
            tablaUsuarios.setItems(usuarios);
            
        } catch (Exception e) {
            // Mensaje de error eliminado
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void ActualizarUsuario(TextField nombres, TextField apellidos, ComboBox<String> combosexo, 
                                 TextField edad, DatePicker fnacimiento, File foto) {
        
        if(usuarioId == 0) {
            return;
        }
        
        CConexion objetoCConexion = new CConexion();
        String consulta = "UPDATE usuarios SET nombres=?, apellidos=?, fksexo=?, edad=?, fnacimiento=?, foto=? WHERE id=?";
        
        try (FileInputStream fis = new FileInputStream(foto); 
             PreparedStatement ps = objetoCConexion.estblecerCenexion().prepareStatement(consulta)) {
            
            ps.setString(1, nombres.getText());
            ps.setString(2, apellidos.getText());
            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);
            ps.setInt(3, idSexo);
            ps.setInt(4, Integer.parseInt(edad.getText()));
            LocalDate fechaSeleccionada = fnacimiento.getValue();
            Date fechaSQL = Date.valueOf(fechaSeleccionada);
            ps.setDate(5, fechaSQL);
            ps.setBinaryStream(6, fis, (int)foto.length());
            ps.setInt(7, usuarioId);
            
            ps.executeUpdate();
            
        } catch (Exception e) {
            showAlert("Error", "Error al actualizar: " + e.toString());
        } finally {
            objetoCConexion.cerrarConexion();
        }
    }

    public void EliminarUsuario() {
        if(usuarioId == 0) {
            return;
        }
        
        CConexion objetoCConexion = new CConexion();
        String consulta = "DELETE FROM usuarios WHERE id=?";
        
        try (PreparedStatement ps = objetoCConexion.estblecerCenexion().prepareStatement(consulta)) {
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
            
        } catch (Exception e) {
            // Mensaje de error eliminado
        } finally {
            objetoCConexion.cerrarConexion();
        }
    }
    
    public void setUsuarioId(int id) {
        this.usuarioId = id;
    }
    
    public static class Usuario {
        private final int id;
        private final String nombres;
        private final String apellidos;
        private final String sexo;
        private final int edad;
        private final Date fnacimiento;

        public Usuario(int id, String nombres, String apellidos, String sexo, int edad, Date fnacimiento) {
            this.id = id;
            this.nombres = nombres;
            this.apellidos = apellidos;
            this.sexo = sexo;
            this.edad = edad;
            this.fnacimiento = fnacimiento;
        }

        public int getId() { return id; }
        public String getNombres() { return nombres; }
        public String getApellidos() { return apellidos; }
        public String getSexo() { return sexo; }
        public int getEdad() { return edad; }
        public Date getFnacimiento() { return fnacimiento; }
    }
    
    private void  showAlert(String title, String content){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}