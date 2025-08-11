package com.mycompany.crudjavafxmysql;

import java.io.File;
import java.net.URL;
import java.sql.Date;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import Clases.CUsuarios;
import Clases.CUsuarios.Usuario;

public class FXPrincipalController implements Initializable {
    
    @FXML
    private ComboBox<String> cbsexo;
    private File selectedFile;
    @FXML
    private TextField txtnombreImagen;
    @FXML
    private ImageView vistaimagen;
    @FXML
    private TextField txtnombres;
    @FXML
    private TextField txtapellidos;
    @FXML
    private TextField txtedad;
    @FXML
    private DatePicker datenacimiento;
    
    @FXML
    private TableView<Usuario> tablaUsuarios;
    @FXML
    private TableColumn<Usuario, Integer> colId;
    @FXML
    private TableColumn<Usuario, String> colNombres;
    @FXML
    private TableColumn<Usuario, String> colApellidos;
    @FXML
    private TableColumn<Usuario, String> colSexo;
    @FXML
    private TableColumn<Usuario, Integer> colEdad;
    @FXML
    private TableColumn<Usuario, Date> colFechaNac;
    
    private CUsuarios objetoUsuarios = new CUsuarios();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        objetoUsuarios.MostrarSexoCombo(cbsexo);
        configurarTabla();
        cargarDatos();
    }    
    
    private void configurarTabla() {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colNombres.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNombres()));
        colApellidos.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getApellidos()));
        colSexo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSexo()));
        colEdad.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getEdad()).asObject());
        colFechaNac.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getFnacimiento()));
        
        // Listener para selección de fila
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> seleccionarUsuario(newValue));
    }
    
    private void cargarDatos() {
        objetoUsuarios.CargarUsuarios(tablaUsuarios);
    }
    
    private void seleccionarUsuario(Usuario usuario) {
        if (usuario != null) {
            objetoUsuarios.setUsuarioId(usuario.getId());
            txtnombres.setText(usuario.getNombres());
            txtapellidos.setText(usuario.getApellidos());
            // Buscar el sexo en el ComboBox
            cbsexo.getSelectionModel().select(usuario.getSexo());
            txtedad.setText(String.valueOf(usuario.getEdad()));
            datenacimiento.setValue(usuario.getFnacimiento().toLocalDate());
            // Nota: La foto no se carga en este ejemplo, pero se podría hacer
        }
    }
    
    @FXML
    private void openFileChooser(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Archivos de imagenes","*.png","*.jpg","*.gif")
        );
        selectedFile = fileChooser.showOpenDialog(null);
        
        if (selectedFile != null) {
            txtnombreImagen.setText("Imagen seleccionada: "+selectedFile.getName());
            try {
                Image image = new Image(selectedFile.toURI().toString());
                vistaimagen.setImage(image);
            } catch (Exception e) {
                txtnombreImagen.setText("Error al cargar la imagen");
            }
        } else {
            txtnombreImagen.setText("Error de selección");
        }
    }
    
    @FXML
    private void guardarUsuario(ActionEvent event) {
        if (validarCampos() && selectedFile != null) {
            objetoUsuarios.AgregarUsuario(txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
            limpiarCampos();
            cargarDatos();
        } else {
            showAlert("Error", "Complete todos los campos y seleccione una imagen");
        }
    }
    
    @FXML
    private void actualizarUsuario(ActionEvent event) {
        if (validarCampos() && selectedFile != null) {
            objetoUsuarios.ActualizarUsuario(txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
            limpiarCampos();
            cargarDatos();
        } else {
            showAlert("Error", "Complete todos los campos y seleccione una imagen");
        }
    }
    
    @FXML
    private void eliminarUsuario(ActionEvent event) {
        objetoUsuarios.EliminarUsuario();
        limpiarCampos();
        cargarDatos();
    }
    
    private boolean validarCampos() {
        // Validar que los campos no estén vacíos
        return !txtnombres.getText().isEmpty() && 
               !txtapellidos.getText().isEmpty() && 
               cbsexo.getValue() != null && 
               !txtedad.getText().isEmpty() && 
               datenacimiento.getValue() != null;
    }
    
    private void limpiarCampos() {
        txtnombres.clear();
        txtapellidos.clear();
        cbsexo.getSelectionModel().clearSelection();
        txtedad.clear();
        datenacimiento.setValue(null);
        vistaimagen.setImage(null);
        txtnombreImagen.clear();
        selectedFile = null;
        objetoUsuarios.setUsuarioId(0); // Resetear el ID
    }
    
    private void showAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}