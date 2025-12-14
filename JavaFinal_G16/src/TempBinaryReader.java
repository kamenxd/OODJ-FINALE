import java.io.*;
import java.util.Date;

public class TempBinaryReader {

    // The path to your binary log file
    private static final String FILE_PATH = "Data/Login_Record.dat";

    public static void main(String[] args) {
        System.out.println("=== READING BINARY LOG FILE ===");
        System.out.println("Target File: " + FILE_PATH);
        System.out.println("------------------------------------------------");

        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("ERROR: File does not exist yet. Run the app and login first!");
            return;
        }

        // We use DataInputStream to read primitive data types (String, Long, etc.)
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {

            // Loop forever until we hit the end of the file
            while (dis.available() > 0) {
                // READ ORDER MUST MATCH WRITE ORDER!
                // 1. Read User ID (UTF String)
                String userId = dis.readUTF();

                // 2. Read Action (UTF String)
                String action = dis.readUTF();

                // 3. Read Timestamp (Long)
                long timestamp = dis.readLong();

                // Convert the long timestamp back into a readable Date object
                Date date = new Date(timestamp);

                // Print the result
                System.out.printf("USER: %-15s | ACTION: %-10s | TIME: %s%n", userId, action, date);
            }

        } catch (EOFException e) {
            // End of File reached (Normal behavior)
            System.out.println("--- End of File ---");
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}