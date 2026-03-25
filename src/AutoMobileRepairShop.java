import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.sql.*;

public class AutoMobileRepairShop extends Application {
    private Connection connection;
    private TableView<Repair> repairTable;
    private TableView<Car> carTable;
    private TableView<Owner> ownerTable;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        connectToDatabase();

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        ownerTable = new TableView<>();
        ownerTable.getColumns().addAll(
                createColumnOwner("Owner ID", "ownerId", 100),
                createColumnOwner("Name", "name", 200),
                createColumnOwner("Address", "address", 200),
                createColumnOwner("Phone", "phone", 200),
                createColumnOwner("Email", "email", 200)
        );

        carTable = new TableView<>();
        carTable.getColumns().addAll(
                createColumnCar("Car ID", "carId", 100),
                createColumnCar("Make", "make", 200),
                createColumnCar("Model", "model", 200),
                createColumnCar("VIN", "vin", 200),
                createColumnCar("Build Year", "buildYear", 200),
                createColumnCar("Type", "type", 200)
        );

        repairTable = new TableView<>();
        repairTable.getColumns().addAll(
                createColumnRepair("Repair ID", "repairId", 100),
                createColumnRepair("Owner ID", "ownerId", 100),
                createColumnRepair("Car ID", "carId", 100),
                createColumnRepair("Date", "repairDate", 200),
                createColumnRepair("Description", "description", 200),
                createColumnRepair("Cost", "cost", 200)
        );

        Button insertOwnerButton = new Button("Insert Owner");
        insertOwnerButton.setOnAction(e -> showInsertOwnerDialog());

        Button updateOwnerButton = new Button("Update Owner");
        updateOwnerButton.setOnAction(e -> showUpdateOwnerDialog());

        Button deleteOwnerButton = new Button("Delete Owner");
        deleteOwnerButton.setOnAction(e -> showDeleteOwnerDialog());

        Button insertCarButton = new Button("Insert Car");
        insertCarButton.setOnAction(e -> showInsertCarDialog());

        Button updateCarButton = new Button("Update Car");
        updateCarButton.setOnAction(e -> showUpdateCarDialog());

        Button deleteCarButton = new Button("Delete Car");
        deleteCarButton.setOnAction(e -> showDeleteCarDialog());

        Button addButton = new Button("Add Repair");
        addButton.setOnAction(e -> showAddRepairDialog());

        Button updateRepirButton = new Button("Update Repair");
        updateRepirButton.setOnAction(e -> showUpdateRepairDialog());

        Button deleteRepirButton = new Button("Delete Repair");
        deleteRepirButton.setOnAction(e -> showDeleteRepairDialog());

        Button viewByDatesButton = new Button("View Repairs by Dates");
        viewByDatesButton.setOnAction(e -> showViewByDatesDialog());

        Button viewByOwnerButton = new Button("View Repairs by Owner");
        viewByOwnerButton.setOnAction(e -> showViewByOwnerDialog());

        Button viewByCarButton = new Button("View Repairs by Car");
        viewByCarButton.setOnAction(e -> showViewByCarDialog());

        HBox buttonBox = new HBox(10, insertOwnerButton, updateOwnerButton, deleteOwnerButton,
                insertCarButton, updateCarButton, deleteCarButton,
                addButton, updateRepirButton, deleteRepirButton,
                viewByDatesButton, viewByOwnerButton, viewByCarButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox ownerBox = new VBox(5);
        ownerBox.getChildren().addAll(new Label("Owners"), ownerTable);

        VBox carBox = new VBox(5);
        carBox.getChildren().addAll(new Label("Cars"), carTable);

        VBox repairBox = new VBox(5);
        repairBox.getChildren().addAll(new Label("Repairs"), repairTable);

        root.getChildren().addAll(ownerBox, carBox, repairBox, buttonBox);

        primaryStage.setScene(new Scene(root, 1550, 800));
        primaryStage.setTitle("Automobile Repair Shop");
        primaryStage.show();

        loadAllRepairs();
        loadAllOwners();
        loadAllCars();
    }

    private void connectToDatabase() {
        try {
            connection = DriverManager.getConnection(
                    "jdbc:oracle:thin:@199.212.26.208:1521:SQLD", "COMP228_F24_sha_45", "umerpassword");
        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void loadAllRepairs() {
        repairTable.getItems().clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Repair")) {

            while (rs.next()) {
                repairTable.getItems().add(new Repair(
                        rs.getInt("repairId"),
                        rs.getInt("ownerId"),
                        rs.getInt("carId"),
                        rs.getDate("repair_date"),
                        rs.getString("description"),
                        rs.getInt("cost")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAllCars() {
        carTable.getItems().clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Car")) {

            while (rs.next()) {
                carTable.getItems().add(new Car(
                        rs.getInt("carId"),
                        rs.getInt("vin"),
                        rs.getInt("buildYear"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getString("type")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAllOwners() {
        ownerTable.getItems().clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Owner")) {

            while (rs.next()) {
                ownerTable.getItems().add(new Owner(
                        rs.getInt("ownerId"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showInsertOwnerDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Insert Owner");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            insertOwner(nameField.getText(), addressField.getText(), phoneField.getText(), emailField.getText());
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Address:"), addressField,
                new Label("Phone:"), phoneField,
                new Label("Email:"), emailField,
                saveButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 400));
        dialog.show();
    }

    private void insertOwner(String name, String address, String phone, String email) {
        if (name == null || name.isEmpty() ||
                address == null || address.isEmpty() ||
                phone == null || phone.isEmpty() ||
                email == null || email.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "All fields (name, address, phone, email) are required.");
            return;
        }

        if (name.length() > 100 || address.length() > 200 || phone.length() > 100 || email.length() > 100) {
            showAlert(AlertType.ERROR, "Validation Error", "Input exceeds column length constraints.");
            return;
        }

        try (PreparedStatement checkStmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM Owner WHERE name = ? AND phone = ? AND email = ?")) {
            checkStmt.setString(1, name);
            checkStmt.setString(2, phone);
            checkStmt.setString(3, email);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    showAlert(AlertType.ERROR, "Duplicate Error", "Owner already exists.");
                    return;
                }
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "An error occurred while checking for duplicates:\n" + e.getMessage());
            return;
        }

        // Proceed with the insertion if no duplicate is found
        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO Owner (ownerId, name, address, phone, email) " +
                        "SELECT NVL(MAX(ownerId), 0) + 1, ?, ?, ?, ? FROM Owner")) {
            stmt.setString(1, name);
            stmt.setString(2, address);
            stmt.setString(3, phone);
            stmt.setString(4, email);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(AlertType.INFORMATION, "Success", "Owner added successfully.");
            } else {
                showAlert(AlertType.ERROR, "Insertion Failed", "Failed to add owner. Please try again.");
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "An error occurred while inserting the owner:\n" + e.getMessage());
        }
    }

    private void showUpdateOwnerDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Update Owner");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID");

        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        Button updateButton = new Button("Update");
        updateButton.setOnAction(e -> {
            updateOwner(
                    ownerIdField.getText(),
                    nameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Owner ID:"), ownerIdField,
                new Label("Name:"), nameField,
                new Label("Address:"), addressField,
                new Label("Phone:"), phoneField,
                new Label("Email:"), emailField,
                updateButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 500));
        dialog.show();
    }

    private void updateOwner(String ownerId, String name, String address, String phone, String email) {
        if (ownerId == null || ownerId.isEmpty() ||
                name == null || name.isEmpty() ||
                address == null || address.isEmpty() ||
                phone == null || phone.isEmpty() ||
                email == null || email.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "All fields (owner id, name, address, phone, email) are required.");
            return;
        }

        if (name.length() > 100 || address.length() > 200 || phone.length() > 100 || email.length() > 100) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Input exceeds column length constraints.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "UPDATE Owner SET name = ?, address = ?, phone = ?, email = ? WHERE ownerId = ?")) {
            stmt.setString(1, name);
            stmt.setString(2, address);
            stmt.setString(3, phone);
            stmt.setString(4, email);
            stmt.setInt(5, Integer.valueOf(ownerId));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Owner updated successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Update Failed", "Owner not found.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while updating the owner:\n" + e.getMessage());
        }
    }

    private void showDeleteOwnerDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Delete Owner");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID");

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> {
            deleteOwner(Integer.parseInt(ownerIdField.getText()));
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Owner ID:"), ownerIdField,
                deleteButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 150));
        dialog.show();
    }

    private void deleteOwner(int ownerId) {
        if (ownerId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Owner ID must be provided and valid.");
            return;
        }

        try (PreparedStatement checkStmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM Repair WHERE ownerId = ?")) {
            checkStmt.setInt(1, ownerId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    showAlert(AlertType.ERROR, "Record Exist", "Delete associated repair to delete owner.");
                    return;
                }
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "An error occurred while checking for duplicates:\n" + e.getMessage());
            return;
        }


        try (PreparedStatement stmt = connection.prepareStatement(
                "DELETE FROM Owner WHERE ownerId = ?")) {
            stmt.setInt(1, ownerId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Owner deleted successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Deletion Failed", "Owner not found.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while deleting the owner:\n" + e.getMessage());
        }
    }

    private void showInsertCarDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Insert Car");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField makeField = new TextField();
        makeField.setPromptText("Make");

        TextField modelField = new TextField();
        modelField.setPromptText("Model");

        TextField vinField = new TextField();
        vinField.setPromptText("VIN");

        TextField buildYearField = new TextField();
        buildYearField.setPromptText("Build Year");

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Sedan", "SUV", "Van", "Truck");
        typeComboBox.setPromptText("Type");

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            insertCar(makeField.getText(), modelField.getText(),
                    Integer.parseInt(vinField.getText()),
                    Integer.parseInt(buildYearField.getText()), typeComboBox.getValue());
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Make:"), makeField,
                new Label("Model:"), modelField,
                new Label("VIN:"), vinField,
                new Label("Build Year:"), buildYearField,
                new Label("Type:"), typeComboBox,
                saveButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 500));
        dialog.show();
    }

    private void insertCar(String make, String model, int VIN, int buildYear, String type) {
        if (make == null || make.isEmpty() ||
                model == null || model.isEmpty() ||
                type == null || type.isEmpty() ||
                VIN <= 0 || buildYear <= 0) {
            showAlert(Alert.AlertType.ERROR, "Missing Data", "All fields must be provided and valid.");
            return;
        }

        if (make.length() > 100 || model.length() > 100 || type.length() > 100) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Input exceeds column length constraints.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO Car (carId, make, model, VIN, buildYear, type) " +
                        "SELECT NVL(MAX(carId), 0) + 1, ?, ?, ?, ?, ? FROM Car")) {
            stmt.setString(1, make);
            stmt.setString(2, model);
            stmt.setInt(3, VIN);
            stmt.setInt(4, buildYear);
            stmt.setString(5, type);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Car added successfully.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1) { // Duplicate entry error
                showAlert(Alert.AlertType.ERROR, "Duplicate Entry", "A car with the same VIN already exists.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while adding the car:\n" + e.getMessage());
            }
        }
    }

    private void showUpdateCarDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Update Car");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField carIdField = new TextField();
        carIdField.setPromptText("Car ID");

        TextField makeField = new TextField();
        makeField.setPromptText("Make");

        TextField modelField = new TextField();
        modelField.setPromptText("Model");

        TextField vinField = new TextField();
        vinField.setPromptText("VIN");

        TextField buildYearField = new TextField();
        buildYearField.setPromptText("Build Year");

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Sedan", "SUV", "Van", "Truck");
        typeComboBox.setPromptText("Type");


        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            updateCar(carIdField.getText(), makeField.getText(), modelField.getText(),
                    Integer.parseInt(vinField.getText()),
                    Integer.parseInt(buildYearField.getText()), typeComboBox.getValue());
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Car ID:"), carIdField,
                new Label("Make:"), makeField,
                new Label("Model:"), modelField,
                new Label("VIN:"), vinField,
                new Label("Build Year:"), buildYearField,
                new Label("Type:"), typeComboBox,
                saveButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 500));
        dialog.show();
    }

    private void updateCar(String carId, String make, String model, int VIN, int buildYear, String type) {
        if (carId == null || carId.isEmpty() ||
                make == null || make.isEmpty() ||
                model == null || model.isEmpty() ||
                type == null || type.isEmpty() ||
                VIN <= 0 || buildYear <= 0) {
            showAlert(Alert.AlertType.ERROR, "Missing Data", "All fields must be provided and valid.");
            return;
        }

        if (make.length() > 100 || model.length() > 100 || type.length() > 100) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Input exceeds column length constraints.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "UPDATE Car SET make = ?, model = ?, VIN = ?, buildYear = ?, type = ? WHERE carId = ?")) {
            stmt.setString(1, make);
            stmt.setString(2, model);
            stmt.setInt(3, VIN);
            stmt.setInt(4, buildYear);
            stmt.setString(5, type);
            stmt.setInt(6, Integer.parseInt(carId));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Car updated successfully.");
            } else {
                showAlert(Alert.AlertType.WARNING, "Car Not Found", "No car with the given ID exists.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while updating the car:\n" + e.getMessage());
        }
    }

    private void showDeleteCarDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Delete Car");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField carIdField = new TextField();
        carIdField.setPromptText("Car ID");

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> {
            deleteCar(Integer.parseInt(carIdField.getText()));
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Car ID:"), carIdField,
                deleteButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 150));
        dialog.show();
    }

    private void deleteCar(int carId) {
        if (carId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "A valid Car ID must be provided.");
            return;
        }

        try (PreparedStatement checkStmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM Repair WHERE carId = ?")) {
            checkStmt.setInt(1, carId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    showAlert(AlertType.ERROR, "Record Exist", "Delete associated repair to delete car.");
                    return;
                }
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "An error occurred while checking for duplicates:\n" + e.getMessage());
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "DELETE FROM Car WHERE carId = ?")) {
            stmt.setInt(1, carId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Car deleted successfully.");
            } else {
                showAlert(Alert.AlertType.WARNING, "Car Not Found", "No car with the given ID exists.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while deleting the car:\n" + e.getMessage());
        }
    }

    private void showAddRepairDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Repair");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID");

        TextField carIdField = new TextField();
        carIdField.setPromptText("Car ID");

        DatePicker repairDatePicker = new DatePicker();
        repairDatePicker.setPromptText("Repair Date");

        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Description");

        TextField costField = new TextField();
        costField.setPromptText("Cost");

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {

            insertRepair(Integer.parseInt(ownerIdField.getText()), Integer.parseInt(carIdField.getText()), Date.valueOf(repairDatePicker.getValue()), descriptionField.getText(), Integer.parseInt(costField.getText()));
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Owner ID:"), ownerIdField,
                new Label("Car ID:"), carIdField,
                new Label("Repair Date:"), repairDatePicker,
                new Label("Description:"), descriptionField,
                new Label("Cost:"), costField,
                saveButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 500));
        dialog.show();
    }

    private void insertRepair(int ownerId, int carId, Date repairDate, String description, int cost) {
        if (ownerId <= 0 || carId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Owner ID and Car ID must be provided and valid.");
            return;
        }

        if (repairDate == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Repair date must be provided.");
            return;
        }

        if (description != null && description.length() > 100) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Description exceeds the maximum length of 100 characters.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO Repair (repairId, ownerId, carId, repair_date, description, cost) " +
                        "SELECT NVL(MAX(repairId), 0) + 1, ?, ?, ?, ?, ? FROM Repair")) {
            stmt.setInt(1, ownerId);
            stmt.setInt(2, carId);
            stmt.setDate(3, repairDate);
            stmt.setString(4, description);
            stmt.setInt(5, cost);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Repair job added successfully.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2291) { // Foreign key constraint violation
                showAlert(Alert.AlertType.ERROR, "Database Error", "Owner ID or Car ID does not exist. Please check your input.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while adding the repair job:\n" + e.getMessage());
            }
        }
    }

    private void showUpdateRepairDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Update Repair");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField repairIdField = new TextField();
        repairIdField.setPromptText("Repair ID");

        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID");

        TextField carIdField = new TextField();
        carIdField.setPromptText("Car ID");

        DatePicker repairDatePicker = new DatePicker();
        repairDatePicker.setPromptText("Repair Date");

        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Description");

        TextField costField = new TextField();
        costField.setPromptText("Cost");

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            updateRepair(Integer.parseInt(repairIdField.getText()), Integer.parseInt(ownerIdField.getText()), Integer.parseInt(carIdField.getText()), Date.valueOf(repairDatePicker.getValue()), descriptionField.getText(), Integer.parseInt(costField.getText()));
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Repair ID:"), repairIdField,
                new Label("Owner ID:"), ownerIdField,
                new Label("Car ID:"), carIdField,
                new Label("Repair Date:"), repairDatePicker,
                new Label("Description:"), descriptionField,
                new Label("Cost:"), costField,
                saveButton
        );

        dialog.setScene(new Scene(dialogVBox, 400, 500));
        dialog.show();
    }

    private void updateRepair(int repairId, int ownerId, int carId, Date repairDate, String description, int cost) {
        // Validate input
        if (repairId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Repair ID must be provided and valid.");
            return;
        }

        if (ownerId <= 0 || carId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Owner ID and Car ID must be provided and valid.");
            return;
        }

        if (repairDate == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Repair date must be provided.");
            return;
        }

        if (description != null && description.length() > 100) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Description exceeds the maximum length of 100 characters.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "UPDATE Repair SET ownerId = ?, carId = ?, repair_date = ?, description = ?, cost = ? WHERE repairId = ?")) {
            stmt.setInt(1, ownerId);
            stmt.setInt(2, carId);
            stmt.setDate(3, repairDate);
            stmt.setString(4, description);
            stmt.setInt(5, cost);
            stmt.setInt(6, repairId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Repair job updated successfully.");
            } else {
                showAlert(Alert.AlertType.WARNING, "Not Found", "Repair job not found.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2291) { // Foreign key constraint violation
                showAlert(Alert.AlertType.ERROR, "Database Error", "Owner ID or Car ID does not exist. Please check your input.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while updating the repair job:\n" + e.getMessage());
            }
        }
    }

    private void showDeleteRepairDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Delete Repair");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField repairIdField = new TextField();
        repairIdField.setPromptText("Repair ID");

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> {
            deleteRepair(Integer.parseInt(repairIdField.getText()));
            loadAllCars();
            loadAllOwners();
            loadAllRepairs();
            dialog.close();
        });

        dialogVBox.getChildren().addAll(
                new Label("Repair ID:"), repairIdField,
                deleteButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 150));
        dialog.show();
    }

    private void deleteRepair(int repairId) {
        // Validate input
        if (repairId <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Repair ID must be provided and valid.");
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "DELETE FROM Repair WHERE repairId = ?")) {
            stmt.setInt(1, repairId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Repair job deleted successfully.");
            } else {
                showAlert(Alert.AlertType.WARNING, "Not Found", "Repair job not found.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while deleting the repair job:\n" + e.getMessage());
        }
    }

    private void showViewByOwnerDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("View Repairs by Owner");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID");

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> {
            repairTable.getItems().clear();
            try (PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM Repair WHERE ownerId = ?")) {
                stmt.setInt(1, Integer.parseInt(ownerIdField.getText()));
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    repairTable.getItems().add(new Repair(
                            rs.getInt("repairId"),
                            rs.getInt("ownerId"),
                            rs.getInt("carId"),
                            rs.getDate("repair_date"),
                            rs.getString("description"),
                            rs.getInt("cost")
                    ));
                }
                dialog.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        dialogVBox.getChildren().addAll(
                new Label("Owner ID:"), ownerIdField,
                searchButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 150));
        dialog.show();
    }

    private void showViewByCarDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("View Repairs by Car");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        TextField carIdField = new TextField();
        carIdField.setPromptText("Car ID");

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> {
            repairTable.getItems().clear();
            try (PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM Repair WHERE carId = ?")) {
                stmt.setInt(1, Integer.parseInt(carIdField.getText()));
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    repairTable.getItems().add(new Repair(
                            rs.getInt("repairId"),
                            rs.getInt("ownerId"),
                            rs.getInt("carId"),
                            rs.getDate("repair_date"),
                            rs.getString("description"),
                            rs.getInt("cost")
                    ));
                }
                dialog.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        dialogVBox.getChildren().addAll(
                new Label("Car ID:"), carIdField,
                searchButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 150));
        dialog.show();
    }

    private void showViewByDatesDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("View Repairs by Dates");

        VBox dialogVBox = new VBox(10);
        dialogVBox.setPadding(new Insets(10));

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Start Date");

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setPromptText("End Date");

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> {
            repairTable.getItems().clear();
            try (PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM Repair WHERE repair_date BETWEEN ? AND ?")) {
                stmt.setDate(1, Date.valueOf(startDatePicker.getValue()));
                stmt.setDate(2, Date.valueOf(endDatePicker.getValue()));
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    repairTable.getItems().add(new Repair(
                            rs.getInt("repairId"),
                            rs.getInt("ownerId"),
                            rs.getInt("carId"),
                            rs.getDate("repair_date"),
                            rs.getString("description"),
                            rs.getInt("cost")
                    ));
                }
                dialog.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        dialogVBox.getChildren().addAll(
                new Label("Start Date:"), startDatePicker,
                new Label("End Date:"), endDatePicker,
                searchButton
        );

        dialog.setScene(new Scene(dialogVBox, 300, 200));
        dialog.show();
    }

    private TableColumn<Repair, ?> createColumnRepair(String title, String property, int width) {
        TableColumn<Repair, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private TableColumn<Car, ?> createColumnCar(String title, String property, int width) {
        TableColumn<Car, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private TableColumn<Owner, ?> createColumnOwner(String title, String property, int width) {
        TableColumn<Owner, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}