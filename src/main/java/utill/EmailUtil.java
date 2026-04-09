package utill;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

// reusable email sender
public class EmailUtil {

    private static final String SENDER = "shanmdahanayaka@gmail.com";
    private static final String APP_PASSWORD = "nixo ubxy urmo pmkh";

    // send email receipt to customer after order
    public static void sendReceipt(String recipientEmail, String customerName, String orderId, String orderDetails, double total) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        new Thread(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");

                Session session = Session.getInstance(props,
                        new javax.mail.Authenticator() {
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(SENDER, APP_PASSWORD);
                            }
                        }
                );

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(SENDER));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Clothify Store - Order Receipt #" + orderId);
                message.setText(
                        "Dear " + customerName + ",\n\n" +
                        "Thank you for shopping at Clothify Store!\n\n" +
                        "Order ID: " + orderId + "\n" +
                        "------------------------------------\n" +
                        orderDetails + "\n" +
                        "------------------------------------\n" +
                        "Total: Rs. " + String.format("%.2f", total) + "\n\n" +
                        "Thank you for your purchase!\n" +
                        "Clothify Store (PVT) Ltd.\n" +
                        "Contact: +94 123 456 789"
                );
                Transport.send(message);
                System.out.println("Receipt email sent to: " + recipientEmail);
            } catch (MessagingException e) {
                System.out.println("Failed to send receipt email: " + e.getMessage());
            }
        }).start();
    }
}
