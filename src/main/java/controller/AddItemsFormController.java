package controller;

import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXTextField;
import dto.ItemDto;
import dto.item.ItemTM;
import dto.item.SupplierTM;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import service.ServiceFactory;
import service.custom.ItemService;
import service.custom.SupplierService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class AddItemsFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public JFXTextField txtItemCode;
    public JFXTextField txtDescription;
    public JFXTextField txtQty;
    public JFXTextField txtSellingPrice;
    public JFXTextField txtBuyingPrice;
    public JFXTextField txtSize;
    public JFXTextField txtProfit;
    public JFXTextField txtSupplierName;
    public JFXComboBox cmbSupplier;
    public JFXComboBox cmbType;
    public TableView<ItemTM> itemTable;
    public TableColumn colCode;
    public TableColumn colDesc;
    public TableColumn colQty;
    public TableColumn colSellingPrice;
    public TableColumn colBuyingPrice;
    public TableColumn colSize;
    public TableColumn colType;
    public TableColumn colProfit;
    public TableColumn colSupplierId;
    public TableColumn colOption;

    ItemService itemService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.ITEM);
    SupplierService supplierService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.SUPPLIER);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colSellingPrice.setCellValueFactory(new PropertyValueFactory<>("sellingPrice"));
        colBuyingPrice.setCellValueFactory(new PropertyValueFactory<>("buyingPrice"));
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colSupplierId.setCellValueFactory(new PropertyValueFactory<>("supplierId"));

        // add categories
        cmbType.getItems().addAll("Ladies", "Gents", "Kids");

        // load suppliers into combo box
        loadSuppliers();

        // load table
        loadTable();

        // when click table row, fill the form
        itemTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (null != newValue) {
                setTableValuesToTxt(newValue);
            }
        });

        // calculate profit when prices change
        txtSellingPrice.textProperty().addListener((obs, oldVal, newVal) -> calculateProfit());
        txtBuyingPrice.textProperty().addListener((obs, oldVal, newVal) -> calculateProfit());

        // show supplier name when supplier selected
        cmbSupplier.setOnAction(e -> {
            if (cmbSupplier.getValue() != null) {
                txtSupplierName.setText(cmbSupplier.getValue().toString());
            }
        });

        // generate next item code
        generateNextId();
    }

    private void generateNextId() {
        try {
            Integer lastId = itemService.findLastId();
            if (lastId != null) {
                txtItemCode.setText(String.valueOf(lastId + 1));
            } else {
                txtItemCode.setText("1");
            }
        } catch (SQLException | ClassNotFoundException e) {
            txtItemCode.setText("1");
        }
    }

    private void calculateProfit() {
        try {
            double selling = Double.parseDouble(txtSellingPrice.getText());
            double buying = Double.parseDouble(txtBuyingPrice.getText());
            txtProfit.setText(String.format("%.2f", selling - buying));
        } catch (NumberFormatException e) {
            txtProfit.setText("");
        }
    }

    private void loadSuppliers() {
        try {
            ObservableList<SupplierTM> suppliers = supplierService.findAll();
            cmbSupplier.getItems().clear();
            for (SupplierTM s : suppliers) {
                cmbSupplier.getItems().add(s.getSupplierId() + " - " + s.getSupplierName());
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void setTableValuesToTxt(ItemTM newValue) {
        txtItemCode.setText(String.valueOf(newValue.getItemCode()));
        txtDescription.setText(newValue.getDescription());
        txtQty.setText(String.valueOf(newValue.getQuantity()));
        txtSellingPrice.setText(String.valueOf(newValue.getSellingPrice()));
        txtBuyingPrice.setText(String.valueOf(newValue.getBuyingPrice()));
        txtSize.setText(newValue.getSize());
        cmbType.getSelectionModel().select(newValue.getType());
        // find matching supplier in combo box by ID prefix
        for (Object item : cmbSupplier.getItems()) {
            if (item.toString().startsWith(newValue.getSupplierId() + " - ")) {
                cmbSupplier.getSelectionModel().select(item);
                break;
            }
        }
    }

    public void loadTable() {
        try {
            ObservableList<ItemTM> all = itemService.findAll();
            itemTable.setItems(all);
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            e.printStackTrace();
        }
    }

    public void btnSaveOnAction(ActionEvent actionEvent) {
        if (txtDescription.getText().isEmpty() || txtQty.getText().isEmpty() ||
                txtSellingPrice.getText().isEmpty() || txtBuyingPrice.getText().isEmpty() ||
                cmbType.getValue() == null || cmbSupplier.getValue() == null) {
            new Alert(Alert.AlertType.ERROR, "Please fill all fields !").show();
            return;
        }
        try {
            ItemDto item = new ItemDto(
                    null,
                    txtDescription.getText(),
                    Integer.parseInt(txtQty.getText()),
                    Double.parseDouble(txtSellingPrice.getText()),
                    Double.parseDouble(txtBuyingPrice.getText()),
                    cmbType.getSelectionModel().getSelectedItem().toString(),
                    txtSize.getText(),
                    cmbSupplier.getValue().toString().split(" - ")[0]
            );
            boolean isAdd = itemService.save(item);
            if (isAdd) {
                new Alert(Alert.AlertType.INFORMATION, "Item Add Successfully !").show();
                loadTable();
                btnClearOnAction(actionEvent);
                generateNextId();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Please enter valid numbers !").show();
        }
    }

    public void btnUpdateOnAction(ActionEvent actionEvent) {
        ItemDto item = new ItemDto(
                Integer.valueOf(txtItemCode.getText()),
                txtDescription.getText(),
                Integer.parseInt(txtQty.getText()),
                Double.parseDouble(txtSellingPrice.getText()),
                Double.parseDouble(txtBuyingPrice.getText()),
                cmbType.getSelectionModel().getSelectedItem().toString(),
                txtSize.getText(),
                cmbSupplier.getValue() != null ? cmbSupplier.getValue().toString().split(" - ")[0] : ""
        );
        try {
            boolean isUpdate = itemService.update(item, Integer.valueOf(txtItemCode.getText()));
            if (isUpdate) {
                new Alert(Alert.AlertType.INFORMATION, "Item Update Successfully !").show();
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
            boolean delete = itemService.delete(Integer.valueOf(txtItemCode.getText()));
            if (delete) {
                new Alert(Alert.AlertType.INFORMATION, "Item DELETE Successfully !").show();
                loadTable();
                btnClearOnAction(actionEvent);
                generateNextId();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnClearOnAction(ActionEvent actionEvent) {
        txtDescription.setText("");
        txtQty.setText("");
        txtSellingPrice.setText("");
        txtBuyingPrice.setText("");
        txtSize.setText("");
        txtProfit.setText("");
        cmbType.setValue(null);
        cmbSupplier.setValue(null);
        txtSupplierName.setText("");
        generateNextId();
    }

    public void backBtnOnAction(ActionEvent actionEvent) throws IOException {
        URL resource = this.getClass().getResource("/view/dash_bord_form.fxml");
        assert resource != null;
        Parent load = FXMLLoader.load(resource);
        this.LodeFormContent.getChildren().clear();
        this.LodeFormContent.getChildren().add(load);
    }
}
