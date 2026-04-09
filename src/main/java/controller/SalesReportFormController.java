package controller;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import utill.CrudUtil;

import java.io.IOException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;
import utill.SessionManager;

public class SalesReportFormController implements Initializable {
    public AnchorPane LodeFormContent;
    public DatePicker datePicker;
    public Label lblProfit;
    public Label lblSalesCount;
    public Label lblSales;
    public LineChart lineChart;
    public PieChart pieChart;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // only admin can view sales reports
        if (!SessionManager.getInstance().isAdmin()) {
            new Alert(Alert.AlertType.ERROR, "Only Admin can access reports !").show();
            return;
        }
        datePicker.setValue(LocalDate.now());
        loadDashboardData();
        loadLineChart();
        loadPieChart();
    }

    // load today sales data
    private void loadDashboardData() {
        try {
            String today = LocalDate.now().toString();
            ResultSet rs = CrudUtil.execute("SELECT COUNT(*) as cnt, COALESCE(SUM(total),0) as sales, COALESCE(SUM(total - totalDiscount),0) as profit FROM `order` WHERE date = ?", today);
            if (rs.next()) {
                lblSalesCount.setText(String.valueOf(rs.getInt("cnt")));
                lblSales.setText(String.format("%.2f", rs.getDouble("sales")));
                lblProfit.setText(String.format("%.2f", rs.getDouble("profit")));
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // line chart - sales trend for last 7 days
    private void loadLineChart() {
        try {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Daily Sales");
            for (int i = 6; i >= 0; i--) {
                String date = LocalDate.now().minusDays(i).toString();
                ResultSet rs = CrudUtil.execute("SELECT COALESCE(SUM(total),0) as total FROM `order` WHERE date = ?", date);
                if (rs.next()) {
                    series.getData().add(new XYChart.Data<>(date.substring(5), rs.getDouble("total")));
                }
            }
            lineChart.getData().clear();
            lineChart.getData().add(series);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // pie chart - sales by category
    private void loadPieChart() {
        try {
            ResultSet rs = CrudUtil.execute("SELECT i.type, COALESCE(SUM(od.qty),0) as total FROM order_detail od JOIN item i ON od.itemCode = i.itemCode GROUP BY i.type");
            pieChart.setData(FXCollections.observableArrayList());
            while (rs.next()) {
                String type = rs.getString("type");
                if (type != null) {
                    pieChart.getData().add(new PieChart.Data(type, rs.getDouble("total")));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void btnDailyReportOnAction(ActionEvent actionEvent) {
        try {
            JasperDesign load = JRXmlLoader.load("src/main/resources/report/Clothfy.jrxml");
            JasperReport jasperReport = JasperCompileManager.compileReport(load);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, DBConnection.getInstance().getConnection());
            JasperExportManager.exportReportToPdfFile(jasperPrint, "daily_report.pdf");
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException | SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnMonthlyReportOnAction(ActionEvent actionEvent) {
        try {
            JasperDesign load = JRXmlLoader.load("src/main/resources/report/Clothfy.jrxml");
            JRDesignQuery query = new JRDesignQuery();
            int month = datePicker.getValue().getMonthValue();
            int year = datePicker.getValue().getYear();
            query.setText("SELECT * FROM `order` WHERE MONTH(date) = " + month + " AND YEAR(date) = " + year);
            load.setQuery(query);
            JasperReport jasperReport = JasperCompileManager.compileReport(load);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, DBConnection.getInstance().getConnection());
            JasperExportManager.exportReportToPdfFile(jasperPrint, "monthly_report.pdf");
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException | SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnAnnualReportOnAction(ActionEvent actionEvent) {
        try {
            JasperDesign load = JRXmlLoader.load("src/main/resources/report/Clothfy.jrxml");
            JRDesignQuery query = new JRDesignQuery();
            int year = datePicker.getValue().getYear();
            query.setText("SELECT * FROM `order` WHERE YEAR(date) = " + year);
            load.setQuery(query);
            JasperReport jasperReport = JasperCompileManager.compileReport(load);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, DBConnection.getInstance().getConnection());
            JasperExportManager.exportReportToPdfFile(jasperPrint, "annual_report.pdf");
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException | SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void btnInventoryReportOnAction(ActionEvent actionEvent) {
        try {
            JasperDesign load = JRXmlLoader.load("src/main/resources/report/Clothfy.jrxml");
            JRDesignQuery query = new JRDesignQuery();
            query.setText("SELECT * FROM item");
            load.setQuery(query);
            JasperReport jasperReport = JasperCompileManager.compileReport(load);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, DBConnection.getInstance().getConnection());
            JasperExportManager.exportReportToPdfFile(jasperPrint, "inventory_report.pdf");
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException | SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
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
