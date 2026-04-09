package controller;

import com.jfoenix.controls.JFXComboBox;
import com.jfoenix.controls.JFXTextField;
import dto.*;
import dto.item.EmployeeTM;
import dto.item.OrderDetailTM;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import service.ServiceFactory;
import service.custom.EmployeeService;
import service.custom.ItemService;
import service.custom.OrderService;

import utill.EmailUtil;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class PlaceOrderFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public JFXComboBox cmbEmployee;
    public JFXTextField txtEmpName;
    public JFXTextField txtCustomerName;
    public JFXTextField txtCustomerContact;
    public JFXTextField txtCustomerEmail;
    public JFXTextField txtItemCode;
    public JFXTextField txtDescription;
    public JFXTextField txtQty;
    public JFXTextField txtOrderId;
    public JFXTextField txtQtyOnHand;
    public JFXTextField txtSellingPrice;
    public JFXTextField txtDiscount;
    public JFXTextField txtCash;
    public TableView<OrderDetailTM> cartTable;
    public TableColumn colCartItemCode;
    public TableColumn colCartDesc;
    public TableColumn colCartQty;
    public TableColumn colCartUnitPrice;
    public TableColumn colCartDiscount;
    public TableColumn colCartType;
    public TableColumn colCartSize;
    public TableColumn colCartAmount;
    public TableColumn colCartOption;
    public Label lblTotal;
    public Label lblDiscount;
    public Label lblBalance;

    EmployeeService employeeService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.EMPLOYEE);
    ItemService itemService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.ITEM);
    OrderService orderService = ServiceFactory.getServiceFactory().getServiceType(ServiceFactory.ServiceType.ORDER);

    // cart items stored here until order is placed
    ObservableList<OrderDetailTM> cartList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colCartItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colCartDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCartQty.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colCartUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colCartDiscount.setCellValueFactory(new PropertyValueFactory<>("discount"));
        colCartType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colCartSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colCartAmount.setCellValueFactory(new PropertyValueFactory<>("totalProfit"));

        cartTable.setItems(cartList);

        // load employees
        loadEmployees();

        // set employee name when selected
        cmbEmployee.setOnAction(e -> {
            if (cmbEmployee.getValue() != null) {
                String selected = cmbEmployee.getValue().toString();
                txtEmpName.setText(selected.split(" - ")[1]);
            }
        });

        txtDiscount.setText("0");
    }

    private void loadEmployees() {
        try {
            ObservableList<EmployeeTM> employees = employeeService.findAll();
            cmbEmployee.getItems().clear();
            for (EmployeeTM e : employees) {
                cmbEmployee.getItems().add(e.getEmpId() + " - " + e.getName());
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // when user types item code and press enter
    public void txtItemCodeOnAction(ActionEvent actionEvent) {
        if (txtItemCode.getText().isEmpty()) return;
        try {
            Integer itemCode = Integer.valueOf(txtItemCode.getText());
            ItemDto item = itemService.find(itemCode);
            if (item != null) {
                txtDescription.setText(item.getDescription());
                txtQtyOnHand.setText(String.valueOf(item.getQuantity()));
                txtSellingPrice.setText(String.valueOf(item.getSellingPrice()));
            } else {
                new Alert(Alert.AlertType.ERROR, "Item not found !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnAddToCartOnAction(ActionEvent actionEvent) {
        if (txtItemCode.getText().isEmpty() || txtQty.getText().isEmpty() || txtSellingPrice.getText().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Please search an item and enter qty !").show();
            return;
        }
        try {
            Integer itemCode = Integer.valueOf(txtItemCode.getText());
            int qty = Integer.parseInt(txtQty.getText());
            double unitPrice = Double.parseDouble(txtSellingPrice.getText());
            double discount = txtDiscount.getText().isEmpty() ? 0 : Double.parseDouble(txtDiscount.getText());
            double amount = (unitPrice * qty) - ((unitPrice * qty) * discount / 100);

            // check stock
            int qtyOnHand = Integer.parseInt(txtQtyOnHand.getText());
            if (qty > qtyOnHand) {
                new Alert(Alert.AlertType.ERROR, "Not enough stock !").show();
                return;
            }

            // get item details for display
            String desc = txtDescription.getText();
            ItemDto foundItem = itemService.find(itemCode);
            String type = foundItem != null ? foundItem.getType() : "";
            String size = foundItem != null ? foundItem.getSize() : "";

            // check if item already in cart
            for (OrderDetailTM cartItem : cartList) {
                if (cartItem.getItemCode().equals(itemCode)) {
                    cartItem.setQty(cartItem.getQty() + qty);
                    double newAmount = (cartItem.getUnitPrice() * cartItem.getQty()) - ((cartItem.getUnitPrice() * cartItem.getQty()) * cartItem.getDiscount() / 100);
                    cartItem.setTotalProfit(newAmount);
                    cartTable.refresh();
                    calculateTotal();
                    clearItemFields();
                    return;
                }
            }

            OrderDetailTM cartItem = new OrderDetailTM(null, null, itemCode, qty, unitPrice, amount, discount, desc, type, size);
            cartList.add(cartItem);
            calculateTotal();
            clearItemFields();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Please enter valid values !").show();
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    private void clearItemFields() {
        txtItemCode.setText("");
        txtDescription.setText("");
        txtQty.setText("");
        txtQtyOnHand.setText("");
        txtSellingPrice.setText("");
        txtDiscount.setText("0");
    }

    private void calculateTotal() {
        double total = 0;
        double totalDiscount = 0;
        for (OrderDetailTM item : cartList) {
            double gross = item.getUnitPrice() * item.getQty();
            double disc = gross * item.getDiscount() / 100;
            totalDiscount += disc;
            total += item.getTotalProfit();
        }
        lblTotal.setText(String.format("%.2f", total));
        lblDiscount.setText(String.format("%.2f", totalDiscount));
    }

    public void txtCashOnAction(ActionEvent actionEvent) {
        try {
            double cash = Double.parseDouble(txtCash.getText());
            double total = Double.parseDouble(lblTotal.getText());
            double balance = cash - total;
            lblBalance.setText(String.format("%.2f", balance));
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Enter valid cash amount !").show();
        }
    }

    public void btnPlaceOrderOnAction(ActionEvent actionEvent) {
        if (cartList.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Cart is empty !").show();
            return;
        }
        if (cmbEmployee.getValue() == null) {
            new Alert(Alert.AlertType.ERROR, "Please select an employee !").show();
            return;
        }

        try {
            String empId = cmbEmployee.getValue().toString().split(" - ")[0];
            double total = Double.parseDouble(lblTotal.getText());
            double totalDiscount = Double.parseDouble(lblDiscount.getText());
            double cash = txtCash.getText().isEmpty() ? total : Double.parseDouble(txtCash.getText());
            double balance = cash - total;

            // create order
            OrderDto orderDto = new OrderDto(
                    null,
                    LocalDate.now().toString(),
                    totalDiscount,
                    total,
                    empId,
                    txtCustomerName.getText(),
                    txtCustomerEmail.getText(),
                    txtCustomerContact.getText()
            );

            // create order details
            List<OrderDetailDto> detailList = new ArrayList<>();
            for (OrderDetailTM cartItem : cartList) {
                detailList.add(new OrderDetailDto(
                        null,
                        cartItem.getItemCode(),
                        cartItem.getQty(),
                        cartItem.getUnitPrice(),
                        cartItem.getTotalProfit(),
                        cartItem.getDiscount()
                ));
            }

            // create payment
            PaymentDto paymentDto = new PaymentDto(cash, balance, LocalDate.now().toString(), true, null);

            boolean isPlaced = orderService.placeOrder(orderDto, detailList, paymentDto);
            if (isPlaced) {
                // send receipt email to customer
                if (!txtCustomerEmail.getText().isEmpty()) {
                    StringBuilder details = new StringBuilder();
                    for (OrderDetailTM item : cartList) {
                        details.append("Item: ").append(item.getItemCode())
                                .append(" | Qty: ").append(item.getQty())
                                .append(" | Price: Rs.").append(String.format("%.2f", item.getUnitPrice()))
                                .append(" | Amount: Rs.").append(String.format("%.2f", item.getTotalProfit()))
                                .append("\n");
                    }
                    EmailUtil.sendReceipt(txtCustomerEmail.getText(), txtCustomerName.getText(), "ORD", details.toString(), total);
                }

                new Alert(Alert.AlertType.INFORMATION, "Order Placed Successfully !").show();
                cartList.clear();
                calculateTotal();
                lblBalance.setText("0.00");
                txtCash.setText("");
                txtCustomerName.setText("");
                txtCustomerContact.setText("");
                txtCustomerEmail.setText("");
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong !").show();
            }
        } catch (SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void backBtnOnAction(ActionEvent actionEvent) throws IOException {
        URL resource = this.getClass().getResource("/view/dash_bord_form.fxml");
        assert resource != null;
        Parent load = FXMLLoader.load(resource);
        this.LodeFormContent.getChildren().clear();
        this.LodeFormContent.getChildren().add(load);
    }
}
