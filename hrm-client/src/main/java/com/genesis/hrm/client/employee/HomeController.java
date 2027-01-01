package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.Badge;
import com.genesis.hrm.client.common.Formats;
import com.genesis.hrm.client.common.Icon;
import com.genesis.hrm.client.common.Tables;
import com.genesis.hrm.client.employee.data.Employee;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.LeaveApplication;
import com.genesis.hrm.client.employee.data.LeaveBalance;
import com.genesis.hrm.client.employee.data.LeaveStatus;
import com.genesis.hrm.client.shell.Page;
import com.genesis.hrm.client.shell.WorkspaceController;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HomeController {

    private final WorkspaceController workspace;
    private final EmployeeService employees;

    @FXML
    private Label greeting;
    @FXML
    private Label dateLine;
    @FXML
    private HBox leaveDecisionBanner;
    @FXML
    private Icon leaveDecisionIcon;
    @FXML
    private Label leaveDecisionTitle;
    @FXML
    private Label leaveDecisionText;
    @FXML
    private HBox completeProfileBanner;
    @FXML
    private GridPane balances;
    @FXML
    private Button viewAllButton;
    @FXML
    private TableView<LeaveApplication> applications;
    @FXML
    private TableColumn<LeaveApplication, String> referenceColumn;
    @FXML
    private TableColumn<LeaveApplication, String> typeColumn;
    @FXML
    private TableColumn<LeaveApplication, LeaveApplication> datesColumn;
    @FXML
    private TableColumn<LeaveApplication, Integer> daysColumn;
    @FXML
    private TableColumn<LeaveApplication, LocalDate> submittedColumn;
    @FXML
    private TableColumn<LeaveApplication, LeaveStatus> statusColumn;
    @FXML
    private VBox noApplications;

    public HomeController(WorkspaceController workspace, EmployeeService employees) {
        this.workspace = workspace;
        this.employees = employees;
    }

    @FXML
    private void initialize() {
        Employee employee = employees.employee();
        greeting.setText((employee.isProfileComplete() ? timeOfDayGreeting() : "Welcome") + ", "
                + employee.preferredName());
        dateLine.setText(Formats.longDate(LocalDate.now()) + " · Leave year " + employees.leaveYear());
        show(completeProfileBanner, !employee.isProfileComplete());
        employees.unreadLeaveDecision().ifPresent(this::showLeaveDecision);

        List<LeaveBalance> leaveBalances = employees.leaveBalances();
        for (int i = 0; i < leaveBalances.size(); i++) {
            balances.add(balanceCard(leaveBalances.get(i)), i, 0);
        }
        setUpApplications();
    }

    private static String timeOfDayGreeting() {
        int hour = LocalTime.now().getHour();
        return hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
    }

    private void showLeaveDecision(LeaveApplication application) {
        boolean approved = application.status() == LeaveStatus.APPROVED;
        leaveDecisionBanner.getStyleClass().setAll("banner", approved ? "banner-success" : "banner-danger");
        leaveDecisionIcon.setGlyph(approved ? Icon.Glyph.CHECK_CIRCLE : Icon.Glyph.ALERT);
        leaveDecisionTitle.setText(approved ? "Leave approved" : "Leave rejected");
        leaveDecisionText.setText("Your " + application.leaveType() + " leave " + application.reference() + " ("
                + Formats.dateRange(application.start(), application.end()) + ", " + Formats.days(application.days())
                + ") was " + application.status().toString().toLowerCase() + " by " + application.decidedBy() + ".");
        show(leaveDecisionBanner, true);
    }

    private static Node balanceCard(LeaveBalance balance) {
        Label title = new Label(balance.leaveType().toUpperCase());
        title.getStyleClass().add("field-label");

        Label value = new Label(String.valueOf(balance.hasCap() ? balance.remainingDays() : balance.usedDays()));
        value.getStyleClass().add("stat-value");
        Label unit = new Label(balance.hasCap() ? "days remaining" : "days used");
        unit.getStyleClass().add("stat-unit");
        HBox figure = new HBox(value, unit);
        figure.getStyleClass().add("stat-figure");

        Node meter;
        Label caption;
        if (balance.hasCap()) {
            Region fill = new Region();
            fill.getStyleClass().add("meter-fill");
            StackPane track = new StackPane(fill);
            track.getStyleClass().add("meter");
            StackPane.setAlignment(fill, Pos.CENTER_LEFT);
            fill.maxWidthProperty().bind(track.widthProperty().multiply(balance.usedShare()));
            track.setAccessibleText(balance.usedDays() + " of " + balance.entitledDays() + " days used");
            meter = track;
            caption = new Label("Entitled " + balance.entitledDays() + " · Used " + balance.usedDays()
                    + " · Remaining " + balance.remainingDays());
        } else {
            // Takes the meter's 6px, so captions line up across cards; the text overflows it
            Label noCap = new Label("No cap · unpaid");
            noCap.getStyleClass().add("meter-note");
            StackPane slot = new StackPane(noCap);
            StackPane.setAlignment(noCap, Pos.CENTER_LEFT);
            slot.getStyleClass().add("meter");
            slot.setStyle("-fx-background-color: transparent;");
            meter = slot;
            caption = new Label("Entitled: no cap · Used " + balance.usedDays());
        }
        caption.getStyleClass().add("stat-caption");

        VBox card = new VBox(title, figure, meter, caption);
        card.getStyleClass().addAll("card", "stat-card");
        card.setMaxHeight(Double.MAX_VALUE);
        return card;
    }

    private void setUpApplications() {
        Tables.setUp(applications, 40, 0.16, 0.14, 0.26, 0.10, 0.16, 0.18);
        Tables.values(referenceColumn, LeaveApplication::reference);
        Tables.values(typeColumn, LeaveApplication::leaveType);
        Tables.showRow(datesColumn);
        Tables.textCells(datesColumn, application -> Formats.dateRange(application.start(), application.end()));
        datesColumn.setComparator(Comparator.comparing(LeaveApplication::start));
        Tables.values(daysColumn, LeaveApplication::days);
        Tables.values(submittedColumn, LeaveApplication::submitted);
        Tables.textCells(submittedColumn, Formats::date);
        Tables.values(statusColumn, LeaveApplication::status);
        Tables.graphicCells(statusColumn, status -> new Badge(status.toString(), LeaveStatuses.tone(status)));

        List<LeaveApplication> recent = employees.recentLeaveApplications();
        applications.getItems().setAll(recent);
        show(applications, !recent.isEmpty());
        show(viewAllButton, !recent.isEmpty());
        show(noApplications, recent.isEmpty());
    }

    @FXML
    private void dismissLeaveDecision() {
        employees.dismissLeaveDecision();
        show(leaveDecisionBanner, false);
    }

    @FXML
    private void completeProfile() {
        workspace.show(Page.PROFILE_EDIT);
    }

    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
