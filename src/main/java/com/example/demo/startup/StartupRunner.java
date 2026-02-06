package com.example.demo.startup;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.demo.client.ApiClient;
import com.example.demo.model.WebhookResponse;

@Component
public class StartupRunner implements CommandLineRunner {

    private final ApiClient apiClient;

    public StartupRunner(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public void run(String... args) {

        WebhookResponse response = apiClient.generateWebhook();

        String finalSqlQuery =
            "SELECT d.department_name AS DEPARTMENT_NAME, " +
            "emp_salary.total_salary AS SALARY, " +
            "CONCAT(e.first_name, ' ', e.last_name) AS EMPLOYEE_NAME, " +
            "TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE " +
            "FROM ( " +
            " SELECT e.emp_id, e.department, SUM(p.amount) AS total_salary, " +
            " RANK() OVER (PARTITION BY e.department ORDER BY SUM(p.amount) DESC) AS salary_rank " +
            " FROM employee e " +
            " JOIN payments p ON e.emp_id = p.emp_id " +
            " WHERE DAY(p.payment_time) <> 1 " +
            " GROUP BY e.emp_id, e.department " +
            ") emp_salary " +
            "JOIN employee e ON emp_salary.emp_id = e.emp_id " +
            "JOIN department d ON emp_salary.department = d.department_id " +
            "WHERE emp_salary.salary_rank = 1";

        apiClient.submitSolution(
                response.getWebhook(),
                response.getAccessToken(),
                finalSqlQuery
        );
    }
}
