package controller;

import com.jfoenix.controls.JFXTextField;
import dto.SalesReturnDetailsDto;
import dto.SalesReturnDto;
import dto.item.OrderDetailTM;
import dto.item.SalesReturnTM;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import repository.DaoFactory;
import repository.custom.SalesReturnDao;
import service.ServiceFactory;
import service.custom.OrderService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class SalesReturnFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public JFXTextField txtReturnQty;
    public JFXTextField txtOrderId;
    public TableView<SalesReturnTM> returnTable;
    public TableColumn colRetItemCode;
    public TableColumn colRetQty;
    public TableColumn colRetUnitPrice;
    public TableColumn colRetDiscount;
    public TableColumn colRetAmount;
    public TableColumn colRetReturnQty;
    public Label lblReturnTotal;

    OrderService orderService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.ORDER);
    SalesReturnDao salesReturnDao = DaoFactory.getDaoFactory().getDaoType(DaoFactory.DaoType.SALES_RETURN);

    ObservableList<SalesReturnTM> returnList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colRetItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colRetQty.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colRetUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colRetDiscount.setCellValueFactory(new PropertyValueFactory<>("discount"));
        colRetAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colRetReturnQty.setCellValueFactory(new PropertyValueFactory<>("returnQty"));

        returnTable.setItems(returnList);
    }

    // search order by ID and load items
    public void txtOrderIdOnAction(ActionEvent actionEvent) {
        try {
            Integer orderId = Integer.valueOf(txtOrderId.getText());
            ObservableList<OrderDetailTM> details = orderService.findOrderDetails(orderId);
            returnList.clear();
            for (OrderDetailTM d : details) {
                returnList.add(new SalesReturnTM(d.getItemCode(), d.getQty(), d.getUnitPrice(), d.getDiscount(), d.getTotalProfit(), 0));
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    // set return qty for selected item
    public void btnAddReturnOnAction(ActionEvent actionEvent) {
        SalesReturnTM selected = returnTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.ERROR, "Select an item from table !").show();
            return;
        }
        try {
            int returnQty = Integer.parseInt(txtReturnQty.getText());
            if (returnQty > selected.getQty()) {
                new Alert(Alert.AlertType.ERROR, "Return qty cannot be more than ordered qty !").show();
                return;
            }
            selected.setReturnQty(returnQty);
            returnTable.refresh();
            calculateTotal();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Enter valid qty !").show();
        }
    }

    private void calculateTotal() {
        double total = 0;
        for (SalesReturnTM item : returnList) {
            if (item.getReturnQty() > 0) {
                double amount = (item.getUnitPrice() * item.getReturnQty()) - ((item.getUnitPrice() * item.getReturnQty()) * item.getDiscount() / 100);
                total += amount;
            }
        }
        lblReturnTotal.setText(String.format("%.2f", total));
    }

    public void btnPlaceReturnOnAction(ActionEvent actionEvent) {
        try {
            Integer orderId = Integer.valueOf(txtOrderId.getText());
            double total = Double.parseDouble(lblReturnTotal.getText());

            SalesReturnDto returnDto = new SalesReturnDto(orderId, total, LocalDate.now().toString());

            List<SalesReturnDetailsDto> detailsList = new ArrayList<>();
            for (SalesReturnTM item : returnList) {
                if (item.getReturnQty() > 0) {
                    double amount = (item.getUnitPrice() * item.getReturnQty()) - ((item.getUnitPrice() * item.getReturnQty()) * item.getDiscount() / 100);
                    detailsList.add(new SalesReturnDetailsDto(null, item.getItemCode(), item.getReturnQty(), item.getDiscount(), item.getUnitPrice(), amount));
                }
            }

            if (detailsList.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "No items to return !").show();
                return;
            }

            boolean isReturned = salesReturnDao.placeReturn(returnDto, detailsList);
            if (isReturned) {
                new Alert(Alert.AlertType.INFORMATION, "Return Placed Successfully !").show();
                returnList.clear();
                lblReturnTotal.setText("0.00");
                txtOrderId.setText("");
                txtReturnQty.setText("");
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnClearOnAction(ActionEvent actionEvent) {
        returnList.clear();
        lblReturnTotal.setText("0.00");
        txtOrderId.setText("");
        txtReturnQty.setText("");
    }

    public void backBtnOnAction(ActionEvent actionEvent) throws IOException {
        URL resource = this.getClass().getResource("/view/dash_bord_form.fxml");
        assert resource != null;
        Parent load = (Parent) FXMLLoader.load(resource);
        this.LodeFormContent.getChildren().clear();
        this.LodeFormContent.getChildren().add(load);
    }
}
