package ru.rsreu.crowdfundingsimulation.view;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ru.rsreu.crowdfundingsimulation.model.Campaign;

public class CampaignCard extends VBox {
    private final Campaign campaign;
    private final Label nameLabel;
    private final Label fundsLabel;
    private final Label targetLabel;
    private final Label budgetLabel;
    private final ProgressBar progressBar;
    private final Label positiveChangeLabel;
    private final Label negativeChangeLabel;
    private double previousFunds;
    private final ContextMenu contextMenu;
    private CampaignUpdateHandler updateHandler;

    public interface CampaignUpdateHandler {
        void onCampaignUpdate(String campaignName, double newTarget, double newBudget);
    }

    public CampaignCard(Campaign campaign, CampaignUpdateHandler updateHandler) {
        this.campaign = campaign;
        this.updateHandler = updateHandler;
        this.previousFunds = campaign.getFunds();

        this.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-padding: 15;");
        this.setSpacing(8);
        this.setPrefWidth(250);
        this.setMinWidth(250);
        this.setMaxWidth(250);

        nameLabel = new Label(campaign.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");

        fundsLabel = new Label();
        fundsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        fundsLabel.setAlignment(Pos.CENTER);

        HBox changesContainer = new HBox(10);
        changesContainer.setAlignment(Pos.CENTER);
        changesContainer.setPrefWidth(Double.MAX_VALUE);

        negativeChangeLabel = new Label();
        negativeChangeLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 12;");
        negativeChangeLabel.setVisible(false);
        negativeChangeLabel.setMinWidth(80);
        negativeChangeLabel.setAlignment(Pos.CENTER_LEFT);

        positiveChangeLabel = new Label();
        positiveChangeLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 12;");
        positiveChangeLabel.setVisible(false);
        positiveChangeLabel.setMinWidth(80);
        positiveChangeLabel.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(negativeChangeLabel, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(positiveChangeLabel, javafx.scene.layout.Priority.ALWAYS);

        changesContainer.getChildren().addAll(negativeChangeLabel, positiveChangeLabel);

        targetLabel = new Label();
        targetLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        budgetLabel = new Label();
        budgetLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        progressBar = new ProgressBar();
        progressBar.setPrefWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(12);
        progressBar.setStyle("-fx-accent: #3498db;");

        this.getChildren().addAll(nameLabel, fundsLabel, changesContainer, targetLabel, budgetLabel, progressBar);

        contextMenu = createContextMenu();

        this.setOnContextMenuRequested(event -> {
            contextMenu.show(this, event.getScreenX(), event.getScreenY());
            event.consume();
        });

        updateData();
    }

    private ContextMenu createContextMenu() {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = new MenuItem("Редактировать компанию");
        editItem.setOnAction(e -> showEditDialog());

        menu.getItems().add(editItem);
        return menu;
    }

    private void showEditDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Редактировать компанию");
        dialog.setHeaderText("Изменение данных компании: " + campaign.getName());

        TextField targetField = new TextField(String.valueOf(campaign.getTarget()));
        targetField.setPromptText("Целевая сумма");

        TextField budgetField = new TextField(String.valueOf(campaign.getMarketingBudget()));
        budgetField.setPromptText("Маркетинговый бюджет");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Целевая сумма:"), 0, 0);
        grid.add(targetField, 1, 0);
        grid.add(new Label("Маркетинговый бюджет:"), 0, 1);
        grid.add(budgetField, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                try {
                    double newTarget = Double.parseDouble(targetField.getText());
                    double newBudget = Double.parseDouble(budgetField.getText());

                    if (newTarget > 0 && newBudget >= 0) {
                        if (updateHandler != null) {
                            updateHandler.onCampaignUpdate(campaign.getName(), newTarget, newBudget);
                        }
                        return ButtonType.OK;
                    } else {
                        showAlert("Ошибка", "Значения должны быть положительными");
                    }
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Пожалуйста, введите корректные числовые значения");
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

    public void updateData() {
        double currentFunds = campaign.getFunds();

        fundsLabel.setText(String.format("₽%.2f", currentFunds));
        targetLabel.setText(String.format("Цель: ₽%.2f", campaign.getTarget()));
        budgetLabel.setText(String.format("Бюджет: ₽%.2f", campaign.getMarketingBudget()));

        double progress = campaign.getTarget() > 0 ? currentFunds / campaign.getTarget() : 0;
        progressBar.setProgress(progress);

        if (progress >= 1.0) {
            progressBar.setStyle("-fx-accent: #27ae60;");
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #27ae60;");
            nameLabel.setText(campaign.getName() + " ✓");
        } else if (progress >= 0.7) {
            progressBar.setStyle("-fx-accent: #f39c12;");
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");
            nameLabel.setText(campaign.getName());
        } else {
            progressBar.setStyle("-fx-accent: #3498db;");
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");
            nameLabel.setText(campaign.getName());
        }

        previousFunds = currentFunds;
    }

    public void highlightPositive(double amount) {
        positiveChangeLabel.setText(String.format("+₽%.2f", amount));
        positiveChangeLabel.setVisible(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            positiveChangeLabel.setVisible(false);
        });
        pause.play();
    }

    public void highlightNegative(double amount) {
        negativeChangeLabel.setText(String.format("-₽%.2f", amount));
        negativeChangeLabel.setVisible(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            negativeChangeLabel.setVisible(false);
        });
        pause.play();
    }
}