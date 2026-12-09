package server;

import java.sql.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * DBHandler is the main class responsible for managing all database operations
 * for the BPARK system. It handles user authentication, reservations, 
 * vehicle deliveries and retrievals, parking spot management, 
 * parking history tracking, and report generation.
 *
 * It provides static utility methods to:
 * - Connect to the database
 * - Validate login credentials
 * - Manage subscribers and reservations
 * - Handle parking events (delivery, retrieval, extension)
 * - Generate statistical and historical reports
 *
 * All operations are performed via JDBC using MySQL.
 */
public class DBHandler {
	
	// ===================== Database Connection =====================

	// Define the JDBC URL for the MySQL database, including timezone and SSL settings
	private static final String URL = "jdbc:mysql://localhost:3306/bpark?serverTimezone=Asia/Jerusalem&useSSL=false&allowPublicKeyRetrieval=true";
	private static final String USER = "root"; // MySQL database username
	private static final String PASSWORD = "Aa123456";// MySQL database password
	/**
	 * Establishes and returns a connection to the MySQL database.
	 *
	 * @return Connection object if successful, or null if connection fails
	 */
	public static Connection getConnection() {
	    try {
	        // Attempt to establish a connection using the defined URL, user, and password
	        return DriverManager.getConnection(URL, USER, PASSWORD);
	    } catch (SQLException e) {
	        // Print error stack trace if connection fails and return null
	        e.printStackTrace();
	        return null;
	    }
	}
	// ===================== Code Generation =====================

	/**
	 * Generates a unique parking code for the given subscriber, updates it in the database,
	 * and returns the generated code.
	 *
	 * @param subscriberCode the subscriber's unique identifier
	 * @return the generated parking code if successful, or null otherwise
	 */
	public static String generateParkingCodeFor(int subscriberCode) {
	    String parkingCode;
	    String update = "UPDATE subscribers SET parking_code = ? WHERE subscriber_code = ?";

	    try (Connection conn = DBHandler.getConnection()) {
	        // Generate a unique parking code
	        parkingCode = generateUniqueParkingCode(conn);

	        // Update the subscriber record with the new parking code
	        try (PreparedStatement stmt = conn.prepareStatement(update)) {
	            stmt.setString(1, parkingCode);
	            stmt.setInt(2, subscriberCode);

	            int rows = stmt.executeUpdate(); // Execute update

	            if (rows > 0) {
	                System.out.println("✅ Unique parking code assigned to subscriber " + subscriberCode + ": " + parkingCode);
	                return parkingCode;
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return null; // Return null if generation or update failed
	}

	/**
	 * Generates a unique approval code (for reservations) by checking that it doesn't already exist in the database.
	 *
	 * @param conn active database connection
	 * @return a unique approval code (e.g. R83425)
	 * @throws SQLException if database query fails
	 */
	private static String generateUniqueApprovalCode(Connection conn) throws SQLException {
	    String code;
	    String checkQuery = "SELECT COUNT(*) FROM reservations WHERE approval_code = ?";
	    Random rand = new Random();

	    do {
	        // Generate random approval code starting with 'R' followed by up to 5 digits
	        code = "R" + rand.nextInt(100000);

	        try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
	            checkStmt.setString(1, code);
	            ResultSet rs = checkStmt.executeQuery();

	            // If no existing reservation uses this code, we break
	            if (rs.next() && rs.getInt(1) == 0) {
	                break;
	            }
	        }

	    } while (true); // Keep generating until a unique code is found

	    return code;
	}

	/**
	 * Generates a unique parking code (for parking events) by ensuring it does not exist in the database.
	 *
	 * @param conn active database connection
	 * @return a unique parking code (e.g. P23517)
	 * @throws SQLException if database query fails
	 */
	private static String generateUniqueParkingCode(Connection conn) throws SQLException {
	    String code;
	    String checkQuery = "SELECT COUNT(*) FROM parking_events WHERE parking_code = ?";

	    do {
	        // Generate random parking code starting with 'P' followed by up to 5 digits
	        code = "P" + (int)(Math.random() * 100000);

	        try (PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
	            stmt.setString(1, code);
	            ResultSet rs = stmt.executeQuery();
	            rs.next();

	            // If this parking code is not found in the DB, it is unique
	            if (rs.getInt(1) == 0) break;
	        }

	    } while (true); // Loop until we find a code not already in use

	    return code;
	}

	// ===================== Login / Authentication =====================

	/**
	 * General method to verify username and password against a specific table.
	 *
	 * @param table    name of the table (e.g., "subscribers", "attendants", "managers")
	 * @param username the username to check
	 * @param password the password to check
	 * @return true if a matching user exists, false otherwise
	 */
	private static boolean verifyLogin(String table, String username, String password) {
	    String query = "SELECT 1 FROM " + table + " WHERE username = ? AND password = ?";
	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setString(1, username);
	        stmt.setString(2, password);
	        try (ResultSet rs = stmt.executeQuery()) {
	            return rs.next(); // Returns true if any row is found
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}

    /**
     * Verifies subscriber credentials using the {@code subscribers} table.
     *
     * @param username the subscriber's username
     * @param password the subscriber's password
     * @return {@code true} if the credentials are valid, {@code false} otherwise
     */
	public static boolean verifySubscriberLogin(String username, String password) {
	    return verifyLogin("subscribers", username, password);
	}

    /**
     * Verifies attendant credentials using the {@code attendants} table.
     *
     * @param username the attendant's username
     * @param password the attendant's password
     * @return {@code true} if the credentials are valid, {@code false} otherwise
     */
	public static boolean verifyAttendantLogin(String username, String password) {
	    return verifyLogin("attendants", username, password);
	}

    /**
     * Verifies manager credentials using the {@code managers} table.
     *
     * @param username the manager's username
     * @param password the manager's password
     * @return {@code true} if the credentials are valid, {@code false} otherwise
     */
	public static boolean verifyManagerLogin(String username, String password) {
	    return verifyLogin("managers", username, password);
	}

	/**
	 * Verifies if a subscriber code exists in the subscribers table.
	 *
	 * @param code the subscriber code to check
	 * @return true if it exists, false otherwise
	 */
	public static boolean verifySubscriberCode(int code) {
	    String query = "SELECT 1 FROM subscribers WHERE subscriber_code = ?";
	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setInt(1, code);
	        try (ResultSet rs = stmt.executeQuery()) {
	            return rs.next(); // Return true if a record is found
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}

	/**
	 * Determines the role (subscriber, attendant, or manager) based on username and password.
	 *
	 * @param username the username to check
	 * @param password the password to check
	 * @return one of "subscriber", "attendant", "manager", "not_found", or "error"
	 */
	public static String getUserRole(String username, String password) {
	    String[] roles = {"subscriber", "attendant", "manager"};
	    String[] tables = {"subscribers", "attendants", "managers"};

	    try (Connection conn = getConnection()) {
	        for (int i = 0; i < tables.length; i++) {
	            String query = "SELECT 1 FROM " + tables[i] + " WHERE username = ? AND password = ?";
	            try (PreparedStatement stmt = conn.prepareStatement(query)) {
	                stmt.setString(1, username);
	                stmt.setString(2, password);
	                try (ResultSet rs = stmt.executeQuery()) {
	                    if (rs.next()) return roles[i]; // Return role if found
	                }
	            }
	        }
	        return "not_found"; // No match in any table
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return "error"; // Database error occurred
	    }
	}

	/**
	 * Checks whether a specific parking code belongs to a subscriber.
	 * It checks the latest event of that parking code and confirms it's a 'delivery'.
	 *
	 * @param parkingCode     the code to check ownership for
	 * @param subscriberCode  the subscriber's code
	 * @return true if the latest event for the code belongs to the subscriber and is a delivery, false otherwise
	 */
	public static boolean isParkingCodeOwnedBySubscriber(String parkingCode, int subscriberCode) {
	    String query = """
	        SELECT event_type 
	        FROM parking_events 
	        WHERE parking_code = ? AND subscriber_code = ? 
	        ORDER BY event_id DESC 
	        LIMIT 1
	    """;

	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {

	        stmt.setString(1, parkingCode);
	        stmt.setInt(2, subscriberCode);

	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                String eventType = rs.getString("event_type");
	                boolean isOwned = "delivery".equalsIgnoreCase(eventType);
	                System.out.printf("🧾 Ownership Check → Code=%s, Subscriber=%d, Event=%s → %s%n",
	                                  parkingCode, subscriberCode, eventType, isOwned ? "✅ Yes" : "❌ No");
	                return isOwned;
	            } else {
	                System.out.printf("❌ No parking event found for code %s and subscriber %d%n",
	                                  parkingCode, subscriberCode);
	                return false;
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	// ===================== Subscriber Management =====================

    /**
     * Fetches a specific field value for a subscriber from the database using a WHERE condition.
     *
     * @param <T>          the expected return type
     * @param selectColumn the name of the column to retrieve (e.g., "email")
     * @param whereColumn  the name of the column to filter on (e.g., "subscriber_code")
     * @param value        the value to match in the WHERE clause
     * @param type         the class type of the expected result (e.g., {@code String.class}, {@code Integer.class})
     * @return the retrieved value cast to type {@code T}, or {@code null} if no result is found
     */
	private static <T> T getSubscriberField(String selectColumn, String whereColumn, Object value, Class<T> type) {
	    String query = "SELECT " + selectColumn + " FROM subscribers WHERE " + whereColumn + " = ?";
	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setObject(1, value);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                return rs.getObject(selectColumn, type);
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}

	/**
	 * Retrieves the subscriber code associated with the given username.
	 *
	 * @param username the subscriber's username
	 * @return the subscriber code if found, or -1 if not found
	 */
	public static int getSubscriberCode(String username) {
	    Integer code = getSubscriberField("subscriber_code", "username", username, Integer.class);
	    return code != null ? code : -1;
	}

	/**
	 * Retrieves the subscriber code based on the given password.
	 *
	 * @param password the subscriber's password
	 * @return the subscriber code if found, or -1 if not found
	 */
	public static int getSubscriberCodeByPassword(String password) {
	    Integer code = getSubscriberField("subscriber_code", "password", password, Integer.class);
	    return code != null ? code : -1;
	}

	/**
	 * Retrieves the subscriber's username using their subscriber code.
	 *
	 * @param code the subscriber code
	 * @return the corresponding username, or null if not found
	 */
	public static String getSubscriberUsernameByCode(int code) {
	    return getSubscriberField("username", "subscriber_code", code, String.class);
	}

	/**
	 * Retrieves the subscriber code using their tag ID.
	 *
	 * @param tagId the tag ID associated with the subscriber
	 * @return the corresponding subscriber code, or -1 if not found
	 */
	public static int getSubscriberCodeByTagID(String tagId) {
	    Integer code = getSubscriberField("subscriber_code", "tagID", tagId, Integer.class);
	    return code != null ? code : -1;
	}

	/**
	 * Updates a subscriber's phone number and/or email address.
	 * <p>
	 * The method first retrieves the current phone and email for the subscriber
	 * and compares them to the new values provided. It avoids unnecessary updates
	 * if the values are unchanged or empty.
	 * </p>
	 *
	 * @param subscriberCode the unique identifier of the subscriber whose details should be updated
	 * @param phone the new phone number to update (nullable or empty string to skip)
	 * @param email the new email address to update (nullable or empty string to skip)
	 * @return a response string indicating the outcome:
	 * <ul>
	 *   <li><code>"update_response:success"</code> – if the update was successful</li>
	 *   <li><code>"update_response:same_phone"</code> – if the new phone is the same as the current one</li>
	 *   <li><code>"update_response:same_email"</code> – if the new email is the same as the current one</li>
	 *   <li><code>"update_response:no_changes"</code> – if no valid (non-empty) fields were provided to update</li>
	 *   <li><code>"update_response:fail"</code> – if the update query did not affect any rows</li>
	 *   <li><code>"update_response:error"</code> – if a SQL exception occurred during execution</li>
	 * </ul>
	 */
	public static String updateSubscriberDetails(int subscriberCode, String phone, String email) {
	    StringBuilder query = new StringBuilder("UPDATE subscribers SET ");
	    List<String> updates = new ArrayList<>();
	    List<Object> params = new ArrayList<>();

	    //Check current data in DB
	    try (Connection conn = getConnection()) {
	        String checkSql = "SELECT phone, email FROM subscribers WHERE subscriber_code = ?";
	        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
	        checkStmt.setInt(1, subscriberCode);
	        ResultSet rs = checkStmt.executeQuery();

	        if (rs.next()) {
	            String currentPhone = rs.getString("phone");
	            String currentEmail = rs.getString("email");

	            if (phone != null && phone.equals(currentPhone)) {
	                return "update_response:same_phone";
	            }
	            if (email != null && email.equals(currentEmail)) {
	                return "update_response:same_email";
	            }
	        }

	        // create update!!
	        if (phone != null && !phone.trim().isEmpty() && !"null".equalsIgnoreCase(phone)) {
	            updates.add("phone = ?");
	            params.add(phone);
	        }

	        if (email != null && !email.trim().isEmpty() && !"null".equalsIgnoreCase(email)) {
	            updates.add("email = ?");
	            params.add(email);
	        }

	        if (updates.isEmpty()) return "update_response:no_changes";

	        query.append(String.join(", ", updates)).append(" WHERE subscriber_code = ?");
	        params.add(subscriberCode);

	        try (PreparedStatement stmt = conn.prepareStatement(query.toString())) {
	            for (int i = 0; i < params.size(); i++) {
	                stmt.setObject(i + 1, params.get(i));
	            }

	            int rowsAffected = stmt.executeUpdate();
	            return (rowsAffected == 1) ? "update_response:success" : "update_response:fail";
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return "update_response:error";
	    }
	}


	/**
	 * Add a new subscriber to the database.
	 *
	 * @param username subscriber username
	 * @param password subscriber password
	 * @param phone    subscriber phone
	 * @param email    subscriber email
	 * @return generated subscriber ID, or -1 on failure
	 */
	public static int addSubscriber(String username, String password, String phone, String email) {
	    String query = "INSERT INTO subscribers (username, password, phone, email) VALUES (?, ?, ?, ?)";
	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
	        stmt.setString(1, username);
	        stmt.setString(2, password);
	        stmt.setString(3, phone);
	        stmt.setString(4, email);
	        int affected = stmt.executeUpdate();
	        if (affected == 1) {
	            ResultSet rs = stmt.getGeneratedKeys();
	            if (rs.next()) return rs.getInt(1);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return -1;
	}

	/**
	 * Adds a new subscriber to the database after checking for duplicate fields (username, phone, or email).
	 *
	 * <p>This method first verifies that the provided username, phone number, and email are unique.
	 * If a duplicate is found, it returns a failure string with the reason.
	 * Otherwise, it proceeds to insert the new subscriber record into the database.</p>
	 *
	 * @param username the desired username of the new subscriber
	 * @param password the subscriber's password
	 * @param phone the subscriber's phone number
	 * @param email the subscriber's email address
	 * @return a result string:
	 *         <ul>
	 *             <li><code>"success"</code> – if the subscriber was added successfully</li>
	 *             <li><code>"fail:username_exists"</code> – if the username already exists</li>
	 *             <li><code>"fail:phone_exists"</code> – if the phone number is already in use</li>
	 *             <li><code>"fail:email_exists"</code> – if the email address is already registered</li>
	 *             <li><code>"fail:db_error"</code> – if a database error occurred while inserting</li>
	 *         </ul>
	 */
	public static String addSubscriberWithCheck(String username, String password, String phone, String email) {
	    String conflict = checkDuplicateField(username, phone, email);
	    if (conflict != null) return "fail:" + conflict;

	    int id = addSubscriber(username, password, phone, email);
	    return (id != -1) ? "success" : "fail:db_error";
	}
	/**
	 * Checks if any of the provided subscriber fields (username, phone, email) already exist in the database.
	 *
	 * <p>This method performs a SQL query to determine if there are existing entries
	 * that match the given username, phone, or email. It returns a string indicating
	 * the type of conflict found.</p>
	 *
	 * @param username the username to check for duplication
	 * @param phone the phone number to check for duplication
	 * @param email the email address to check for duplication
	 * @return a string indicating the conflict type:
	 *         <ul>
	 *             <li><code>"username_exists"</code> – if the username already exists</li>
	 *             <li><code>"phone_exists"</code> – if the phone number is already in use</li>
	 *             <li><code>"email_exists"</code> – if the email address is already registered</li>
	 *             <li><code>null</code> – if no conflicts were found</li>
	 *         </ul>
	 */
	private static String checkDuplicateField(String username, String phone, String email) {
	    String query = "SELECT username, phone, email FROM subscribers WHERE username = ? OR phone = ? OR email = ?";
	    try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setString(1, username);
	        stmt.setString(2, phone);
	        stmt.setString(3, email);
	        ResultSet rs = stmt.executeQuery();
	        while (rs.next()) {
	            if (username.equals(rs.getString("username"))) return "username_exists";
	            if (phone.equals(rs.getString("phone"))) return "phone_exists";
	            if (email.equals(rs.getString("email"))) return "email_exists";
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	/**
	 * Retrieves all subscribers as a list of formatted strings.
	 * <p>
	 * Each string is formatted as: {@code subscriber_code,username,phone,email}.
	 * </p>
	 *
	 * @return a list of strings representing all subscribers in the database
	 */
	public static ArrayList<String> getAllSubscribers() {
	    ArrayList<String> list = new ArrayList<>();
	    String query = "SELECT subscriber_code, username, phone, email FROM subscribers";
	    try (Connection conn = getConnection();
	         PreparedStatement stmt = conn.prepareStatement(query);
	         ResultSet rs = stmt.executeQuery()) {
	        while (rs.next()) {
	            String row = String.format("%d,%s,%s,%s",
	                rs.getInt("subscriber_code"),
	                rs.getString("username"),
	                rs.getString("phone"),
	                rs.getString("email")
	            );
	            list.add(row);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return list;
	}

	/**
	 * Retrieves a subscriber's phone number based on their subscriber code.
	 *
	 * @param subscriberCode the unique code identifying the subscriber
	 * @return the subscriber's phone number, or {@code null} if not found
	 */
	public static String getPhoneOfSubscriber(int subscriberCode) {
	    return getSubscriberField("phone", "subscriber_code", subscriberCode, String.class);
	}
	
	/**
	 * Retrieves a subscriber's email address based on their subscriber code.
	 *
	 * @param subscriberCode the unique code identifying the subscriber
	 * @return the subscriber's email address, or {@code null} if not found
	 */
	public static String getEmailOfSubscriber(int subscriberCode) {
	    return getSubscriberField("email", "subscriber_code", subscriberCode, String.class);
	}

	// ===================== Forgot Password / Recovery =====================

	/**
	 * Executes a query to find a subscriber based on their email or phone.
	 * 
	 * @param conn  the active database connection
	 * @param input the email or phone provided by the user
	 * @return a ResultSet containing the subscriber's code, email, and password
	 * @throws SQLException if a database error occurs
	 */
	private static ResultSet getRecoveryResultSet(Connection conn, String input) throws SQLException {
	    String query = "SELECT subscriber_code, email, password FROM subscribers WHERE email = ? OR phone = ?";
	    PreparedStatement stmt = conn.prepareStatement(query);
	    stmt.setString(1, input);
	    stmt.setString(2, input);
	    return stmt.executeQuery();  // caller must close the ResultSet
	}

	/**
	 * Handles forgot password or code functionality.
	 * Sends an email containing the subscriber code or generates a new parking code.
	 * 
	 * @param input the email or phone provided by the user
	 * @param mode  "home" to send subscriber code, otherwise sends parking code
	 * @return "success" if email sent, "not_found" if user not found, "db_error" on SQL failure
	 */
	public static String handleForgotCode(String input, String mode) {
	    try (Connection conn = getConnection();
	         ResultSet rs = getRecoveryResultSet(conn, input)) {
	        if (rs.next()) {
	            int subscriberCode = rs.getInt("subscriber_code");
	            String email = rs.getString("email");

	            String content = "home".equals(mode)
	                    ? "Your BPARK login code is: " + subscriberCode
	                    : "Your parking code is: " + generateParkingCodeFor(subscriberCode);

	            EmailSender.send(email, "BPARK Code Recovery", content);
	            return "success";
	        } else {
	            return "not_found";
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return "db_error";
	    }
	}

	/**
	 * Returns the requested credential (password or subscriber code) based on mode.
	 *
	 * @param input email or phone of the subscriber
	 * @param mode  "home" returns password, otherwise returns subscriber code
	 * @return the credential string, or null if not found or error
	 */
	public static String getCredentialByInputAndMode(String input, String mode) {
	    try (Connection conn = getConnection();
	         ResultSet rs = getRecoveryResultSet(conn, input)) {
	        if (rs.next()) {
	            return "home".equalsIgnoreCase(mode)
	                    ? rs.getString("password")
	                    : rs.getString("subscriber_code");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}

	/**
	 * Returns both the credential (password or code) and email for recovery email sending.
	 *
	 * @param input email or phone of the subscriber
	 * @param mode  "home" returns "password;email", "terminal" returns "code;email"
	 * @return a string formatted as "value;email", or null if not found
	 */
	public static String getRecoveryInfo(String input, String mode) {
	    try (Connection conn = getConnection();
	         ResultSet rs = getRecoveryResultSet(conn, input)) {
	        if (rs.next()) {
	            String email = rs.getString("email");
	            return "terminal".equalsIgnoreCase(mode)
	                    ? rs.getInt("subscriber_code") + ";" + email
	                    : rs.getString("password") + ";" + email;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	// =====================  Reservation Handling =====================

	/**
	 * Attempts to create a new reservation for a subscriber.
	 * Performs validation on date, duration, existing reservations, and availability.
	 *
	 * @param subscriberCode the code of the subscriber
	 * @param reservationDateTime reservation start time (formatted as yyyy-MM-dd HH:mm:ss)
	 * @param durationMinutes duration of the reservation in minutes
	 * @return the approval code if successful, or an error message string
	 */
	public static String makeReservation(int subscriberCode, String reservationDateTime, int durationMinutes) {
	    try (Connection conn = getConnection()) {
	        LocalDateTime requestedStart = LocalDateTime.parse(reservationDateTime.replace(" ", "T"));
	        LocalDate requestedDateOnly = requestedStart.toLocalDate();

	        if (!isDurationValid(durationMinutes))
	            return "Invalid duration (must be between 15 and 240 minutes)";

	        if (!isDateValid(requestedDateOnly))
	            return "Reservation must be between 1 and 7 days from today";

	        if (hasReservationOnSameDay(conn, subscriberCode, requestedDateOnly))
	            return "already_reserved_today";

	        if (!isAvailabilitySufficient(conn))
	            return "Not enough availability";
	       

	        int spotId = assignAvailableSpot(conn);

	        if (spotId == -1)
	            return "No spots available";

	        String approvalCode = generateUniqueApprovalCode(conn);

	        if (insertReservation(conn, subscriberCode, requestedStart, approvalCode, spotId, durationMinutes)) {
	            sendReservationConfirmation(conn, subscriberCode, approvalCode);
	            return approvalCode;
	        }

	        return "fail:Could not insert reservation";

	    } catch (Exception e) {
	        e.printStackTrace();
	        return "fail:" + e.getMessage();
	    }
	}
	/**
	 * Checks whether the given reservation duration is valid.
	 * A valid duration must be between 15 and 240 minutes (inclusive).
	 *
	 * @param minutes the reservation duration in minutes
	 * @return true if the duration is valid, false otherwise
	 */
	private static boolean isDurationValid(int minutes) {
	    return minutes >= 15 && minutes <= 240;
	}
	/**
	 * Checks whether the requested reservation date is valid.
	 * A valid reservation must be scheduled between 1 and 7 days from the current date (inclusive).
	 *
	 * @param requestedDate the date the user wants to reserve
	 * @return true if the date is between 1 and 7 days from today, false otherwise
	 */
	private static boolean isDateValid(LocalDate requestedDate) {
	    long daysBetween = ChronoUnit.DAYS.between(LocalDate.now(), requestedDate);
	    return daysBetween >= 1 && daysBetween <= 7;
	}
	/**
	 * Checks whether the subscriber already has a reservation on the specified date.
	 * Only reservations with status 'pending' or 'approved' are considered.
	 *
	 * @param conn the database connection to use
	 * @param subscriberCode the subscriber's unique code
	 * @param date the date to check for existing reservations
	 * @return true if there is already a reservation on the same day; false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	private static boolean hasReservationOnSameDay(Connection conn, int subscriberCode, LocalDate date) throws SQLException {
	    String query = """
	        SELECT COUNT(*) FROM reservations 
	        WHERE subscriber_code = ? AND DATE(reservation_datetime) = ? AND status IN ('pending', 'approved')
	    """;
	    try (PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setInt(1, subscriberCode);
	        stmt.setDate(2, Date.valueOf(date));
	        ResultSet rs = stmt.executeQuery();
	        return rs.next() && rs.getInt(1) > 0;
	    }
	}
	/**
	 * Checks whether at least 40% of all parking spaces are currently available.
	 * This is used as a threshold condition to determine if a reservation can be made.
	 *
	 * @param conn the active database connection
	 * @return true if 40% or more of the parking spots are available; false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	 private static boolean isAvailabilitySufficient(Connection conn) throws SQLException {
	    String totalQuery = "SELECT COUNT(*) FROM parking_spaces";
	    String availableQuery = "SELECT COUNT(*) FROM parking_spaces WHERE status = 'available'";
	    try (Statement stmt = conn.createStatement()) {
	        ResultSet rs1 = stmt.executeQuery(totalQuery);
	        if (!rs1.next()) return false;
	        int total = rs1.getInt(1);

	        ResultSet rs2 = stmt.executeQuery(availableQuery);
	        if (!rs2.next()) return false;
	        int available = rs2.getInt(1);

	        return total != 0 && ((double) available / total) >= 0.4;
	    }
	 }
	/**
	 * Assigns the first available parking spot from the database and marks it as occupied.
	 *
	 * @param conn the active database connection
	 * @return the ID of the assigned parking spot, or -1 if no spot is available
	 * @throws SQLException if a database access error occurs
	 */
	private static int assignAvailableSpot(Connection conn) throws SQLException {
	    String selectSpot = "SELECT id FROM parking_spaces WHERE status = 'available' LIMIT 1";
	    try (PreparedStatement stmt = conn.prepareStatement(selectSpot);
	         ResultSet rs = stmt.executeQuery()) {
	        if (rs.next()) {
	            int spotId = rs.getInt("id");

	            String update = "UPDATE parking_spaces SET status = 'occupied' WHERE id = ?";
	            try (PreparedStatement updateStmt = conn.prepareStatement(update)) {
	                updateStmt.setInt(1, spotId);
	                updateStmt.executeUpdate();
	            }
	            return spotId;
	        }
	    }
	    return -1;
	}
	/**
	 * Inserts a new reservation record into the reservations table with the status set to 'pending'.
	 *
	 * @param conn           the active database connection
	 * @param subscriberCode the code of the subscriber making the reservation
	 * @param start          the start date and time of the reservation
	 * @param code           the unique approval code for the reservation
	 * @param spotId         the ID of the assigned parking spot
	 * @param duration       the duration of the reservation in minutes
	 * @return true if the reservation was successfully inserted, false otherwise
	 * @throws SQLException if a database access error occurs
	 */
	private static boolean insertReservation(Connection conn, int subscriberCode, LocalDateTime start, String code, int spotId, int duration) throws SQLException {
	    String insert = """
	        INSERT INTO reservations (subscriber_code, reservation_datetime, approval_code, status, assigned_spot_id, duration_in_minutes)
	        VALUES (?, ?, ?, 'pending', ?, ?)
	    """;
	    try (PreparedStatement stmt = conn.prepareStatement(insert)) {
	        stmt.setInt(1, subscriberCode);
	        stmt.setTimestamp(2, Timestamp.valueOf(start));
	        stmt.setString(3, code);
	        // allow NULL for assigned_spot_id
	        if (spotId <= 0)
	            stmt.setNull(4, Types.INTEGER);
	        else
	            stmt.setInt(4, spotId);
	        //stmt.setInt(4, spotId);
	        stmt.setInt(5, duration);
	        return stmt.executeUpdate() == 1;
	    }
	}
	/**
	 * Sends a confirmation email to the subscriber with their reservation approval code.
	 *
	 * <p>The method fetches the subscriber's email and username from the database using their subscriber code,
	 * and then sends a formatted email message containing the reservation confirmation code.</p>
	 *
	 * @param conn           the active database connection
	 * @param subscriberCode the code of the subscriber who made the reservation
	 * @param code           the unique approval code generated for the reservation
	 * @throws SQLException if a database access error occurs
	 */
	private static void sendReservationConfirmation(Connection conn, int subscriberCode, String code) throws SQLException {
	    String query = "SELECT email, username FROM subscribers WHERE subscriber_code = ?";
	    try (PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setInt(1, subscriberCode);
	        ResultSet rs = stmt.executeQuery();
	        if (rs.next()) {
	            String email = rs.getString("email");
	            String username = rs.getString("username");
	            String subject = "Your BPARK Reservation Confirmation";
	            String body = String.format("""
	                Dear %s,

	                ✅ Your reservation has been successfully created.

	                Your confirmation code is: %s

	                Please keep this code safe and use it upon arrival.

	                Thank you,
	                BPARK Team
	                """, username, code);
	            EmailSender.sendEmail(email, subject, body);
	            System.out.println("📧 Reservation confirmation email sent to " + email);
	        }
	    }
	}
	/**
	 * Cancels a reservation identified by its approval code and frees the associated parking spot.
	 *
	 * <p>This method performs the cancellation only if the reservation exists and is still pending.
	 * It also updates the associated parking spot's status to 'available'.</p>
	 *
	 * <p>All operations are executed within a transaction. If any part fails, the transaction is rolled back.</p>
	 *
	 * @param approvalCode the unique approval code identifying the reservation
	 * @return {@code true} if the reservation was successfully cancelled and the spot was freed;
	 *         {@code false} otherwise
	 */
	public static boolean cancelReservationByCode(String approvalCode) {
	    try (Connection conn = getConnection()) {
	        conn.setAutoCommit(false);
	        Integer spotId = getSpotIdByApprovalCode(conn, approvalCode);
	        if (spotId == null) {
	            conn.rollback();
	            return false;
	        }
	        cancelReservationAndFreeSpot(conn, approvalCode, spotId);
	        conn.commit();
	        return true;
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	/**
	 * Automatically cancels all pending reservations that are more than 15 minutes late
	 * from their scheduled reservation time.
	 *
	 * This method is typically called periodically by the system to clean up expired
	 * reservations and free up occupied parking spots that were never used.
	 *
	 * Only reservations that have an assigned spot and are still in 'pending' status are affected.
	 *
	 * Operations are performed inside a transaction. If any update fails, all changes are rolled back.
	 */
	public static void cancelLateReservations() {
	    String selectQuery = """
	        SELECT reservation_id, assigned_spot_id
	        FROM reservations
	        WHERE status = 'pending'
	        AND TIMESTAMPDIFF(MINUTE, reservation_datetime, NOW()) > 15
	        AND assigned_spot_id IS NOT NULL
	    """;
	    try (Connection conn = getConnection()) {
	        conn.setAutoCommit(false);
	        try (PreparedStatement selectStmt = conn.prepareStatement(selectQuery);
	             ResultSet rs = selectStmt.executeQuery()) {
	            while (rs.next()) {
	                int reservationId = rs.getInt("reservation_id");
	                int spotId = rs.getInt("assigned_spot_id");
	                cancelReservationAndFreeSpotById(conn, reservationId, spotId);
	            }
	            conn.commit();
	        } catch (SQLException e) {
	            conn.rollback();
	            e.printStackTrace();
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	/**
	 * Retrieves the assigned parking spot ID for a given reservation approval code.
	 *
	 * This method searches for a reservation with the specified approval code
	 * that is still in 'pending' status. If such a reservation exists, it returns
	 * the associated spot ID.
	 *
	 * @param conn         the active database connection
	 * @param approvalCode the unique approval code of the reservation
	 * @return the assigned spot ID if found; {@code null} if no matching reservation exists
	 * @throws SQLException if a database access error occurs
	 */	private static Integer getSpotIdByApprovalCode(Connection conn, String approvalCode) throws SQLException {
	    String query = "SELECT assigned_spot_id FROM reservations WHERE approval_code = ? AND status = 'pending'";
	    try (PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setString(1, approvalCode);
	        ResultSet rs = stmt.executeQuery();
	        return rs.next() ? rs.getInt("assigned_spot_id") : null;
	    }
	}
	 /**
	  * Cancels a reservation with the specified approval code and frees the assigned parking spot.
	  *
	  * This method updates the reservation status to {@code 'cancelled'} and sets the 
	  * {@code assigned_spot_id} to {@code NULL}. It also marks the specified parking spot 
	  * as {@code 'available'} in the parking_spaces table.
	  *
	  * @param conn         the active database connection
	  * @param approvalCode the unique approval code of the reservation
	  * @param spotId       the ID of the parking spot to be marked as available
	  * @throws SQLException if a database access error occurs
	  */	private static void cancelReservationAndFreeSpot(Connection conn, String approvalCode, int spotId) throws SQLException {
	    String cancelReservation = "UPDATE reservations SET status = 'cancelled', assigned_spot_id = NULL WHERE approval_code = ? AND status = 'pending'";
	    String freeSpot = "UPDATE parking_spaces SET status = 'available' WHERE id = ?";
	    try (PreparedStatement cancelStmt = conn.prepareStatement(cancelReservation)) {
	        cancelStmt.setString(1, approvalCode);
	        cancelStmt.executeUpdate();
	    }
	    try (PreparedStatement freeStmt = conn.prepareStatement(freeSpot)) {
	        freeStmt.setInt(1, spotId);
	        freeStmt.executeUpdate();
	    }
	}
	  /**
	   * Cancels a reservation using its reservation ID and frees the associated parking spot.
	   *
	   * This method updates the reservation status to {@code 'cancelled'} and marks the 
	   * specified spot as {@code 'available'} in the system.
	   *
	   * @param conn          the active database connection
	   * @param reservationId the ID of the reservation to cancel
	   * @param spotId        the ID of the parking spot to mark as available
	   * @throws SQLException if a database access error occurs
	   */	private static void cancelReservationAndFreeSpotById(Connection conn, int reservationId, int spotId) throws SQLException {
	    String cancelQuery = "UPDATE reservations SET status = 'cancelled' WHERE reservation_id = ?";
	    String freeSpot = "UPDATE parking_spaces SET status = 'available' WHERE id = ?";
	    try (PreparedStatement cancelStmt = conn.prepareStatement(cancelQuery)) {
	        cancelStmt.setInt(1, reservationId);
	        cancelStmt.executeUpdate();
	    }
	    try (PreparedStatement freeStmt = conn.prepareStatement(freeSpot)) {
	        freeStmt.setInt(1, spotId);
	        freeStmt.executeUpdate();
	    }
	}
	   /**
	    * Retrieves all active reservations, including:
	    * <ul>
	    *     <li>Pending reservations that have not yet resulted in a delivery</li>
	    *     <li>Vehicles that were delivered but not yet retrieved</li>
	    * </ul>
	    *
	    * Each reservation is returned as a comma-separated string with fields:
	    * <pre>{@code
	    * username, code, start_time, status, end_time, extended, duration
	    * }</pre>
	    *
	    * @return an {@link ArrayList} of strings, each representing a reservation record
	    */
	public static ArrayList<String> getActiveReservations() {
	    ArrayList<String> results = new ArrayList<>();
	    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
	    try (Connection conn = getConnection()) {
	        results.addAll(getPendingReservations(conn, fmt));
	        results.addAll(getDeliveredButNotRetrieved(conn, fmt));
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return results;
	}
	/**
	 * Retrieves all pending reservations that have not yet resulted in a delivery.
	 * A reservation is considered pending if its status is 'pending' and no corresponding
	 * delivery event exists in the `parking_events` table.
	 *
	 * Each result is formatted as a comma-separated string with the following fields:
	 * <pre>{@code
	 * username, approval_code, start_time, status, end_time, extended, duration
	 * }</pre>
	 *
	 * @param conn the database connection to use
	 * @param fmt the date format to apply for timestamps
	 * @return a list of formatted strings representing pending reservations
	 * @throws SQLException if a database access error occurs
	 */
	private static List<String> getPendingReservations(Connection conn, SimpleDateFormat fmt) throws SQLException {
	    List<String> list = new ArrayList<>();
	    String query = """
	        SELECT s.username, r.approval_code AS code, r.reservation_datetime AS start_time,
	               DATE_ADD(r.reservation_datetime, INTERVAL r.duration_in_minutes MINUTE) AS end_time,
	               r.status, 'NO' AS extended, r.duration_in_minutes
	        FROM reservations r
	        JOIN subscribers s ON r.subscriber_code = s.subscriber_code
	        WHERE r.status = 'pending'
	          AND NOT EXISTS (
	              SELECT 1 FROM parking_events pe
	              WHERE pe.subscriber_code = r.subscriber_code
	                AND pe.event_type = 'delivery'
	          )
	    """;
	    try (PreparedStatement stmt = conn.prepareStatement(query);
	         ResultSet rs = stmt.executeQuery()) {
	        while (rs.next()) {
	            String line = String.join(",",
	                rs.getString("username"),
	                rs.getString("code"),
	                fmt.format(rs.getTimestamp("start_time")),
	                rs.getString("status"),
	                fmt.format(rs.getTimestamp("end_time")),
	                rs.getString("extended"),
	                String.valueOf(rs.getInt("duration_in_minutes")));
	            list.add(line);
	        }
	    }
	    return list;
	}

	/**
	 * Retrieves all parking deliveries that have not yet been retrieved.
	 * A vehicle is considered 'active' if there exists a delivery event for its parking code
	 * and no matching retrieval event exists.
	 *
	 * Each result includes the original delivery details, along with:
	 * <ul>
	 *   <li>Whether the parking duration was extended</li>
	 *   <li>Total parking duration (base + extensions)</li>
	 * </ul>
	 *
	 * Result format:
	 * <pre>{@code
	 * username, parking_code, start_time, status, end_time, extended, total_minutes
	 * }</pre>
	 *
	 * @param conn the database connection to use
	 * @param fmt the date format to apply for timestamps
	 * @return a list of formatted strings representing active delivered vehicles
	 * @throws SQLException if a database access error occurs
	 */	
	private static List<String> getDeliveredButNotRetrieved(Connection conn, SimpleDateFormat fmt) throws SQLException {
	    List<String> list = new ArrayList<>();
	    String query = """
	        SELECT pe.event_id, s.username, pe.parking_code AS code, pe.start_time, pe.end_time
	        FROM parking_events pe
	        JOIN subscribers s ON pe.subscriber_code = s.subscriber_code
	        WHERE pe.event_type = 'delivery'
	          AND NOT EXISTS (
	              SELECT 1 FROM parking_events pe2
	              WHERE pe2.parking_code = pe.parking_code AND pe2.event_type = 'retrieval'
	          )
	    """;
	    try (PreparedStatement stmt = conn.prepareStatement(query);
	         ResultSet rs = stmt.executeQuery()) {
	        while (rs.next()) {
	            int eventId = rs.getInt("event_id");
	            String username = rs.getString("username");
	            String code = rs.getString("code");
	            Timestamp start = rs.getTimestamp("start_time");
	            Timestamp end = rs.getTimestamp("end_time");

	            long baseMinutes = Duration.between(start.toInstant(), end.toInstant()).toMinutes();
	            int extraMinutes = getExtensionMinutes(conn, eventId);
	            long totalMinutes = baseMinutes + extraMinutes;
	            boolean extended = extraMinutes > 0;

	            String line = String.join(",", username, code, fmt.format(start),
	                    "active", fmt.format(end), extended ? "YES" : "NO", String.valueOf(totalMinutes));
	            list.add(line);
	        }
	    }
	    return list;
	}
	/**
	 * Calculates the total number of extension minutes added to a parking event.
	 *
	 * @param conn the database connection to use
	 * @param eventId the ID of the original delivery event
	 * @return the total duration of all extensions in minutes, or 0 if none exist
	 * @throws SQLException if a database access error occurs
	 */
	private static int getExtensionMinutes(Connection conn, int eventId) throws SQLException {
	    String query = "SELECT IFNULL(SUM(duration_in_minutes), 0) FROM extensions WHERE original_event_id = ?";
	    try (PreparedStatement stmt = conn.prepareStatement(query)) {
	        stmt.setInt(1, eventId);
	        ResultSet rs = stmt.executeQuery();
	        return (rs.next()) ? rs.getInt(1) : 0;
	    }
	}
     // =====================  Delivery+Retrieval+Extension Handling =====================
	
	/**
	 * Checks if a subscriber with the given code exists in the database.
	 *
	 * @param conn The database connection to use.
	 * @param subscriberCode The subscriber's unique code.
	 * @return true if the subscriber exists, false otherwise.
	 * @throws SQLException If a database access error occurs.
	 */    private static boolean isSubscriberExists(Connection conn, int subscriberCode) throws SQLException {
        String query = "SELECT 1 FROM subscribers WHERE subscriber_code = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberCode);
            return stmt.executeQuery().next();
        }
    }
	 /**
	  * Checks if the subscriber already has an active 'delivery' event, 
	  * indicating the vehicle is currently parked.
	  *
	  * @param conn The database connection.
	  * @param subscriberCode The unique code of the subscriber.
	  * @return true if the subscriber has an active delivery, false otherwise.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static boolean isAlreadyInside(Connection conn, int subscriberCode) throws SQLException {
        String query = "SELECT COUNT(*) FROM parking_events WHERE subscriber_code = ? AND event_type = 'delivery'";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberCode);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
	 /**
	  * Retrieves the ID of the first available parking spot from the database.
	  *
	  * @param conn The database connection.
	  * @return The ID of the available parking spot, or -1 if none is available.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static int getAvailableParkingSpot(Connection conn) throws SQLException {
        String query = "SELECT id FROM parking_spaces WHERE status = 'available' LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt("id") : -1;
        }
    }
	 /**
	  * Updates the status of a specific parking spot (e.g., to "available" or "occupied").
	  *
	  * @param conn The database connection.
	  * @param spotId The ID of the parking spot to update.
	  * @param status The new status to set ("available" or "occupied").
	  * @throws SQLException If a database access error occurs.
	  */
	 private static void setSpotStatus(Connection conn, int spotId, String status) throws SQLException {
        String query = "UPDATE parking_spaces SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            stmt.setInt(2, spotId);
            stmt.executeUpdate();
        }
    }
	 /**
	  * Inserts a new delivery parking event into the `parking_events` table.
	  *
	  * @param conn           The database connection.
	  * @param code           The generated parking code.
	  * @param subscriberCode The subscriber's unique code.
	  * @param spotId         The ID of the assigned parking spot.
	  * @param start          The start time of the parking event.
	  * @param end            The end time of the parking event.
	  * @param notes          Additional notes about the event (e.g., "Delivered via subscription").
	  * @throws SQLException If a database access error occurs.
	  */
	 private static void insertParkingEvent(Connection conn, String code, int subscriberCode, int spotId,Timestamp start, Timestamp end, String notes) throws SQLException {
        String query = """
            INSERT INTO parking_events 
            (parking_code, subscriber_code, spot_id, event_type, start_time, end_time, event_time, notes) 
            VALUES (?, ?, ?, 'delivery', ?, ?, NOW(), ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, code);
            stmt.setInt(2, subscriberCode);
            stmt.setInt(3, spotId);
            stmt.setTimestamp(4, start);
            stmt.setTimestamp(5, end);
            stmt.setString(6, notes);
            stmt.executeUpdate();
        }
    }
	 /**
	  * Handles vehicle delivery using a subscription code.
	  * Assigns an available parking spot and creates a new delivery event.
	  *
	  * @param subscriberCode  The unique code of the subscriber.
	  * @param durationMinutes The duration of parking in minutes.
	  * @param license         Vehicle license plate (currently unused).
	  * @param model           Vehicle model (currently unused).
	  * @param color           Vehicle color (currently unused).
	  * @return A success message with the parking code, or a failure reason.
	  */
	 public static String deliverWithDuration(int subscriberCode, int durationMinutes, String license, String model, String color) {
        try (Connection conn = getConnection()) {
            if (!isSubscriberExists(conn, subscriberCode)) return "fail:invalid_subscriber";
            if (isAlreadyInside(conn, subscriberCode)) return "fail:already_inside";
            int spotId = getAvailableParkingSpot(conn);
            if (spotId == -1) return "fail:no_spot";
            setSpotStatus(conn, spotId, "occupied");
            String code = generateUniqueParkingCode(conn);
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            Timestamp end = Timestamp.valueOf(LocalDateTime.now().plusMinutes(durationMinutes));
            insertParkingEvent(conn, code, subscriberCode, spotId, now, end, "Delivered via subscription");
            logNotification(subscriberCode, "Delivered via subscription");
            return "success:" + code;
        } catch (SQLException e) {
            e.printStackTrace();
            return "fail:exception";
        }
    }
	 /**
	  * Handles vehicle delivery using a reservation confirmation code.
	  * Verifies timing, updates reservation status, assigns spot, and logs the delivery.
	  *
	  * @param confirmationCode The reservation confirmation code.
	  * @return A success message with the parking code, or a specific failure reason.
	  */
	 public static String deliverByConfirmationCode(String confirmationCode) {
        try (Connection conn = getConnection()) {
            String checkQuery = """
                SELECT reservation_id, subscriber_code, reservation_datetime, 
                       assigned_spot_id, duration_in_minutes, status
                FROM reservations 
                WHERE approval_code = ?
            """;
            PreparedStatement stmt = conn.prepareStatement(checkQuery);
            stmt.setString(1, confirmationCode);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) return "fail:invalid_code";
            int resId = rs.getInt("reservation_id");
            int subscriberCode = rs.getInt("subscriber_code");
            Timestamp resTime = rs.getTimestamp("reservation_datetime");
            int spotId = rs.getInt("assigned_spot_id");
            int minutes = rs.getInt("duration_in_minutes");
            String status = rs.getString("status");
            if (status.equals("cancelled")) return "fail:your reservation has been cancelled";
            if (isAlreadyInside(conn, subscriberCode)) return "fail:already_inside";
            //added this!!!
            if (System.currentTimeMillis() < resTime.getTime()) {
                return "fail:too_early";
            }
            long diff = (System.currentTimeMillis() - resTime.getTime()) / 60000;
            if (diff > 15) {
                conn.prepareStatement("UPDATE reservations SET status = 'cancelled' WHERE reservation_id = " + resId).executeUpdate();
                conn.prepareStatement("INSERT INTO notifications (subscriber_code, message, sent_time) VALUES (" + subscriberCode + ", '⚠️ Your reservation was cancelled due to late arrival.', NOW())").executeUpdate();
                if (spotId != 0) setSpotStatus(conn, spotId, "available");
                return "fail:you are late";
            }
            conn.prepareStatement("UPDATE reservations SET status = 'approved' WHERE reservation_id = " + resId).executeUpdate();
            if (spotId != 0) setSpotStatus(conn, spotId, "occupied");
            String code = generateUniqueParkingCode(conn);
            Timestamp now = new Timestamp(System.currentTimeMillis());
            Timestamp end = new Timestamp(now.getTime() + minutes * 60_000);
            insertParkingEvent(conn, code, subscriberCode, spotId, now, end, "Auto delivery via code");
            logNotification(subscriberCode, "Auto delivery via code");
            return "success:" + code;
        } catch (SQLException e) {
            e.printStackTrace();
            return "fail:exception";
        }
    }
	 /**
	  * Processes vehicle retrieval by updating the corresponding delivery event to 'retrieval',
	  * logging whether the retrieval was on time or late, and marking the parking spot as available.
	  *
	  * @param parkingCode     The parking code associated with the delivery event.
	  * @param subscriberCode  The subscriber's unique code.
	  * @return A response string:
	  *         - "success:{spotId}" if retrieval succeeds.
	  *         - "fail:not_found" if no matching delivery event is found.
	  *         - "fail:update_fail" if the event couldn't be updated.
	  *         - "fail:spot_update_fail" if the spot couldn't be marked as available.
	  *         - "fail:db_error" for any SQL exception.
	  */
	 public static String handleVehicleRetrieval(String parkingCode, int subscriberCode) {
        String selectQuery = """
            SELECT event_id, spot_id, end_time 
            FROM parking_events 
            WHERE parking_code = ? AND subscriber_code = ? AND event_type = 'delivery'
        """;
        @SuppressWarnings("unused")
		String updateEventQuery = """
            UPDATE parking_events 
            SET event_type = 'retrieval', end_time = NOW(), notes = ? 
            WHERE event_id = ?
        """;
        @SuppressWarnings("unused")
		String updateSpotQuery = "UPDATE parking_spaces SET status = 'available' WHERE id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            int eventId, spotId;
            Timestamp endTime;
            try (PreparedStatement stmt = conn.prepareStatement(selectQuery)) {
                stmt.setString(1, parkingCode);
                stmt.setInt(2, subscriberCode);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    System.out.println("❌ No delivery event found.");
                    return "fail:not_found";
                }
                eventId = rs.getInt("event_id");
                spotId = rs.getInt("spot_id");
                endTime = rs.getTimestamp("end_time");
            }
            Timestamp now = new Timestamp(System.currentTimeMillis());
            long minutesLate = (now.getTime() - endTime.getTime()) / 60000;
            String notes = (minutesLate >= 1) ? "retrieval late" : "retrieved on time";
            if (!updateEventWithNotes(conn, eventId, notes, subscriberCode)) {
                conn.rollback();
                return "fail:update_fail";
            }
            if (!markSpotAvailable(conn, spotId)) {
                conn.rollback();
                return "fail:spot_update_fail";
            }
            conn.commit();
            System.out.printf("✅ Event %d updated, spot %d freed%n", eventId, spotId);
            return "success:" + spotId;
        } catch (SQLException e) {
            e.printStackTrace();
            return "fail:db_error";
        }
    }
	 /**
	  * Updates a parking event (usually of type 'delivery') to 'retrieval', adds notes (e.g., late or on-time),
	  * and logs a notification message for the subscriber.
	  *
	  * @param conn            The database connection.
	  * @param eventId         The ID of the parking event to update.
	  * @param notes           A textual note (e.g., "retrieval late", "retrieved on time").
	  * @param subscriberCode  The subscriber’s unique code (for notification logging).
	  * @return true if update succeeds; false otherwise.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static boolean updateEventWithNotes(Connection conn, int eventId, String notes, int subscriberCode) throws SQLException {
        String query = """
            UPDATE parking_events 
            SET event_type = 'retrieval', end_time = NOW(), notes = ? 
            WHERE event_id = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, notes);
            stmt.setInt(2, eventId);
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                logNotification(subscriberCode, notes);
                return true;
            }
        }
        return false;
    }
	 /**
	  * Marks a specific parking spot as 'available' in the database.
	  *
	  * @param conn    The database connection.
	  * @param spotId  The ID of the parking spot to update.
	  * @return true if the update succeeded; false otherwise.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static boolean markSpotAvailable(Connection conn, int spotId) throws SQLException {
        String query = "UPDATE parking_spaces SET status = 'available' WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, spotId);
            return stmt.executeUpdate() > 0;
        }
    }
	 /**
	  * Adds a time extension to an ongoing parking event (delivery) for a subscriber,
	  * provided that the total duration (original + extensions) does not exceed 240 minutes.
	  * It inserts a new record in the `extensions` table and updates the end time in `parking_events`.
	  *
	  * @param parkingCode     The parking code of the ongoing delivery event.
	  * @param subscriberCode  The code of the subscriber requesting the extension.
	  * @param newMinutes      Number of minutes to extend.
	  * @return A response string:
	  *         - "success" if extension succeeded.
	  *         - "fail:not_in_parking" if no delivery event exists.
	  *         - "fail:too_long" if total duration would exceed 240 minutes.
	  *         - "fail:insert_fail" if unable to insert into the `extensions` table.
	  *         - "fail:db_error" if unable to update event end time.
	  *         - "fail:exception" if a SQL exception occurs.
	  */
	 public static String extendReservation(String parkingCode, int subscriberCode, int newMinutes) {
        String findEventQuery = """
            SELECT event_id, end_time 
            FROM parking_events 
            WHERE parking_code = ? AND subscriber_code = ? AND event_type = 'delivery'
        """;
        @SuppressWarnings("unused")
		String sumExtensionsQuery = """
            SELECT IFNULL(SUM(duration_in_minutes), 0) AS total 
            FROM extensions 
            WHERE original_event_id = ?
        """;
        @SuppressWarnings("unused")
		String insertExtensionQuery = """
            INSERT INTO extensions (subscriber_code, original_event_id, extension_time, duration_in_minutes) 
            VALUES (?, ?, ?, ?)
        """;
        @SuppressWarnings("unused")
		String updateEndTimeQuery = """
            UPDATE parking_events 
            SET end_time = ? 
            WHERE event_id = ?
        """;
        try (Connection conn = getConnection();
             PreparedStatement findEventStmt = conn.prepareStatement(findEventQuery)) {
            // 1. Check if delivery event exists
            findEventStmt.setString(1, parkingCode);
            findEventStmt.setInt(2, subscriberCode);
            ResultSet rs = findEventStmt.executeQuery();
            if (!rs.next()) {
                System.out.println("❌ No delivery event found for the vehicle.");
                return "fail:not_in_parking";
            }
            int eventId = rs.getInt("event_id");
            Timestamp currentEndTime = rs.getTimestamp("end_time");
            // 2. Calculate total extensions
            int totalMinutes = getTotalExtensionMinutes(conn, eventId);
            if (totalMinutes + newMinutes > 240) {
                System.out.println("❌ Total extensions exceeded 240 minutes.");
                return "fail:too_long";
            }
            // 3. Insert new extension
            Timestamp newEndTime = new Timestamp(currentEndTime.getTime() + newMinutes * 60 * 1000L);
            if (!insertExtension(conn, subscriberCode, eventId, newEndTime, newMinutes)) {
                return "fail:insert_fail";
            }
            // 4. Update parking_events end_time
            if (updateEventEndTime(conn, eventId, newEndTime)) {
                System.out.println("✅ Reservation extended until: " + newEndTime);
                return "success";
            } else {
                System.out.println("❌ Failed to update end_time.");
                return "fail:db_error";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "fail:exception";
        }
    }
	 /**
	  * Retrieves the total number of minutes already added as extensions
	  * to the given parking delivery event.
	  *
	  * @param conn     The active database connection.
	  * @param eventId  The ID of the original parking event.
	  * @return Total extension time in minutes, or 0 if none.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static int getTotalExtensionMinutes(Connection conn, int eventId) throws SQLException {
        String query = "SELECT IFNULL(SUM(duration_in_minutes), 0) FROM extensions WHERE original_event_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, eventId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
	 /**
	  * Inserts a new extension record into the `extensions` table and logs a notification
	  * to the subscriber with the added minutes.
	  *
	  * @param conn           The active database connection.
	  * @param subscriberCode The subscriber requesting the extension.
	  * @param eventId        The ID of the delivery event being extended.
	  * @param extensionTime  The new timestamp to apply for the extension.
	  * @param minutes        Duration of this extension in minutes.
	  * @return true if the insertion was successful; false otherwise.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static boolean insertExtension(Connection conn, int subscriberCode, int eventId, Timestamp extensionTime, int minutes) throws SQLException {
        String query = """
            INSERT INTO extensions (subscriber_code, original_event_id, extension_time, duration_in_minutes) 
            VALUES (?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberCode);
            stmt.setInt(2, eventId);
            stmt.setTimestamp(3, extensionTime);
            stmt.setInt(4, minutes);
            stmt.executeUpdate();
            logNotification(subscriberCode, "Extension of parking time by " + minutes + " minutes.");
            return true;
        }
    }
	 /**
	  * Updates the end_time of the parking event after an extension.
	  *
	  * @param conn        The active database connection.
	  * @param eventId     The ID of the parking event to update.
	  * @param newEndTime  The new end timestamp after extension.
	  * @return true if the update succeeded; false otherwise.
	  * @throws SQLException If a database access error occurs.
	  */
	 private static boolean updateEventEndTime(Connection conn, int eventId, Timestamp newEndTime) throws SQLException {
        String query = "UPDATE parking_events SET end_time = ? WHERE event_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setTimestamp(1, newEndTime);
            stmt.setInt(2, eventId);
            return stmt.executeUpdate() == 1;
        }
    }
	 /**
	  * General-purpose utility method to fetch delivery-related fields for a subscriber
	  * from the latest (most recent) active delivery event.
	  *
	  * @param subscriberCode The code of the subscriber.
	  * @param fields         One or more field names to retrieve from the joined table.
	  * @return An array of string values corresponding to the requested fields, or null if none found.
	  */
	 private static String[] getSubscriberDeliveryFields(int subscriberCode, String... fields) {
        String columnList = String.join(", ", fields);
        String query = "SELECT " + columnList + " FROM subscribers s " +
                       "JOIN parking_events e ON s.subscriber_code = e.subscriber_code " +
                       "WHERE s.subscriber_code = ? AND e.event_type = 'delivery' " +
                       "ORDER BY e.event_time DESC LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberCode);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String[] result = new String[fields.length];
                for (int i = 0; i < fields.length; i++) {
                    result[i] = rs.getString(fields[i]);
                }
                return result;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
	 /**
	  * Returns the current parking code for a subscriber if they are currently in parking (i.e., active delivery).
	  *
	  * @param subscriberCode The subscriber’s unique code.
	  * @return A String array containing the parking code, or null if not in parking.
	  */
	 public static String[] getParkingCodeIfInDelivery(int subscriberCode) {
        return getSubscriberDeliveryFields(subscriberCode, "parking_code");
    }
	 /**
	  * Returns the email and parking code of a subscriber currently in parking.
	  *
	  * @param subscriberCode The subscriber’s unique code.
	  * @return A String array where:
	  *         - index 0 = email
	  *         - index 1 = parking code
	  *         or null if not found.
	  */
	 public static String[] getEmailAndParkingCodeIfInParking(int subscriberCode) {
        return getSubscriberDeliveryFields(subscriberCode, "email", "parking_code");
    }
    
	 /**
	  * Retrieves all parking events from the database in descending order by event time.
	  *
	  * <p>This method queries the {@code parking_events} table and returns a list of all records
	  * as comma-separated strings. Each record includes the following fields:</p>
	  * <ul>
	  *     <li>{@code event_id} – unique identifier of the parking event</li>
	  *     <li>{@code parking_code} – the code associated with the parking session</li>
	  *     <li>{@code subscriber_code} – the subscriber involved in the event</li>
	  *     <li>{@code spot_id} – the parking spot used</li>
	  *     <li>{@code event_type} – type of event (e.g., "delivery", "retrieval")</li>
	  *     <li>{@code start_time} – when the event started</li>
	  *     <li>{@code end_time} – when the event ended (may be null)</li>
	  *     <li>{@code event_time} – when the event was recorded</li>
	  *     <li>{@code notes} – additional comments (optional)</li>
	  * </ul>
	  *
	  * <p>All data is returned as {@code ArrayList<String>}, where each string is a full row in CSV format,
	  * and null notes are safely handled as empty strings.</p>
	  *
	  * <p>This method is used for displaying full parking activity logs in the system
	  * (e.g., for attendants or managers).</p>
	  *
	  * @return a list of strings, each representing a row from the {@code parking_events} table
	  */
	 public static ArrayList<String> getAllParkingEvents() {
	        ArrayList<String> list = new ArrayList<>();
	        String query = """
	            SELECT event_id, parking_code, subscriber_code, spot_id, event_type, start_time, end_time, event_time, notes
	            FROM parking_events
	            ORDER BY event_time DESC
	        """;

	        try (Connection conn = getConnection();
	             PreparedStatement stmt = conn.prepareStatement(query);
	             ResultSet rs = stmt.executeQuery()) {
	            while (rs.next()) {
	                String row = String.join(",",
	                    String.valueOf(rs.getInt("event_id")),
	                    rs.getString("parking_code"),
	                    String.valueOf(rs.getInt("subscriber_code")),
	                    String.valueOf(rs.getInt("spot_id")),
	                    rs.getString("event_type"),
	                    String.valueOf(rs.getTimestamp("start_time")),
	                    String.valueOf(rs.getTimestamp("end_time")),
	                    String.valueOf(rs.getTimestamp("event_time")),
	                    rs.getString("notes") == null ? "" : rs.getString("notes")
	                );
	                list.add(row);
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }

	        return list;
	    }
 // =====================  Parking Spot Management =====================

    /**
     * Retrieves the status of all parking spots in the system.
     * 
     * @return A semicolon-separated string where each entry is formatted as "id,status".
     *         Example: "1,available;2,occupied;3,available;"
     *         This is used by clients (e.g., guest view, manager dashboard) to display spot availability.
     */
    public static String getSpotStatus() {
        StringBuilder sb = new StringBuilder();
        String query = "SELECT id, status FROM parking_spaces";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                sb.append(rs.getInt("id"))
                  .append(",")
                  .append(rs.getString("status"))
                  .append(";");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return sb.toString();
    }
 // =====================  Notifications / Late Check =====================

    /**
     * Scans for parking events where the vehicle was not retrieved on time (after end_time).
     * Sends reminder emails and updates the event notes to prevent duplicate reminders.
     * Called periodically (e.g. every 1 minute) via scheduler in EchoServer.
     */
    public static void notifyLateDeliveriesFromParkingEvents() {
        String selectLateDeliveriesQuery = """
            SELECT pe.parking_code, pe.subscriber_code, s.email, s.username
            FROM parking_events pe
            JOIN subscribers s ON pe.subscriber_code = s.subscriber_code
            WHERE pe.event_type = 'delivery'
              AND NOW() > DATE_ADD(pe.end_time, INTERVAL 1 MINUTE)
              AND NOT EXISTS (
                  SELECT 1 FROM parking_events pe2
                  WHERE pe2.parking_code = pe.parking_code AND pe2.event_type = 'retrieval'
              )
              AND (pe.notes IS NULL OR pe.notes NOT LIKE '%reminder_sent%')
        """;

        String updateNotesQuery = """
            UPDATE parking_events
            SET notes = 'retrieval late - reminder sent'
            WHERE parking_code = ? AND event_type = 'delivery'
        """;

        try (Connection conn = getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectLateDeliveriesQuery);
             ResultSet rs = selectStmt.executeQuery()) {

            while (rs.next()) {
                String parkingCode = rs.getString("parking_code");
                int subscriberCode = rs.getInt("subscriber_code");
                String email = rs.getString("email");
                String username = rs.getString("username");

                logNotification(subscriberCode, "retrieval late");
                sendReminderEmail(username, email, parkingCode);
                updateDeliveryNotes(conn, updateNotesQuery, parkingCode);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends a reminder email to the user informing them that their vehicle is still parked.
     *
     * @param username     The name of the subscriber.
     * @param email        The email address to send the reminder to.
     * @param parkingCode  The parking code associated with the late event.
     */
    private static void sendReminderEmail(String username, String email, String parkingCode) {
        String subject = "Reminder: Please retrieve your vehicle";
        String body = String.format("""
            Dear %s,

            Your parking session with code %s has expired.
            Please retrieve your vehicle or extend the parking via BPARK.

            Thank you,
            BPARK Team
            """, username, parkingCode);

        EmailSender.sendEmail(email, subject, body);
        System.out.println("📧 Reminder sent to: " + email);
    }

    /**
     * Updates the notes field of the specified parking delivery event to indicate that a reminder was sent.
     *
     * @param conn         Active DB connection.
     * @param query        SQL update query.
     * @param parkingCode  The parking code identifying the event to update.
     */
    private static void updateDeliveryNotes(Connection conn, String query, String parkingCode) {
        try (PreparedStatement updateStmt = conn.prepareStatement(query)) {
            updateStmt.setString(1, parkingCode);
            int updated = updateStmt.executeUpdate();
            if (updated == 1) {
                System.out.println("✅ Notes updated for " + parkingCode);
            } else {
                System.out.println("⚠️ No notes updated for " + parkingCode);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Logs a notification in the database for a given subscriber.
     *
     * @param subscriberCode  The subscriber ID.
     * @param message         The notification message (e.g., "retrieval late", "extension", etc.).
     */
    public static void logNotification(int subscriberCode, String message) {
        String insert = "INSERT INTO notifications (subscriber_code, message, sent_time) VALUES (?, ?, NOW())";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(insert)) {
            stmt.setInt(1, subscriberCode);
            stmt.setString(2, message);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
 // =====================  Reports =====================

    /**
     * Retrieves the full parking history of a subscriber, including:
     * - Reservation records
     * - Parking events (delivery/retrieval)
     * - Extensions
     * - Notifications
     * 
     * The results are ordered by timestamp (most recent first) and formatted as CSV-like rows.
     *
     * @param subscriberCode ID of the subscriber
     * @return A semicolon-separated list of records in the format: time,info,type
     */
    public static String getParkingHistory(int subscriberCode) {
        StringBuilder sb = new StringBuilder();
        String query = """
            SELECT reservation_datetime AS time, approval_code AS info, status AS type
            FROM reservations
            WHERE subscriber_code = ?
            UNION ALL
            SELECT COALESCE(event_time, start_time), parking_code, event_type
            FROM parking_events
            WHERE subscriber_code = ?
            UNION ALL
            SELECT extension_time, CONCAT('EventID ', original_event_id), 'Extension'
            FROM extensions
            WHERE subscriber_code = ?
            UNION ALL
            SELECT sent_time, message, 'Notification'
            FROM notifications
            WHERE subscriber_code = ?
            ORDER BY time DESC
        """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            for (int i = 1; i <= 4; i++) {
                stmt.setInt(i, subscriberCode);
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String line = rs.getTimestamp("time") + "," 
                            + rs.getString("info").replace(",", "|") + "," 
                            + rs.getString("type");
                sb.append(line).append(";");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("📦 Parking history sent to client: " + sb);
        return sb.toString();
    }

    /**
     * Generates a monthly report of all subscribers and their activity.
     * Includes total usage count and types of parking actions (delivery, retrieval, etc.)
     *
     * @param month The month to generate the report for
     * @param year  The year to generate the report for
     * @return A human-readable string with per-subscriber usage summary
     */
    public static String getSubscriberStatusReport(int month, int year) {
        StringBuilder report = new StringBuilder();
        String query = """
            SELECT s.subscriber_code, s.username,
                   GROUP_CONCAT(DISTINCT e.event_type ORDER BY e.event_type SEPARATOR ', ') AS usage_types,
                   COUNT(e.event_id) AS usage_count
            FROM subscribers s
            LEFT JOIN parking_events e ON s.subscriber_code = e.subscriber_code
            AND MONTH(e.event_time) = ? AND YEAR(e.event_time) = ?
            GROUP BY s.subscriber_code, s.username
            ORDER BY s.subscriber_code;
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int code = rs.getInt("subscriber_code");
                String name = rs.getString("username");
                int usageCount = rs.getInt("usage_count");
                String usageTypes = rs.getString("usage_types");
                if (usageTypes == null || usageTypes.isBlank()) usageTypes = "None";

                report.append("👤 Subscriber ID: ").append(code).append("\n")
                      .append("   • Username: ").append(name).append("\n")
                      .append("   • Total Usage: ").append(usageCount)
                      .append(usageCount == 1 ? " action" : " actions").append("\n")
                      .append("   • Types of Usage: ")
                      .append(formatUsageTypes(usageTypes))
                      .append("\n\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "error";
        }
        return report.toString();
    }

    /**
     * Helper method to decorate usage types with emojis for UI display.
     *
     * @param usageTypes A comma-separated list of event types
     * @return A decorated and formatted string
     */
    private static String formatUsageTypes(String usageTypes) {
        if (usageTypes.equalsIgnoreCase("None")) return "❌ None";

        StringBuilder formatted = new StringBuilder();
        for (String type : usageTypes.split(",\\s*")) {
            switch (type.toLowerCase()) {
                case "delivery" -> formatted.append("✅ Delivery, ");
                case "retrieval" -> formatted.append("✅ Retrieval, ");
                case "late_exit" -> formatted.append("⚠️ Late Exit, ");
                default -> formatted.append("🔘 ").append(type).append(", ");
            }
        }
        if (formatted.toString().endsWith(", ")) {
            formatted.setLength(formatted.length() - 2);
        }
        return formatted.toString();
    }

    /**
     * Retrieves all parking events (delivery and retrieval) for the selected month and year.
     * Returns raw data as lines: Code=X, Entry=..., Exit=..., Type=...
     *
     * @param month The month to query
     * @param year  The year to query
     * @return A report string with one line per parking event
     */
    public static String getMonthlyParkingTimeReport(int month, int year) {
        StringBuilder report = new StringBuilder();
        String query = """
            SELECT parking_code, event_type, event_time, end_time
            FROM parking_events
            WHERE MONTH(event_time) = ? AND YEAR(event_time) = ?
            ORDER BY event_time
        """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, month);
            stmt.setInt(2, year);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                report.append("Code=").append(rs.getString("parking_code"))
                      .append(",Entry=").append(rs.getString("event_time"))
                      .append(",Exit=").append(rs.getString("end_time"))
                      .append(",Type=").append(rs.getString("event_type"))
                      .append(";\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "error";
        }
        return report.toString();
    }
}