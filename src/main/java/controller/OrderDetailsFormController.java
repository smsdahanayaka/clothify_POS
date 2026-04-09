package controller;

import com.jfoenix.controls.JFXTextField;
import dto.item.OrderDetailTM;
import dto.item.OrderTM;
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
import service.custom.OrderService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class OrderDetailsFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public JFXTextField txtSearchOrderId;
    public TableView<OrderTM> orderTable;
    public TableColumn colOrderId;
    public TableColumn colDate;
    public TableColumn colTotal;
    public TableColumn colCustomerName;
    public TableColumn colContact;
    public TableColumn colEmail;
    public TableColumn colEmployee;
    public TableColumn colDiscount;
    public TableView<OrderDetailTM> detailTable;
    public TableColumn colDetailItemCode;
    public TableColumn colDetailQty;
    public TableColumn colDetailUnitPrice;
    public TableColumn colDetailDiscount;
    public TableColumn colDetailAmount;

    OrderService orderService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.ORDER);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("customerContact"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("customerEmail"));
        colEmployee.setCellValueFactory(new PropertyValueFactory<>("empId"));
        colDiscount.setCellValueFactory(new PropertyValueFactory<>("totalDiscount"));

        colDetailItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colDetailQty.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colDetailUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colDetailDiscount.setCellValueFactory(new PropertyValueFactory<>("discount"));
        colDetailAmount.setCellValueFactory(new PropertyValueFactory<>("totalProfit"));

        loadOrders();

        // when click order row, load the details
        orderTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (null != newValue) {
                loadOrderDetails(newValue.getOrderId());
            }
        });
    }

    private void loadOrders() {
        try {
            ObservableList<OrderTM> all = orderService.findAll();
            orderTable.setItems(all);
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    private void loadOrderDetails(Integer orderId) {
        try {
            ObservableList<OrderDetailTM> details = orderService.findOrderDetails(orderId);
            detailTable.setItems(details);
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void txtSearchOnAction(ActionEvent actionEvent) {
        try {
            Integer orderId = Integer.valueOf(txtSearchOrderId.getText());
            loadOrderDetails(orderId);
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Enter a valid Order ID !").show();
        }
    }

    public void backBtnOnAction(ActionEvent actionEvent) throws IOException {
        URL resource = this.getClass().getResource("/view/dash_bord_form.fxml");
        assert resource != null;
        Parent load = (Parent) FXMLLoader.load(resource);
        this.LodeFormContent.getChildren().clear();
        this.LodeFormContent.getChildren().add(load);
    }
}
