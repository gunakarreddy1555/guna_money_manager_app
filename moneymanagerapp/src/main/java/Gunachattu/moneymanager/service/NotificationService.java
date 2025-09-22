package Gunachattu.moneymanager.service;

import Gunachattu.moneymanager.dto.ExpenseDTO;
import Gunachattu.moneymanager.entity.ProfileEntity;
import Gunachattu.moneymanager.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 22 * * *", zone = "IST")
    public void sendDailyIncomeExpenseReminder() {
        log.info("Job started: sendDailyIncomeExpenseReminder()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for (ProfileEntity profile : profiles) {
            String body = "Hi " + profile.getFullName() + ", <br><br>"
                    + "This is a friendly reminder to add your income and expenses for today in Money Manger..<br><br>"
                    + "<a href=" + frontendUrl + " style='display:inline-block;padding: 10px 20px; background-color:#4CAF50; color:#fff;text-decoration:none;border-radius: 5px; font-weight:bold;'>Go to Money Manager</a>"
                    + "<br><br>Best regards, <br>Money Manager Team";
            emailService.sendEmail(profile.getEmail(), "Daily Reminder to Add Income and Expenses", body);
        }

    }

    @Scheduled(cron = "0 0 23 * * *", zone = "IST")
    public void sendDailyExpenseSummary() {
        log.info("Job started: sendDailyExpenseSummary()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for (ProfileEntity profile : profiles) {
            List<ExpenseDTO> todaysExpenses = expenseService.getExpensesForUserOnDate(profile.getId(), LocalDate.now());
            if (!todaysExpenses.isEmpty()) {
                StringBuilder table = new StringBuilder();
                table.append("<table style='width:100%; border-collapse: collapse; font-family: Arial, sans-serif; box-shadow: 0 2px 8px rgba(0,0,0,0.1); border-radius: 8px; overflow: hidden;'>");
                table.append("<tr style='background-color:#4CAF50; color:white; text-align:left;'>")
                        .append("<th style='border:1px solid #ddd;padding: 12px;'>S.No</th>")
                        .append("<th style='border:1px solid #ddd;padding: 12px;'>Name</th>")
                        .append("<th style='border:1px solid #ddd;padding: 12px;'>💰 Amount</th>")
                        .append("<th style='border:1px solid #ddd;padding: 12px;'>📂 Category</th>")
                        .append("<th style='border:1px solid #ddd;padding: 12px;'>📅 Date</th>")
                        .append("</tr>");

                int i = 1;
                for (ExpenseDTO expenseDTO : todaysExpenses) {
                    String rowColor = (i % 2 == 0) ? "#f9f9f9" : "#ffffff"; // zebra striping
                    table.append("<tr style='background-color:").append(rowColor).append(";'>")
                            .append("<td style='border:1px solid #ddd; padding: 10px;'>").append(i++).append("</td>")
                            .append("<td style='border:1px solid #ddd; padding: 10px;'>").append(expenseDTO.getName()).append("</td>")
                            .append("<td style='border:1px solid #ddd; padding: 10px; color:#d9534f; font-weight:bold;'>₹ ")
                            .append(expenseDTO.getAmount()).append("</td>")
                            .append("<td style='border:1px solid #ddd; padding: 10px;'>")
                            .append(expenseDTO.getCategoryId() != null ? expenseDTO.getCategoryName() : "N/A").append("</td>")
                            .append("<td style='border:1px solid #ddd; padding: 10px;'>").append(expenseDTO.getDate()).append("</td>")
                            .append("</tr>");
                }
                table.append("</table>");

                String body = "<div style='font-family: Arial, sans-serif; color: #333; line-height:1.6;'>"
                        + "<h2 style='color:#4CAF50;'>🌟 Daily Expense Summary 🌟</h2>"
                        + "Hi <b>" + profile.getFullName() + "</b>, <br><br>"
                        + "Here is the summary of your expenses for today:<br><br>"
                        + table
                        + "<br><br><div style='padding:15px; background:#f4f4f4; border-radius:6px;'>"
                        + "💡 <i>Tip:</i> Keep tracking daily to save more effectively!"
                        + "</div><br>"
                        + "<p style='color:#555;'>Best regards,<br>"
                        + "<b style='color:#4CAF50;'>Gunakar Reddy</b><br>"
                        + "Money Manager Team</p>"
                        + "</div>";

                emailService.sendEmail(profile.getEmail(), "Your Daily Expense Summary", body);


            }
        }
        log.info("Job finished: sendDailyExpenseSummary()");
    }
}
