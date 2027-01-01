package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.Formats;
import com.genesis.hrm.client.employee.data.Employee;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.IdType;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileSummaryController {

    private final EmployeeService employees;

    @FXML
    private Label avatar;
    @FXML
    private Label name;
    @FXML
    private Label details;

    public ProfileSummaryController(EmployeeService employees) {
        this.employees = employees;
    }

    @FXML
    private void initialize() {
        Employee employee = employees.employee();
        avatar.setText(employee.initials());
        name.setText(employee.fullName());
        details.setText(employee.employeeId() + " · Joined " + Formats.date(employee.joined()) + " · "
                + (employee.idType() == IdType.IC ? "IC" : "Passport") + " " + employee.idNumber());
    }
}
