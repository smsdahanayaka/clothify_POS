package controller;

import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXTextField;
import dto.SupplierDto;
import dto.item.SupplierTM;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import service.ServiceFactory;
import service.custom.SupplierService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class SuppliersFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public JFXTextField txtSupId;
    public JFXTextField txtSupContact;
    public JFXTextField txtSupCompany;
    public TableView<SupplierTM> supTable;
    public TableColumn colId;
    public TableColumn colTitle;
    public TableColumn colName;
    public TableColumn colCompany;
    public TableColumn colContact;
    public TableColumn colOption;
    public JFXComboBox cmbSubTitle;
    public JFXTextField txtSupName;
    public JFXTextField txtSupMail;
    public TableView supItemTable;
    public TableColumn colItemCode;
    public TableColumn colDesc;
    public TableColumn colQty;

    SupplierService supplierService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.SUPPLIER);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("supplierId"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colName.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contact"));

        cmbSubTitle.getItems().addAll("Mr", "Ms", "Mrs");
        loadTable();

        // when click table row, fill the form
        supTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (null != newValue) {
                setTableValuesToTxt(newValue);
            }
        });
    }

    private void setTableValuesToTxt(SupplierTM newValue) {
        txtSupId.setText(String.valueOf(newValue.getSupplierId()));
        txtSupName.setText(newValue.getSupplierName());
        txtSupContact.setText(newValue.getContact());
        txtSupCompany.setText(newValue.getCompany());
        txtSupMail.setText(newValue.getEmail());
        cmbSubTitle.getSelectionModel().select(newValue.getTitle());
    }

    public void backBtnOnAction(ActionEvent actionEvent) throws IOException {
        URL resource = this.getClass().getResource("/view/dash_bord_form.fxml");
        assert resource != null;
        Parent load = (Parent) FXMLLoader.load(resource);
        this.LodeFormContent.getChildren().clear();
        this.LodeFormContent.getChildren().add(load);
    }

    public void btnSaveOnAction(ActionEvent actionEvent) {
        if (cmbSubTitle.getValue() == null || txtSupName.getText().isEmpty() ||
                txtSupContact.getText().isEmpty() || txtSupCompany.getText().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Please fill all fields !").show();
            return;
        }
        SupplierDto supplier = new SupplierDto(
                cmbSubTitle.getSelectionModel().getSelectedItem().toString(),
                txtSupName.getText(),
                txtSupContact.getText(),
                txtSupCompany.getText(),
                txtSupMail.getText()
        );
        try {
            boolean isAdd = supplierService.save(supplier);
            if (isAdd) {
                new Alert(Alert.AlertType.INFORMATION, "Supplier Registration Successfully !").show();
                loadTable();
                btnClearOnAction(actionEvent);
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnUpdateOnAction(ActionEvent actionEvent) {
        if (txtSupId.getText().isEmpty() || cmbSubTitle.getValue() == null) {
            new Alert(Alert.AlertType.ERROR, "Please select a supplier to update !").show();
            return;
        }
        SupplierDto supplier = new SupplierDto(
                cmbSubTitle.getSelectionModel().getSelectedItem().toString(),
                txtSupName.getText(),
                txtSupContact.getText(),
                txtSupCompany.getText(),
                txtSupMail.getText()
        );
        try {
            boolean isUpdate = supplierService.update(supplier, Integer.valueOf(txtSupId.getText()));
            if (isUpdate) {
                new Alert(Alert.AlertType.INFORMATION, "Supplier Update Successfully !").show();
                loadTable();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnDeleteOnAction(ActionEvent actionEvent) {
        try {
            boolean delete = supplierService.delete(Integer.valueOf(txtSupId.getText()));
            if (delete) {
                new Alert(Alert.AlertType.INFORMATION, "Supplier DELETE Successfully !").show();
                loadTable();
                btnClearOnAction(actionEvent);
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnClearOnAction(ActionEvent actionEvent) {
        txtSupId.setText("");
        txtSupName.setText("");
        txtSupContact.setText("");
        txtSupCompany.setText("");
        txtSupMail.setText("");
        cmbSubTitle.setValue(null);
    }

    public void loadTable() {
        try {
            ObservableList<SupplierTM> all = supplierService.findAll();
            supTable.setItems(all);
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            e.printStackTrace();
        }
    }
}
