package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.example.food_app_frontend.model.AdminCoupon;
import org.example.food_app_frontend.model.CouponType;
import org.example.food_app_frontend.request.CouponCreateUpdateRequest;
import org.example.food_app_frontend.service.AdminService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class AdminCouponManagementController {

    @FXML
    private TableView<AdminCoupon> couponTable;
    @FXML
    private TableColumn<AdminCoupon, Integer> colId;
    @FXML
    private TableColumn<AdminCoupon, String> colCouponCode;
    @FXML
    private TableColumn<AdminCoupon, CouponType> colType;
    @FXML
    private TableColumn<AdminCoupon, Double> colValue;
    @FXML
    private TableColumn<AdminCoupon, Integer> colMinPrice;
    @FXML
    private TableColumn<AdminCoupon, Integer> colUserCount;
    @FXML
    private TableColumn<AdminCoupon, LocalDate> colStartDate;
    @FXML
    private TableColumn<AdminCoupon, LocalDate> colEndDate;
    @FXML
    private TableColumn<AdminCoupon, Boolean> colActive;
    @FXML
    private TableColumn<AdminCoupon, Integer> colTimesUsed;

    @FXML
    private VBox couponFormContainer;
    @FXML
    private Label lblFormTitle;
    @FXML
    private TextField txtCouponCode;
    @FXML
    private ComboBox<CouponType> cmbType;
    @FXML
    private TextField txtValue;
    @FXML
    private TextField txtMinPrice;
    @FXML
    private TextField txtUserCount;
    @FXML
    private DatePicker dpStartDate;
    @FXML
    private DatePicker dpEndDate;

    private AdminService adminService;
    private ObservableList<AdminCoupon> masterCouponList;
    private AdminCoupon selectedCouponForEdit;

    @FXML
    public void initialize() {
        adminService = AdminService.getInstance();
        masterCouponList = FXCollections.observableArrayList();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCouponCode.setCellValueFactory(new PropertyValueFactory<>("couponCode"));
        colValue.setCellValueFactory(new PropertyValueFactory<>("value"));
        colMinPrice.setCellValueFactory(new PropertyValueFactory<>("minPrice"));
        colUserCount.setCellValueFactory(new PropertyValueFactory<>("userCount"));
        colTimesUsed.setCellValueFactory(new PropertyValueFactory<>("timesUsed"));

        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setCellFactory(column -> new TableCell<AdminCoupon, CouponType>() {
            @Override
            protected void updateItem(CouponType item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    switch (item) {
                        case FIXED:
                            setText("ثابت");
                            break;
                        case PERCENT:
                            setText("درصدی");
                            break;
                        default:
                            setText(item.name());
                            break;
                    }
                }
            }
        });

        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colStartDate.setCellFactory(column -> new TableCell<AdminCoupon, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });

        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colEndDate.setCellFactory(column -> new TableCell<AdminCoupon, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });

        colActive.setCellValueFactory(new PropertyValueFactory<>("active"));
        colActive.setCellFactory(column -> new TableCell<AdminCoupon, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "بله" : "خیر");
                }
            }
        });

        cmbType.getItems().addAll(CouponType.values());
        loadCoupons();
        couponTable.setItems(masterCouponList);
    }

    private void loadCoupons() {
        Optional<List<AdminCoupon>> couponsOptional = adminService.listCoupons();
        if (couponsOptional.isPresent()) {
            masterCouponList.setAll(couponsOptional.get());
        } else {
            showAlert(Alert.AlertType.ERROR, "خطا", "خطا در بارگذاری کوپن‌ها", "مشکلی در ارتباط با سرور یا دریافت داده‌ها رخ داد.");
        }
    }

    @FXML
    private void handleCreateCouponClick() {
        lblFormTitle.setText("ایجاد کوپن جدید");
        clearCouponForm();
        selectedCouponForEdit = null;
        couponFormContainer.setVisible(true);
    }

    @FXML
    private void handleEditCouponClick() {
        AdminCoupon selectedCoupon = couponTable.getSelectionModel().getSelectedItem();
        if (selectedCoupon != null) {
            lblFormTitle.setText("ویرایش کوپن");
            populateCouponForm(selectedCoupon);
            selectedCouponForEdit = selectedCoupon;
            couponFormContainer.setVisible(true);
        } else {
            showAlert(Alert.AlertType.WARNING, "هشدار", "کوپنی انتخاب نشده است.", "لطفاً برای ویرایش، یک کوپن را از جدول انتخاب کنید.");
        }
    }

    @FXML
    private void handleDeleteCouponClick() {
        AdminCoupon selectedCoupon = couponTable.getSelectionModel().getSelectedItem();
        if (selectedCoupon != null) {
            if (confirmAction("حذف کوپن", "آیا مطمئن هستید که می‌خواهید کوپن " + selectedCoupon.getCouponCode() + " را حذف کنید؟")) {
                boolean success = adminService.deleteCoupon(selectedCoupon.getId());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "موفقیت", "کوپن حذف شد.", "کوپن " + selectedCoupon.getCouponCode() + " با موفقیت حذف شد.");
                    loadCoupons();
                } else {
                    showAlert(Alert.AlertType.ERROR, "خطا", "خطا در حذف کوپن", "مشکلی در حذف کوپن رخ داد.");
                }
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "هشدار", "کوپنی انتخاب نشده است.", "لطفاً برای حذف، یک کوپن را از جدول انتخاب کنید.");
        }
    }


    @FXML
    private void handleSaveCoupon() {
        if (!validateCouponForm()) {
            return;
        }

        String couponCode = txtCouponCode.getText();
        CouponType type = cmbType.getValue();
        Double value = Double.parseDouble(txtValue.getText());
        Integer minPrice = Integer.parseInt(txtMinPrice.getText());
        Integer userCount = Integer.parseInt(txtUserCount.getText());
        String startDate = dpStartDate.getValue().toString();
        String endDate = dpEndDate.getValue().toString();

        CouponCreateUpdateRequest request = new CouponCreateUpdateRequest(
                couponCode, type, value, minPrice, userCount, startDate, endDate
        );

        if (selectedCouponForEdit == null) {
            Optional<AdminCoupon> createdCoupon = adminService.createCoupon(request);
            if (createdCoupon.isPresent()) {
                showAlert(Alert.AlertType.INFORMATION, "موفقیت", "کوپن ایجاد شد.", "کوپن " + createdCoupon.get().getCouponCode() + " با موفقیت ایجاد شد.");
                clearCouponForm();
                couponFormContainer.setVisible(false);
                loadCoupons();
            } else {
                showAlert(Alert.AlertType.ERROR, "خطا", "خطا در ایجاد کوپن", "مشکلی در ایجاد کوپن رخ داد. (ممکن است کد کوپن تکراری باشد)");
            }
        } else {
            Optional<AdminCoupon> updatedCoupon = adminService.updateCoupon(selectedCouponForEdit.getId(), request);
            if (updatedCoupon.isPresent()) {
                showAlert(Alert.AlertType.INFORMATION, "موفقیت", "کوپن ویرایش شد.", "کوپن " + updatedCoupon.get().getCouponCode() + " با موفقیت ویرایش شد.");
                clearCouponForm();
                couponFormContainer.setVisible(false);
                loadCoupons();
            } else {
                showAlert(Alert.AlertType.ERROR, "خطا", "خطا در ویرایش کوپن", "مشکلی در ویرایش کوپن رخ داد.");
            }
        }
    }

    @FXML
    private void handleCancelCouponEdit() {
        clearCouponForm();
        couponFormContainer.setVisible(false);
        selectedCouponForEdit = null;
    }

    private void clearCouponForm() {
        txtCouponCode.clear();
        cmbType.getSelectionModel().clearSelection();
        txtValue.clear();
        txtMinPrice.clear();
        txtUserCount.clear();
        dpStartDate.setValue(null);
        dpEndDate.setValue(null);
    }

    private void populateCouponForm(AdminCoupon coupon) {
        txtCouponCode.setText(coupon.getCouponCode());
        cmbType.setValue(coupon.getType());
        txtValue.setText(coupon.getValue() != null ? String.valueOf(coupon.getValue()) : "");
        txtMinPrice.setText(coupon.getMinPrice() != null ? String.valueOf(coupon.getMinPrice()) : "");
        txtUserCount.setText(coupon.getUserCount() != null ? String.valueOf(coupon.getUserCount()) : "");
        dpStartDate.setValue(coupon.getStartDate());
        dpEndDate.setValue(coupon.getEndDate());
    }


    private boolean validateCouponForm() {
        String errorMessage = "";

        if (txtCouponCode.getText() == null || txtCouponCode.getText().trim().isEmpty()) {
            errorMessage += "کد کوپن نمی‌تواند خالی باشد!\n";
        }
        if (cmbType.getValue() == null) {
            errorMessage += "نوع کوپن را انتخاب کنید!\n";
        }
        try {
            double value = Double.parseDouble(txtValue.getText());
            if (value <= 0) {
                errorMessage += "مقدار کوپن باید مثبت باشد!\n";
            }
            if (cmbType.getValue() == CouponType.PERCENT && value > 100) {
                errorMessage += "مقدار درصدی کوپن نمی‌تواند بیشتر از 100 باشد!\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "مقدار کوپن نامعتبر است (فقط عدد وارد کنید)!\n";
        }
        try {
            int minPrice = Integer.parseInt(txtMinPrice.getText());
            if (minPrice < 0) {
                errorMessage += "حداقل خرید نمی‌تواند منفی باشد!\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "حداقل خرید نامعتبر است (فقط عدد وارد کنید)!\n";
        }
        try {
            int userCount = Integer.parseInt(txtUserCount.getText());
            if (userCount < 0) {
                errorMessage += "تعداد مجاز استفاده نمی‌تواند منفی باشد!\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "تعداد مجاز استفاده نامعتبر است (فقط عدد وارد کنید)!\n";
        }
        if (dpStartDate.getValue() == null) {
            errorMessage += "تاریخ شروع نمی‌تواند خالی باشد!\n";
        }
        if (dpEndDate.getValue() == null) {
            errorMessage += "تاریخ پایان نمی‌تواند خالی باشد!\n";
        }
        if (dpStartDate.getValue() != null && dpEndDate.getValue() != null && dpEndDate.getValue().isBefore(dpStartDate.getValue())) {
            errorMessage += "تاریخ پایان نمی‌تواند قبل از تاریخ شروع باشد!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            showAlert(Alert.AlertType.ERROR, "خطای اعتبارسنجی", "لطفاً خطاهای زیر را برطرف کنید:", errorMessage);
            return false;
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String headerText, String contentText) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        alert.setContentText(contentText);
        alert.showAndWait();
    }

    private boolean confirmAction(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType buttonTypeYes = new ButtonType("بله", ButtonBar.ButtonData.YES);
        ButtonType buttonTypeNo = new ButtonType("خیر", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == buttonTypeYes;
    }
}
