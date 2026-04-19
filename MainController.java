package MainApp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;


import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


import java.net.URL;
import java.time.LocalDate;
import java.util.Random;
import java.util.ResourceBundle;
import javafx.scene.control.Alert;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MainController implements Initializable {

    @FXML
    private VBox rootVBox;

    @FXML
    private TextField fullNameField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField addressField;
    @FXML
    private RadioButton singleRadio;
    @FXML
    private RadioButton marriedRadio;
    @FXML
    private RadioButton divorcedRadio;
    @FXML
    private DatePicker birthdatePicker;

    @FXML
    private ImageView profileImageView;

    @FXML
    private ListView<String> availableSkillsList;
    @FXML
    private ListView<String> selectedSkillsList;

    @FXML
    private TextArea coverLetterArea;
    @FXML
    private Slider fontSizeSlider;
    @FXML
    private Label fontSizeLabel;

    @FXML
    private ColorPicker bgColorPicker;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ToggleGroup maritalGroup = new ToggleGroup();
        singleRadio.setToggleGroup(maritalGroup);
        marriedRadio.setToggleGroup(maritalGroup);
        divorcedRadio.setToggleGroup(maritalGroup);
        ObservableList<String> skills = FXCollections.observableArrayList(
                "Java", "Python", "JavaScript", "HTML/CSS"
        );
        availableSkillsList.setItems(skills);
        selectedSkillsList.setItems(FXCollections.observableArrayList());

        birthdatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate maxAllowed = LocalDate.of(2010, 1, 1);
                if (date.isAfter(maxAllowed)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #dddddd;");
                }
            }
        });

        fontSizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int size = newVal.intValue();
            fontSizeLabel.setText(size + "px");
            coverLetterArea.setStyle("-fx-font-size: " + size + "px;");
        });
    }

    @FXML
    private void handleUploadImage() {
        FileChooser f = new FileChooser();
        f.setTitle("Select profile image");
        f.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = f.showOpenDialog(getStage());
        if (file != null) {
            profileImageView.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    private void handleMoveToSelected() {
        String skill = availableSkillsList.getSelectionModel().getSelectedItem();
        if (skill != null) {
            selectedSkillsList.getItems().add(skill);
            availableSkillsList.getItems().remove(skill);
        } else {
            showAlert(Alert.AlertType.WARNING, "No selection",
                    "Select skill from available skills");
        }
    }

    @FXML
    private void handleMoveToAvailable() {
        String skill = selectedSkillsList.getSelectionModel().getSelectedItem();
        if (skill != null) {
            availableSkillsList.getItems().add(skill);
            selectedSkillsList.getItems().remove(skill);
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Select skill from selected skills");
        }
    }

    @FXML
    private void handleUploadCoverLetter() {

        FileChooser fc = new FileChooser();
        File file = fc.showOpenDialog(getStage());

        if (file != null) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String text = "";
                String line;

                while ((line = reader.readLine()) != null) {
                    text += line + "\n";
                }

                reader.close();

                coverLetterArea.setText(text);

            } catch (Exception e) {
                System.out.println("Error");
            }
        }
    }

    @FXML
    private void handleColorChange() {

        Color color = bgColorPicker.getValue();

        int r = (int) (color.getRed() * 255);
        int g = (int) (color.getGreen() * 255);
        int b = (int) (color.getBlue() * 255);

        String hex = String.format("#%02x%02x%02x", r, g, b);

        rootVBox.setStyle("-fx-background-color: " + hex + ";");
    }

    @FXML
    private void handleSave() {

        String name = fullNameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();
        String cover = coverLetterArea.getText();
        LocalDate date = birthdatePicker.getValue();

        String status = "";
        if (singleRadio.isSelected()) {
            status = "Single";
        } else if (marriedRadio.isSelected()) {
            status = "Married";
        } else if (divorcedRadio.isSelected()) {
            status = "Divorced";
        }

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Fill all fields");
            return;
        }

        if (status.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Select status");
            return;
        }

        if (date == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Select date");
            return;
        }

        String text = "Name: " + name + "\n"
                + "Phone: " + phone + "\n"
                + "Address: " + address + "\n"
                + "Status: " + status + "\n"
                + "Date: " + date + "\n\n"
                + "Skills:\n";

        for (String skill : selectedSkillsList.getItems()) {
            text += "- " + skill + "\n";
        }

        text += "\nCover:\n" + cover;

        try {
            FileWriter writer = new FileWriter("application.txt");
            writer.write(text);
            writer.close();

            showAlert(Alert.AlertType.INFORMATION, "Done", "Saved!");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Save failed");
        }
    }
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @FXML
    private void handleExit() {
        getStage().close();
    }

    @FXML
    private void setFontArial() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-family: 'Arial';");
    }

    @FXML
    private void setFontTimes() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-family: 'Times New Roman';");
    }

    @FXML
    private void setFontSizeSmall() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-size: 12px;");
    }

    @FXML
    private void setFontSizeMedium() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-size: 16px;");
    }

    @FXML
    private void setFontSizeLarge() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-size: 20px;");
    }

    @FXML
    private void setFontStyleNormal() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-weight: normal; -fx-font-style: normal;");
    }

    @FXML
    private void setFontStyleBold() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-weight: bold;");
    }

    @FXML
    private void setFontStyleItalic() {
        rootVBox.setStyle(rootVBox.getStyle() + "-fx-font-style: italic;");
    }

    @FXML
    private void handleAbout() {
        showAlert(Alert.AlertType.INFORMATION, "About",
                "Application Name:  Job Application System\n\n"
                + "Purpose: Allows applicants to submit job applications\n"
                + "through a simple desktop interface.\n\n"
                + "Developer: [Your Name]\n"
                + "Built with: JavaFX + NetBeans");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Stage getStage() {
        return (Stage) rootVBox.getScene().getWindow();
    }
}
