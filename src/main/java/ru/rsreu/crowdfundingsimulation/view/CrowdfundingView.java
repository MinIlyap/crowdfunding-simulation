package ru.rsreu.crowdfundingsimulation.view;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import ru.rsreu.crowdfundingsimulation.controller.CrowdfundingController;
import ru.rsreu.crowdfundingsimulation.listener.FundsChangeListener;
import ru.rsreu.crowdfundingsimulation.model.Campaign;
import ru.rsreu.crowdfundingsimulation.model.InvestmentPool;
import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CrowdfundingView extends BorderPane implements FundsChangeListener {
    private final CrowdfundingController controller;
    private final Map<String, CampaignCard> campaignCards = new HashMap<>();
    private FlowPane campaignsContainer;
    private Label poolFundsLabel;
    private Label interestLabel;
    private Label dayLabel;
    private Label activeCampaignsLabel;
    private Label simulationStatusLabel;
    private Timeline updateTimeline;

    public CrowdfundingView(CrowdfundingController controller) {
        this.controller = controller;

        controller.getModel().addFundsChangeListener(this);
        setupMainLayout();
        startUIUpdates();
    }

    @Override
    public void onFundsAdded(String campaignName, double amount) {
        Platform.runLater(() -> {
            CampaignCard card = campaignCards.get(campaignName);
            if (card != null) {
                card.highlightPositive(amount);
            }
        });
    }

    @Override
    public void onFundsReturned(String campaignName, double amount) {
        Platform.runLater(() -> {
            CampaignCard card = campaignCards.get(campaignName);
            if (card != null) {
                card.highlightNegative(amount);
            }
        });
    }

    private void setupMainLayout() {
        HBox topPanel = createTopPanel();
        this.setTop(topPanel);

        campaignsContainer = new FlowPane(20, 20);
        campaignsContainer.setPadding(new Insets(20));
        campaignsContainer.setAlignment(Pos.TOP_LEFT);
        campaignsContainer.setStyle("-fx-background-color: #ecf0f1;");

        campaignsContainer.setPrefWrapLength(1200);
        campaignsContainer.setHgap(20);
        campaignsContainer.setVgap(20);

        ScrollPane scrollPane = new ScrollPane(campaignsContainer);
        scrollPane.setFitToHeight(true);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        this.setCenter(scrollPane);

        VBox leftPanel = createLeftPanel();
        this.setLeft(leftPanel);

        VBox rightPanel = createRightPanel();
        this.setRight(rightPanel);

        HBox bottomPanel = createBottomPanel();
        this.setBottom(bottomPanel);
    }

    private HBox createTopPanel() {
        HBox topPanel = new HBox(20);
        topPanel.setPadding(new Insets(15));
        topPanel.setStyle("-fx-background-color: #2c3e50;");
        topPanel.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Crowdfunding Simulation");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24; -fx-font-weight: bold;");

        simulationStatusLabel = new Label("Status: Stopped");
        simulationStatusLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 14;");

        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        topPanel.getChildren().addAll(titleLabel, simulationStatusLabel);

        return topPanel;
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(250);
        leftPanel.setStyle("-fx-background-color: #34495e;");

        Label title = new Label("Investment pool");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18;");

        VBox fundsBox = new VBox(5);
        fundsBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-background-radius: 5;");
        Label fundsTitle = new Label("Available funds:");
        fundsTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        poolFundsLabel = new Label("0.00₽");
        poolFundsLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 24; -fx-font-weight: bold;");
        fundsBox.getChildren().addAll(fundsTitle, poolFundsLabel);

        VBox interestBox = new VBox(5);
        interestBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-background-radius: 5;");
        Label interestTitle = new Label("Interest level:");
        interestTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        interestLabel = new Label("0.00");
        interestLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 18; -fx-font-weight: bold;");
        interestBox.getChildren().addAll(interestTitle, interestLabel);

        leftPanel.getChildren().addAll(title, fundsBox, interestBox);

        return leftPanel;
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setPrefWidth(200);
        rightPanel.setStyle("-fx-background-color: #34495e;");

        Label title = new Label("CONTROL");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16;");

        Button startBtn = new Button("START");
        startBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        startBtn.setOnAction(e -> {
            controller.getModel().startSimulation();
            simulationStatusLabel.setText("Status: Started");
        });

        Button stopBtn = new Button("STOP");
        stopBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        stopBtn.setOnAction(e -> {
            controller.getModel().setSimulationStatus(SimulationStatus.STOPPED);
            controller.getModel().stopSimulation();
            simulationStatusLabel.setText("Status: Stopped");
        });

        Button saveBtn = new Button("💾 SAVE");
        saveBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        saveBtn.setOnAction(e -> saveSimulation());

        Button loadBtn = new Button("📂 LOAD");
        loadBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        loadBtn.setOnAction(e -> loadSimulation());

        Button addCampaignBtn = new Button("+ CAMPAIGN");
        addCampaignBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        addCampaignBtn.setOnAction(e -> showAddCampaignDialog());

        rightPanel.getChildren().addAll(title, startBtn, stopBtn, saveBtn, loadBtn, addCampaignBtn);

        return rightPanel;
    }

    private void saveSimulation() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save the simulation");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Simulation files", "*.sim")
        );

        String fileName = "simulation_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".sim";
        fileChooser.setInitialFileName(fileName);

        File file = fileChooser.showSaveDialog(this.getScene().getWindow());
        if (file != null) {
            try {
                controller.saveSimulation(file);
                showSuccessAlert("Success", "The simulation was successfully saved to file:" + file.getName());
            } catch (Exception e) {
                showErrorAlert("Ошибка", "Failed to save simulation:" + e.getMessage());
            }
        }
    }

    private void loadSimulation() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load the simulation");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Simulation files", "*.sim")
        );

        File file = fileChooser.showOpenDialog(this.getScene().getWindow());
        if (file != null) {
            try {
                stopUpdates();

                campaignsContainer.getChildren().clear();
                campaignCards.clear();

                controller.loadSimulation(file);

                controller.getModel().addFundsChangeListener(this);

                startUIUpdates();

                showSuccessAlert("Success", "Simulation successfully loaded from file:" + file.getName());
            } catch (Exception e) {
                showErrorAlert("Error", "Failed to load simulation:" + e.getMessage());
                controller.getModel().addFundsChangeListener(this);
                startUIUpdates();
            }
        }
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private HBox createBottomPanel() {
        HBox bottomPanel = new HBox(30);
        bottomPanel.setPadding(new Insets(15));
        bottomPanel.setStyle("-fx-background-color: #2c3e50;");
        bottomPanel.setAlignment(Pos.CENTER_LEFT);

        VBox dayBox = new VBox(5);
        Label dayTitle = new Label("SIMULATION DAY");
        dayTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        dayLabel = new Label("0");
        dayLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;");
        dayBox.getChildren().addAll(dayTitle, dayLabel);

        VBox activeBox = new VBox(5);
        Label activeTitle = new Label("ACTIVE CAMPAIGNS");
        activeTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        activeCampaignsLabel = new Label("0");
        activeCampaignsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;");
        activeBox.getChildren().addAll(activeTitle, activeCampaignsLabel);

        VBox successBox = new VBox(5);
        Label successTitle = new Label("SUCCESSFUL CAMPAIGNS");
        successTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        Label successLabel = new Label("0");
        successLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 20; -fx-font-weight: bold;");
        successBox.getChildren().addAll(successTitle, successLabel);

        bottomPanel.getChildren().addAll(dayBox, activeBox, successBox);

        return bottomPanel;
    }

    private void showAddCampaignDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add a campaign");
        dialog.setHeaderText("Enter new campaign details");

        TextField nameField = new TextField();
        nameField.setPromptText("Campaign name");

        TextField targetField = new TextField();
        targetField.setPromptText("Target amount");

        TextField budgetField = new TextField();
        budgetField.setPromptText("Marketing budget");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Target:"), 0, 1);
        grid.add(targetField, 1, 1);
        grid.add(new Label("Budget:"), 0, 2);
        grid.add(budgetField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                try {
                    String name = nameField.getText();
                    double target = Double.parseDouble(targetField.getText());
                    double budget = Double.parseDouble(budgetField.getText());

                    if (!name.isEmpty() && target > 0 && budget >= 0) {
                        controller.createCampaign(name, target, budget);
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter valid numerical values.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void startUIUpdates() {
        updateTimeline = new Timeline(new KeyFrame(Duration.millis(500), e -> updateUI()));
        updateTimeline.setCycleCount(Animation.INDEFINITE);
        updateTimeline.play();
    }

    private void updateUI() {
        try {
            InvestmentPool pool = controller.getModel().getPool();
            Platform.runLater(() -> {
                poolFundsLabel.setText(String.format("%.2f₽", pool.getFunds()));
                interestLabel.setText(String.format("%.2f", pool.getInterestIndex()));

                SimulationStatus status = controller.getModel().getSimulationStatus();
                simulationStatusLabel.setText("Status: " + status.getDescription());

                switch (status) {
                    case RUNNING:
                        simulationStatusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14;");
                        break;
                    case STOPPED:
                        simulationStatusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14;");
                        break;
                    case COMPLETED_SUCCESS:
                        simulationStatusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14; -fx-font-weight: bold;");
                        break;
                    case COMPLETED_TIME:
                    case COMPLETED_NO_FUNDS:
                        simulationStatusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 14; -fx-font-weight: bold;");
                        break;
                }
            });

            List<Campaign> campaigns = controller.getModel().getCampaigns();
            Platform.runLater(() -> {
                if (campaignCards.size() != campaigns.size()) {
                    campaignsContainer.getChildren().clear();
                    campaignCards.clear();
                }

                for (Campaign campaign : campaigns) {
                    CampaignCard card = campaignCards.get(campaign.getName());
                    if (card == null) {
                        card = new CampaignCard(campaign, this::handleCampaignUpdate);
                        campaignCards.put(campaign.getName(), card);
                        campaignsContainer.getChildren().add(card);
                    } else {
                        card.updateData();
                    }
                }

                updateDashboard(campaigns);
            });

        } catch (Exception e) {
            System.err.println("Error in updateUI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleCampaignUpdate(String campaignName, double newTarget, double newBudget) {
        controller.updateCampaign(campaignName, newTarget, newBudget);
    }

    private void updateDashboard(List<Campaign> campaigns) {
        try {
            int currentDay = controller.getModel().getCurrentDay();
            dayLabel.setText(String.valueOf(currentDay));

            long activeCount = campaigns.stream()
                    .filter(c -> !c.isSuccessful())
                    .count();
            long successCount = campaigns.stream()
                    .filter(Campaign::isSuccessful)
                    .count();

            activeCampaignsLabel.setText(String.valueOf(activeCount));

            VBox successBox = (VBox) ((HBox) this.getBottom()).getChildren().get(2);
            Label successLabel = (Label) successBox.getChildren().get(1);
            successLabel.setText(String.valueOf(successCount));

        } catch (Exception e) {
            System.err.println("Error updating dashboard: " + e.getMessage());
        }
    }

    public void stopUpdates() {
        if (updateTimeline != null) {
            updateTimeline.stop();
        }

        if (controller != null && controller.getModel() != null) {
            controller.getModel().removeFundsChangeListener(this);
        }
    }
}