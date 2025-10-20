package com.granja.ui;

import com.granja.dao.AnimalDAO;
import com.granja.model.Animal;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.Optional;

public class GranjaController {

    @FXML private TableView<Animal> table;
    @FXML private TableColumn<Animal, Integer> colId;
    @FXML private TableColumn<Animal, String> colNombre;
    @FXML private TableColumn<Animal, String> colEspecie;
    @FXML private TableColumn<Animal, Integer> colEdad;

    @FXML private TextField txtNombre;
    @FXML private TextField txtEspecie;
    @FXML private TextField txtEdad;

    @FXML private Label lblStatus;

    private final AnimalDAO dao = new AnimalDAO();
    private final ObservableList<Animal> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));

        table.setItems(data);
        cargarDatos();

        table.setOnMouseClicked(e -> {
            Animal sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                txtNombre.setText(sel.getNombre());
                txtEspecie.setText(sel.getEspecie());
                txtEdad.setText(String.valueOf(sel.getEdad()));
            }
        });
    }

    @FXML
    private void onAgregar() {
        try {
            String nombre = txtNombre.getText().trim();
            String especie = txtEspecie.getText().trim();
            int edad = Integer.parseInt(txtEdad.getText().trim());
            if (nombre.isEmpty() || especie.isEmpty()) {
                setStatus("Nombre y especie son obligatorios.");
                return;
            }
            Animal a = new Animal(nombre, especie, edad);
            dao.insert(a);
            cargarDatos();
            limpiar();
            setStatus("Agregado correctamente.");
        } catch (NumberFormatException nfe) {
            setStatus("Edad debe ser un número entero.");
        } catch (SQLException ex) {
            setStatus("Error al agregar: " + ex.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Animal sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            setStatus("Selecciona un animal para actualizar.");
            return;
        }
        try {
            sel.setNombre(txtNombre.getText().trim());
            sel.setEspecie(txtEspecie.getText().trim());
            sel.setEdad(Integer.parseInt(txtEdad.getText().trim()));
            boolean ok = dao.update(sel);
            if (ok) {
                cargarDatos();
                limpiar();
                setStatus("Actualizado correctamente.");
            } else {
                setStatus("No se pudo actualizar.");
            }
        } catch (NumberFormatException nfe) {
            setStatus("Edad debe ser un número entero.");
        } catch (SQLException ex) {
            setStatus("Error al actualizar: " + ex.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Animal sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            setStatus("Selecciona un animal para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Eliminar al animal: " + sel.getNombre() + "?");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                boolean ok = dao.delete(sel.getId());
                if (ok) {
                    cargarDatos();
                    limpiar();
                    setStatus("Eliminado.");
                } else {
                    setStatus("No se pudo eliminar.");
                }
            } catch (SQLException ex) {
                setStatus("Error al eliminar: " + ex.getMessage());
            }
        }
    }

    @FXML
    private void onRefrescar() {
        cargarDatos();
        setStatus("Datos actualizados.");
    }

    private void cargarDatos() {
        data.clear();
        try {
            data.addAll(dao.findAll());
        } catch (SQLException ex) {
            setStatus("Error al cargar datos: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtNombre.clear();
        txtEspecie.clear();
        txtEdad.clear();
    }

    private void setStatus(String msg) {
        lblStatus.setText(msg);
    }
}
