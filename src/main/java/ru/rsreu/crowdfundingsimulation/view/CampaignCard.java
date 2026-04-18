package ru.rsreu.crowdfundingsimulation.view;

import com.prutzkow.resourcer.ProjectResourcer;
import com.prutzkow.resourcer.Resourcer;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class CampaignCard extends VBox {
    private static final Resourcer RESOURCER = ProjectResourcer.getInstance();

    private final long campaignId;
    private final String name;
    private double funds = 0.0;
    private double target;
    private double marketingBudget;
    private final Label nameLabel;
    private final Label fundsLabel;
    private final Label targetLabel;
    private final Label budgetLabel;
    private final ProgressBar progressBar;
    private final Label positiveChangeLabel;
    private final Label negativeChangeLabel;
    private final ContextMenu contextMenu;
    private final CampaignUpdateHandler updateHandler;

    public CampaignCard(long campaignId, String name, double target, double marketingBudget, CampaignUpdateHandler updateHandler) {
        this.campaignId = campaignId;
        this.name = name;
        this.target = target;
        this.marketingBudget = marketingBudget;
        this.updateHandler = updateHandler;

        this.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-padding: 15;");
        this.setSpacing(8);
        this.setPrefWidth(250);
        this.setMinWidth(250);
        this.setMaxWidth(250);

        this.nameLabel = new Label(this.name);
        this.nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");

        this.fundsLabel = new Label();
        this.fundsLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox changesContainer = new HBox(10);
        changesContainer.setAlignment(Pos.CENTER);
        changesContainer.setPrefWidth(Double.MAX_VALUE);

        this.negativeChangeLabel = new Label();
        this.negativeChangeLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 12;");
        this.negativeChangeLabel.setVisible(false);
        this.negativeChangeLabel.setMinWidth(80);
        this.negativeChangeLabel.setAlignment(Pos.CENTER_LEFT);

        this.positiveChangeLabel = new Label();
        this.positiveChangeLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 12;");
        this.positiveChangeLabel.setVisible(false);
        this.positiveChangeLabel.setMinWidth(80);
        this.positiveChangeLabel.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(this.negativeChangeLabel, Priority.ALWAYS);
        HBox.setHgrow(this.positiveChangeLabel, Priority.ALWAYS);

        changesContainer.getChildren().addAll(this.negativeChangeLabel, this.positiveChangeLabel);

        this.targetLabel = new Label();
        this.targetLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        this.budgetLabel = new Label();
        this.budgetLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        this.progressBar = new ProgressBar();
        this.progressBar.setPrefWidth(Double.MAX_VALUE);
        this.progressBar.setPrefHeight(12);
        this.progressBar.setStyle("-fx-accent: #3498db;");

        this.getChildren().addAll(this.nameLabel, this.fundsLabel, changesContainer,
                this.targetLabel, this.budgetLabel, this.progressBar);

        this.contextMenu = createContextMenu();

        this.setOnContextMenuRequested(event -> {
            this.contextMenu.show(this, event.getScreenX(), event.getScreenY());
            event.consume();
        });

        updateData();
    }

    public String getName() {
        return this.name;
    }

    public double getFunds() {
        return this.funds;
    }

    public double getTarget() {
        return this.target;
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public void setMarketingBudget(double marketingBudget) {
        this.marketingBudget = marketingBudget;
    }

    public void addFunds(double amount) {
        this.funds += amount;
    }

    public void returnFunds(double amount) {
        this.funds -= amount;
    }

    private ContextMenu createContextMenu() {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = new MenuItem(CampaignCard.RESOURCER.getString("campaign.card.edit"));
        editItem.setOnAction(e -> showEditDialog());

        menu.getItems().add(editItem);
        return menu;
    }

    private void showEditDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(CampaignCard.RESOURCER.getString("campaign.card.edit"));
        dialog.setHeaderText(CampaignCard.RESOURCER.getString("campaign.card.edit.data") + this.name);

        TextField targetField = new TextField(String.valueOf(this.target));
        targetField.setPromptText(CampaignCard.RESOURCER.getString("campaign.card.edit.target.amount"));

        TextField budgetField = new TextField(String.valueOf(this.marketingBudget));
        budgetField.setPromptText(CampaignCard.RESOURCER.getString("campaign.card.edit.marketing.budget"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label(CampaignCard.RESOURCER.getString("campaign.card.edit.target.amount")), 0, 0);
        grid.add(targetField, 1, 0);
        grid.add(new Label(CampaignCard.RESOURCER.getString("campaign.card.edit.marketing.budget")), 0, 1);
        grid.add(budgetField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                try {
                    double newTarget = Double.parseDouble(targetField.getText());
                    double newBudget = Double.parseDouble(budgetField.getText());

                    if (newTarget > 0 && newBudget >= 0) {
                        if (this.updateHandler != null) {
                            this.updateHandler.onCampaignUpdate(this.campaignId, newTarget, newBudget);
                        }
                        return ButtonType.OK;
                    } else {
                        showAlert(CampaignCard.RESOURCER.getString("campaign.card.edit.error"),
                                CampaignCard.RESOURCER.getString("campaign.card.edit.error.positive.value"));
                    }
                } catch (NumberFormatException e) {
                    showAlert(CampaignCard.RESOURCER.getString("campaign.card.edit.error"),
                            CampaignCard.RESOURCER.getString("campaign.card.edit.error.num.value"));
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
        this.fundsLabel.setText(String.format(CampaignCard.RESOURCER.getString("campaign.card.update.funds") + "₽",
                this.funds));
        this.targetLabel.setText(String.format(CampaignCard.RESOURCER.getString("campaign.card.update.target") + "₽",
                this.target));
        this.budgetLabel.setText(String.format(CampaignCard.RESOURCER.getString("campaign.card.update.budget") + "₽",
                this.marketingBudget));

        double progress = this.target > 0 ? this.funds / this.target : 0;
        this.progressBar.setProgress(progress);

        if (progress >= 1.0) {
            this.progressBar.setStyle("-fx-accent: #27ae60;");
            this.nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #27ae60;");
            this.nameLabel.setText(this.name + " ✓");
        } else if (progress >= 0.7) {
            this.progressBar.setStyle("-fx-accent: #f39c12;");
            this.nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");
            this.nameLabel.setText(this.name);
        } else {
            this.progressBar.setStyle("-fx-accent: #3498db;");
            this.nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");
            this.nameLabel.setText(this.name);
        }
    }

    public void highlightPositive(double amount) {
        this.positiveChangeLabel.setText(String.format(CampaignCard.RESOURCER.getString("campaign.card.update.plus.funds") + "₽",
                amount));
        this.positiveChangeLabel.setVisible(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            this.positiveChangeLabel.setVisible(false);
        });
        pause.play();
    }

    public void highlightNegative(double amount) {
        this.negativeChangeLabel.setText(String.format(CampaignCard.RESOURCER.getString("campaign.card.update.minus.funds") + "₽",
                amount));
        this.negativeChangeLabel.setVisible(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            this.negativeChangeLabel.setVisible(false);
        });
        pause.play();
    }
}