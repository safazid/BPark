package server;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * Utility class for sending emails using JavaMail API.
 */
public class EmailSender {

    // Sender email and app-specific password (used for authentication)
    private static final String FROM_EMAIL = "Aya.hoshan1234@gmail.com";
    private static final String PASSWORD = "fscj dswc jysn ybeo"; // App password from Google

    /**
     * Configures the mail session with SMTP properties for Gmail.
     * @return Session configured with SMTP settings and authentication.
     */
    private static Session getSession() {
        Properties props = new Properties();

        // SMTP server configuration
        props.put("mail.smtp.host", "smtp.gmail.com");         // Gmail SMTP server
        props.put("mail.smtp.port", "587");                    // TLS port
        props.put("mail.smtp.auth", "true");                   // Enable authentication
        props.put("mail.smtp.starttls.enable", "true");        // Enable STARTTLS
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");       // Ensure TLS 1.2
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");    // Trust Gmail SSL

        // Create session with authenticator using sender credentials
        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, PASSWORD);
            }
        });
    }

    /**
     * Sends a basic email with given recipient, subject, and body content.
     * @param to      Recipient email address
     * @param subject Email subject
     * @param content Email message body
     * @return true if sent successfully, false if error occurred
     */
    public static boolean sendEmail(String to, String subject, String content) {
        try {
            // Prepare message object
            Message message = new MimeMessage(getSession());
            message.setFrom(new InternetAddress(FROM_EMAIL, "BPARK System")); // Sender with display name
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(content);

            // Send the email
            Transport.send(message);
            return true;
        } catch (Exception e) {
            System.out.println("❌ Failed to send mail to: " + to);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Sends a specific email notification when a subscriber retrieves their vehicle late.
     * @param toEmail       Recipient subscriber email
     * @param parkingCode   Related parking code
     * @param minutesLate   How many minutes the user was late
     */
    public static void sendLateNotificationEmail(String toEmail, String parkingCode, int minutesLate) {
        try {
            // Create and compose message
            Message message = new MimeMessage(getSession());
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Late Vehicle Retrieval");

            // Message body
            String text = String.format(
                "Dear subscriber,\n\nYour vehicle with parking code %s was retrieved %d minutes late.\n" +
                "Please be aware that a fee may apply.\n\nThank you,\nBPARK",
                parkingCode, minutesLate
            );
            message.setText(text);

            // Send message
            Transport.send(message);
            System.out.println("📧 Late email sent to " + toEmail);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
    /**
     * Convenience method that delegates to {@link #sendEmail(String, String, String)}.
     * <p>
     * Can be used when no return value is needed or when a simpler name is preferred.
     * </p>
     *
     * @param to      the recipient's email address
     * @param subject the subject of the email
     * @param body    the body text of the email
     */
    public static void send(String to, String subject, String body) {
        sendEmail(to, subject, body);
    }
}
