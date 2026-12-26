package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import org.example.food_app_frontend.model.AdminUser;
import org.example.food_app_frontend.model.UserRole;
import org.example.food_app_frontend.model.UserStatus;
import org.example.food_app_frontend.service.AdminService;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AdminUserManagementController {

    @FXML
    private TextField txtSearch;
    @FXML
    private TableView<AdminUser> userTable;
    @FXML
    private TableColumn<AdminUser, Long> colId;
    @FXML
    private TableColumn<AdminUser, String> colFullName;
    @FXML
    private TableColumn<AdminUser, String> colPhone;
    @FXML
    private TableColumn<AdminUser, String> colEmail;
    @FXML
    private TableColumn<AdminUser, UserRole> colRole;
    @FXML
    private TableColumn<AdminUser, String> colAddress;
    @FXML
    private TableColumn<AdminUser, UserStatus> colStatus;
    @FXML
    private TableColumn<AdminUser, Void> colActions;

    private AdminService adminService;
    private ObservableList<AdminUser> masterUserList;
    private ObservableList<AdminUser> filteredUserList;

    @FXML
    public void initialize() {
        adminService = AdminService.getInstance();
        masterUserList = FXCollections.observableArrayList();
        filteredUserList = FXCollections.observableArrayList();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colRole.setCellFactory(column -> new TableCell<AdminUser, UserRole>() {
            @Override
            protected void updateItem(UserRole item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    switch (item) {
                        case BUYER:
                            setText("خریدار");
                            break;
                        case SELLER:
                            setText("فروشنده");
                            break;
                        case COURIER:
                            setText("پیک");
                            break;
                        case ADMIN:
                            setText("ادمین");
                            break;
                        default:
                            setText(item.name());
                            break;
                    }
                }
            }
        });

        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(column -> new TableCell<AdminUser, UserStatus>() {
            @Override
            protected void updateItem(UserStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    AdminUser user = getTableRow().getItem();
                    if (user.getRole() == UserRole.BUYER || user.getRole() == UserRole.ADMIN) {
                        setText("تایید شده");
                    } else if (item == null) {
                        setText("در انتظار");
                    } else {
                        switch (item) {
                            case APPROVED:
                                setText("تایید شده");
                                break;
                            case REJECTED:
                                setText("رد شده");
                                break;
                            default:
                                setText(item.name());
                                break;
                        }
                    }
                }
            }
        });

        colActions.setCellFactory(param -> new TableCell<AdminUser, Void>() {
            private final Button approveButton = new Button("تایید");
            private final Button rejectButton = new Button("رد");
            private final HBox pane = new HBox(5, approveButton, rejectButton);

            {
                approveButton.getStyleClass().add("button-small");
                rejectButton.getStyleClass().add("button-small-danger");
                pane.setAlignment(Pos.CENTER);

                approveButton.setOnAction(event -> {
                    AdminUser user = getTableView().getItems().get(getIndex());
                    handleApproveUser(user);
                });

                rejectButton.setOnAction(event -> {
                    AdminUser user = getTableView().getItems().get(getIndex());
                    handleRejectUser(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    AdminUser user = getTableView().getItems().get(getIndex());
                    if (user.getRole() == UserRole.SELLER || user.getRole() == UserRole.COURIER) {
                        approveButton.setDisable(user.getStatus() == UserStatus.APPROVED);
                        rejectButton.setDisable(user.getStatus() == UserStatus.REJECTED);
                        setGraphic(pane);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        loadUsers();
        userTable.setItems(filteredUserList);
        txtSearch.textProperty().addListener((obs, oldText, newText) -> handleFilter());
    }

    private void loadUsers() {
        Optional<List<AdminUser>> usersOptional = adminService.getUsers();
        if (usersOptional.isPresent()) {
            masterUserList.setAll(usersOptional.get());
            handleFilter();
        } else {
            showAlert(Alert.AlertType.ERROR, "خطا", "خطا در بارگذاری کاربران", "مشکلی در ارتباط با سرور یا دریافت داده‌ها رخ داد.");
        }
    }

    @FXML
    private void handleFilter() {
        String searchText = txtSearch.getText().toLowerCase();
        Predicate<AdminUser> searchPredicate = user -> {
            boolean matchesSearch = true;
            if (searchText != null && !searchText.isEmpty()) {
                matchesSearch = (user.getFullName() != null && user.getFullName().toLowerCase().contains(searchText)) ||
                        (user.getPhone() != null && user.getPhone().toLowerCase().contains(searchText)) ||
                        (user.getEmail() != null && user.getEmail().toLowerCase().contains(searchText));
            }
            return matchesSearch;
        };

        List<AdminUser> filtered = masterUserList.stream()
                .filter(searchPredicate)
                .collect(Collectors.toList());

        filteredUserList.setAll(filtered);
    }

    @FXML
    private void handleClearFilters() {
        txtSearch.clear();
        handleFilter();
    }

    private void handleApproveUser(AdminUser user) {
        if (user != null) {
            if (confirmAction("تایید کاربر", "آیا مطمئن هستید که می‌خواهید وضعیت کاربر " + user.getFullName() + " را به APPROVED تغییر دهید؟")) {
                boolean success = adminService.updateUserStatus(user.getId(), UserStatus.APPROVED.name());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "موفقیت", "وضعیت کاربر به‌روزرسانی شد.", "وضعیت کاربر " + user.getFullName() + " با موفقیت به APPROVED تغییر یافت.");
                    loadUsers();
                } else {
                    showAlert(Alert.AlertType.ERROR, "خطا", "خطا در به‌روزرسانی وضعیت", "مشکلی در به‌روزرسانی وضعیت کاربر رخ داد.");
                }
            }
        }
    }

    private void handleRejectUser(AdminUser user) {
        if (user != null) {
            if (confirmAction("رد کاربر", "آیا مطمئن هستید که می‌خواهید وضعیت کاربر " + user.getFullName() + " را به REJECTED تغییر دهید؟")) {
                boolean success = adminService.updateUserStatus(user.getId(), UserStatus.REJECTED.name());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "موفقیت", "وضعیت کاربر به‌روزرسانی شد.", "وضعیت کاربر " + user.getFullName() + " با موفقیت به REJECTED تغییر یافت.");
                    loadUsers();
                } else {
                    showAlert(Alert.AlertType.ERROR, "خطا", "خطا در به‌روزرسانی وضعیت", "مشکلی در به‌روزرسانی وضعیت کاربر رخ داد.");
                }
            }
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
