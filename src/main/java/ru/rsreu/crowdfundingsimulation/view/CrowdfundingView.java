package ru.rsreu.crowdfundingsimulation.view;

import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ru.rsreu.crowdfundingsimulation.controller.CrowdfundingController;
import ru.rsreu.crowdfundingsimulation.listener.CampaignChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.FundsChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.PoolChangeListener;
import ru.rsreu.crowdfundingsimulation.listener.SimulationChangeListener;
import ru.rsreu.crowdfundingsimulation.model.SimulationStatus;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class CrowdfundingView extends BorderPane implements FundsChangeListener, PoolChangeListener,
        SimulationChangeListener, CampaignChangeListener {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final CrowdfundingController controller;
    private final Map<String, CampaignCard> campaignCards = new HashMap<>();
    private FlowPane campaignsContainer;
    private Label poolFundsLabel;
    private Label interestLabel;
    private Label dayLabel;
    private Label activeCampaignsLabel;
    private Label simulationStatusLabel;

    public CrowdfundingView(CrowdfundingController controller) {
        this.controller = controller;

        setupMainLayout();

        controller.addFundsChangeListener(this);
        controller.addPoolChangeListener(this);
        controller.addSimulationChangeListener(this);
        controller.addCampaignChangeListener(this);

        controller.notifyInitialState();
    }

    public void initStage(Stage stage) {
        Scene scene = new Scene(this, 1400, 800);
        stage.setTitle("Crowdfunding Simulation");
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            this.stopUpdates();
            controller.stopSimulation();
        });
    }

    private void setupMainLayout() {
        HBox topPanel = createTopPanel();
        this.setTop(topPanel);

        this.campaignsContainer = new FlowPane(20, 20);
        this.campaignsContainer.setPadding(new Insets(20));
        this.campaignsContainer.setAlignment(Pos.TOP_LEFT);
        this.campaignsContainer.setStyle("-fx-background-color: #ecf0f1;");

        this.campaignsContainer.setPrefWrapLength(1200);
        this.campaignsContainer.setHgap(20);
        this.campaignsContainer.setVgap(20);

        ScrollPane scrollPane = new ScrollPane(this.campaignsContainer);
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

        Label titleLabel = new Label(CrowdfundingView.RESOURCER.getString("view.name"));
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24; -fx-font-weight: bold;");

        this.simulationStatusLabel = new Label(CrowdfundingView.RESOURCER.getString("view.status.stopped"));
        this.simulationStatusLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 14;");

        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        topPanel.getChildren().addAll(titleLabel, this.simulationStatusLabel);

        return topPanel;
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(250);
        leftPanel.setStyle("-fx-background-color: #34495e;");

        Label title = new Label(CrowdfundingView.RESOURCER.getString("view.investment.pool"));
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18;");

        VBox fundsBox = new VBox(5);
        fundsBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-background-radius: 5;");
        Label fundsTitle = new Label(CrowdfundingView.RESOURCER.getString("view.available.funds"));
        fundsTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        this.poolFundsLabel = new Label(CrowdfundingView.RESOURCER.getString("view.init.funds") + "₽");
        this.poolFundsLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 24; -fx-font-weight: bold;");
        fundsBox.getChildren().addAll(fundsTitle, this.poolFundsLabel);

        VBox interestBox = new VBox(5);
        interestBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-background-radius: 5;");
        Label interestTitle = new Label(CrowdfundingView.RESOURCER.getString("view.interest.rate"));
        interestTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        this.interestLabel = new Label(CrowdfundingView.RESOURCER.getString("view.init.funds.value"));
        this.interestLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 18; -fx-font-weight: bold;");
        interestBox.getChildren().addAll(interestTitle, this.interestLabel);

        leftPanel.getChildren().addAll(title, fundsBox, interestBox);

        return leftPanel;
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setPrefWidth(200);
        rightPanel.setStyle("-fx-background-color: #34495e;");

        Label title = new Label(CrowdfundingView.RESOURCER.getString("view.control"));
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16;");

        Button startBtn = new Button(CrowdfundingView.RESOURCER.getString("view.start"));
        startBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        startBtn.setOnAction(e -> {
            this.controller.startSimulation();
        });

        Button stopBtn = new Button(CrowdfundingView.RESOURCER.getString("view.stop"));
        stopBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        stopBtn.setOnAction(e -> {
            this.controller.stopSimulation();
        });

        Button saveBtn = new Button("💾 " + CrowdfundingView.RESOURCER.getString("view.save"));
        saveBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        saveBtn.setOnAction(e -> saveSimulation());

        Button loadBtn = new Button("📂 " + CrowdfundingView.RESOURCER.getString("view.load"));
        loadBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        loadBtn.setOnAction(e -> loadSimulation());

        Button addCampaignBtn = new Button(CrowdfundingView.RESOURCER.getString("view.add.campaign"));
        addCampaignBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        addCampaignBtn.setOnAction(e -> showAddCampaignDialog());

        rightPanel.getChildren().addAll(title, startBtn, stopBtn, saveBtn, loadBtn, addCampaignBtn);

        return rightPanel;
    }

    private void saveSimulation() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(CrowdfundingView.RESOURCER.getString("view.save.simulation"));
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(CrowdfundingView.RESOURCER.getString("view.save.simulation.files"),
                        CrowdfundingView.RESOURCER.getString("view.save.simulation.files.extension"))
        );

        String fileName = CrowdfundingView.RESOURCER.getString("view.save.simulation.name") +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".sim";
        fileChooser.setInitialFileName(fileName);

        File file = fileChooser.showSaveDialog(this.getScene().getWindow());
        if (file != null) {
            try {
                this.controller.saveSimulation(file);
                showSuccessAlert(CrowdfundingView.RESOURCER.getString("view.save.success"),
                        CrowdfundingView.RESOURCER.getString("view.save.success.message") + file.getName());
            } catch (Exception e) {
                showErrorAlert(CrowdfundingView.RESOURCER.getString("view.save.unseccess"),
                        CrowdfundingView.RESOURCER.getString("view.save.unseccess.message") + e.getMessage());
            }
        }
    }

    private void loadSimulation() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(CrowdfundingView.RESOURCER.getString("view.load.simulation"));
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(CrowdfundingView.RESOURCER.getString("view.save.simulation.files"),
                        CrowdfundingView.RESOURCER.getString("view.save.simulation.files.extension"))
        );

        File file = fileChooser.showOpenDialog(this.getScene().getWindow());
        if (file != null) {
            try {
                this.controller.loadSimulation(file);
                showSuccessAlert(CrowdfundingView.RESOURCER.getString("view.save.success"),
                        CrowdfundingView.RESOURCER.getString("view.load.success.message") + file.getName());
            } catch (Exception e) {
                showErrorAlert(CrowdfundingView.RESOURCER.getString("view.save.unseccess"),
                        CrowdfundingView.RESOURCER.getString("view.load.unseccess.message") + e.getMessage());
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
        Label dayTitle = new Label(CrowdfundingView.RESOURCER.getString("view.simulation.days"));
        dayTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        this.dayLabel = new Label("0");
        this.dayLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;");
        dayBox.getChildren().addAll(dayTitle, this.dayLabel);

        VBox activeBox = new VBox(5);
        Label activeTitle = new Label(CrowdfundingView.RESOURCER.getString("view.active.campaigns"));
        activeTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        this.activeCampaignsLabel = new Label("0");
        this.activeCampaignsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;");
        activeBox.getChildren().addAll(activeTitle, this.activeCampaignsLabel);

        VBox successBox = new VBox(5);
        Label successTitle = new Label(CrowdfundingView.RESOURCER.getString("view.success.campaigns"));
        successTitle.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12;");

        Label successLabel = new Label("0");
        successLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 20; -fx-font-weight: bold;");
        successBox.getChildren().addAll(successTitle, successLabel);

        bottomPanel.getChildren().addAll(dayBox, activeBox, successBox);

        return bottomPanel;
    }

    private void showAddCampaignDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(CrowdfundingView.RESOURCER.getString("view.add.campaign.title"));
        dialog.setHeaderText(CrowdfundingView.RESOURCER.getString("view.add.campaign.enter.details"));

        TextField nameField = new TextField();
        nameField.setPromptText(CrowdfundingView.RESOURCER.getString("view.add.campaign.name"));

        TextField targetField = new TextField();
        targetField.setPromptText(CrowdfundingView.RESOURCER.getString("view.add.campaign.target"));

        TextField budgetField = new TextField();
        budgetField.setPromptText(CrowdfundingView.RESOURCER.getString("view.add.campaign.budget"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label(CrowdfundingView.RESOURCER.getString("view.add.campaign.enter.name")), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label(CrowdfundingView.RESOURCER.getString("view.add.campaign.enter.target")), 0, 1);
        grid.add(targetField, 1, 1);
        grid.add(new Label(CrowdfundingView.RESOURCER.getString("view.add.campaign.enter.budget")), 0, 2);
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
                        this.controller.createCampaign(name, target, budget);
                    }
                } catch (NumberFormatException e) {
                    showAlert(CrowdfundingView.RESOURCER.getString("view.save.unseccess"),
                            CrowdfundingView.RESOURCER.getString("campaign.card.edit.error.num.value"));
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

    private void handleCampaignUpdate(String campaignName, double newTarget, double newBudget) {
        this.controller.updateCampaign(campaignName, newTarget, newBudget);
    }

    private void updateDashboard() {
        long activeCount = 0;
        long successCount = 0;
        for (CampaignCard card : this.campaignCards.values()) {
            double progress = card.getTarget() > 0 ? card.getFunds() / card.getTarget() : 0;
            if (progress >= 1.0) {
                successCount++;
            } else {
                activeCount++;
            }
        }
        this.activeCampaignsLabel.setText(String.valueOf(activeCount));

        VBox successBox = (VBox) ((HBox) this.getBottom()).getChildren().get(2);
        Label successLabel = (Label) successBox.getChildren().get(1);
        successLabel.setText(String.valueOf(successCount));
    }

    public void stopUpdates() {
        this.controller.removeFundsChangeListener(this);
        this.controller.removePoolChangeListener(this);
        this.controller.removeSimulationChangeListener(this);
        this.controller.removeCampaignChangeListener(this);
    }

    @Override
    public void onFundsAdded(String campaignName, double amount) {
        Platform.runLater(() -> {
            CampaignCard card = this.campaignCards.get(campaignName);
            if (card != null) {
                card.addFunds(amount);
                card.highlightPositive(amount);
                card.updateData();
                updateDashboard();
            }
        });
    }

    @Override
    public void onFundsReturned(String campaignName, double amount) {
        Platform.runLater(() -> {
            CampaignCard card = this.campaignCards.get(campaignName);
            if (card != null) {
                card.returnFunds(amount);
                card.highlightNegative(amount);
                card.updateData();
                updateDashboard();
            }
        });
    }

    @Override
    public void onFundsChanged(double newFunds) {
        Platform.runLater(() -> this.poolFundsLabel.setText(String.format("%.2f₽", newFunds)));
    }

    @Override
    public void onInterestChanged(double newInterest) {
        Platform.runLater(() -> this.interestLabel.setText(String.format("%.2f", newInterest)));
    }

    @Override
    public void onCurrentDayChanged(int day) {
        Platform.runLater(() -> this.dayLabel.setText(String.valueOf(day)));
    }

    @Override
    public void onSimulationStatusChanged(SimulationStatus status) {
        Platform.runLater(() -> {
            this.simulationStatusLabel.setText("Status: " + status.getDescription());
            switch (status) {
                case RUNNING:
                    this.simulationStatusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14;");
                    break;
                case STOPPED:
                    this.simulationStatusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14;");
                    break;
                case COMPLETED_SUCCESS:
                    this.simulationStatusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14; -fx-font-weight: bold;");
                    break;
                case COMPLETED_TIME:
                case COMPLETED_NO_FUNDS:
                    this.simulationStatusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 14; -fx-font-weight: bold;");
                    break;
            }
        });
    }

    @Override
    public void onCampaignsCleared() {
        Platform.runLater(() -> {
            this.campaignsContainer.getChildren().clear();
            this.campaignCards.clear();
            updateDashboard();
        });
    }

    @Override
    public void onCampaignAdded(String name, double target, double marketingBudget) {
        Platform.runLater(() -> {
            if (!this.campaignCards.containsKey(name)) {
                CampaignCard card = new CampaignCard(name, target, marketingBudget, this::handleCampaignUpdate);
                this.campaignCards.put(name, card);
                this.campaignsContainer.getChildren().add(card);
                updateDashboard();
            }
        });
    }

    @Override
    public void onCampaignTargetChanged(String name, double newTarget) {
        Platform.runLater(() -> {
            CampaignCard card = this.campaignCards.get(name);
            if (card != null) {
                card.setTarget(newTarget);
                card.updateData();
                updateDashboard();
            }
        });
    }

    @Override
    public void onCampaignMarketingChanged(String name, double newMarketingBudget) {
        Platform.runLater(() -> {
            CampaignCard card = this.campaignCards.get(name);
            if (card != null) {
                card.setMarketingBudget(newMarketingBudget);
                card.updateData();
                updateDashboard();
            }
        });
    }
}