package enactor.brs.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;
import java.util.Scanner;

public class ClientApp {

    private static String BASE_URL;

    private static final Gson PRETTY_GSON =
            new GsonBuilder().setPrettyPrinting().create();

    // Colors (Mac/Linux)
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args) throws Exception {

        loadConfig();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();

            String option = scanner.nextLine().trim();

            switch (option) {
                case "1":
                    handleAvailability(scanner);
                    break;
                case "2":
                    handleReservation(scanner);
                    break;
                case "3":
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println(RED + "Invalid option!" + RESET);
                    System.out.println("▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲\n");
            }
        }
    }

    /**
     * Load config from classpath or external
     */
    private static void loadConfig() throws IOException {
        Properties props = new Properties();

        InputStream input = ClientApp.class
                .getClassLoader()
                .getResourceAsStream("config.properties");

        if (input == null) {
            input = new FileInputStream("config.properties");
        }

        props.load(input);
        BASE_URL = props.getProperty("base.url");

        System.out.println(GREEN + "Connected to: " + BASE_URL + RESET);
    }

    /**
     * Menu UI
     */
    private static void printMenu() {
        System.out.println("\n▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼");
        System.out.println(" 🚌 BUS RESERVATION CLIENT");
        System.out.println("======================================");
        System.out.println(" 1️⃣  Check Availability");
        System.out.println(" 2️⃣  Reserve Seats");
        System.out.println(" 3️⃣  Exit");
        System.out.println("======================================");
        System.out.print("👉 Select option: ");
    }

    /**
     * Availability flow
     */
    private static void handleAvailability(Scanner scanner) throws Exception {

        String passengers = readNonEmpty(scanner, "Passengers").trim();
        String origin = readNonEmpty(scanner, "Origin (A/B/C/D)").trim();
        String destination = readNonEmpty(scanner, "Destination (A/B/C/D)").trim();

        String urlStr = BASE_URL + "/availability?passengers=" + passengers +
                "&origin=" + origin + "&destination=" + destination;

        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");

        printResponse(conn);
    }

    /**
     * Reservation flow
     */
    private static void handleReservation(Scanner scanner) throws Exception {

        String passengers = readNonEmpty(scanner, "Passengers").trim();
        String origin = readNonEmpty(scanner, "Origin (A/B/C/D)").trim();
        String destination = readNonEmpty(scanner, "Destination (A/B/C/D)").trim();
        String price = readNonEmpty(scanner, "Confirm Price").trim();

        String json = String.format(
                "{ \"passengers\": %s, \"origin\": \"%s\", \"destination\": \"%s\", \"confirmPrice\": %s }",
                passengers, origin, destination, price
        );

        HttpURLConnection conn = (HttpURLConnection)
                new URL(BASE_URL + "/reserve").openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes());
        }

        printResponse(conn);
    }

    /**
     * Read input safely
     */
    private static String readNonEmpty(Scanner scanner, String field) {
        while (true) {
            System.out.print(field + ": ");
            String input = scanner.nextLine();
            if (input != null && !input.trim().isEmpty()) {
                return input.trim();
            }
            System.out.println(RED + "❌ " + field + " cannot be empty!" + RESET);
        }
    }

    /**
     * Print API response
     */
    private static void printResponse(HttpURLConnection conn) throws Exception {

        int status = conn.getResponseCode();

        System.out.println("\n.......................................");
        System.out.println("Response Code: " + status);

        BufferedReader reader = (status >= 200 && status < 300)
                ? new BufferedReader(new InputStreamReader(conn.getInputStream()))
                : new BufferedReader(new InputStreamReader(conn.getErrorStream()));

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        System.out.println("\n Response Body:");
        printPrettyJson(response.toString());

        System.out.println("▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲\n");
    }

    /**
     * Pretty JSON output
     */
    private static void printPrettyJson(String json) {
        try {
            Object obj = PRETTY_GSON.fromJson(json, Object.class);
            System.out.println(PRETTY_GSON.toJson(obj));
        } catch (Exception e) {
            System.out.println(json);
        }
    }
}