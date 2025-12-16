package UC.utility;
import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;
import UC.exceptions.*;

public class CsvUtils {
    
    // ============ 1: Loading categories ============
    public static List<String> loadCategories(String csvFile) throws IOException, CsvFileException {
        List<String> categories = new ArrayList<>();
        
        File file = new File(csvFile);
        if (!file.exists()) {
            throw new CsvFileException("File not found: " + csvFile);
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }
                
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    String categoryName = parts[1].trim();
                    categories.add(categoryName);
                }
            }
        }
        return categories;
    }
    
    // ============ Loading units by category ============
    public static List<String> loadUnitsByCategory(String csvFile, String category) 
            throws IOException, CsvFileException {
        List<String> units = new ArrayList<>();
        
        File file = new File(csvFile);
        if (!file.exists()) {
            throw new CsvFileException("File not found: " + csvFile);
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts.length >= 3 && parts[1].trim().equalsIgnoreCase(category)) {
                    units.add(parts[2].trim());
                }
            }
        }
        return units;
    }
    
    // ============ Get conversion factor ============
    public static double getConversionFactor(String csvFile, String fromUnit, String toUnit) 
            throws IOException, ConversionNotSupportedException, CsvFileException {
        
        File file = new File(csvFile);
        if (!file.exists()) {
            throw new CsvFileException("File not found: " + csvFile);
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts[0].trim().equalsIgnoreCase(fromUnit) &&
                    parts[1].trim().equalsIgnoreCase(toUnit)) {
                        
                        // Assuming the factor is in index 3 based on your original logic
                        // If it's a direct-conversion factor from CSV, this is correct.
                        return Double.parseDouble(parts[3].trim());
                    }

            }
        }
        
        throw new ConversionNotSupportedException(
            "Cannot convert " + fromUnit + " to " + toUnit);
    }
    
    // ============ Save History ============
    public static void saveHistory(String csvFile, double fromValue, String fromUnit, 
            String toUnit, double result) throws IOException, CsvFileException {
        try {
            boolean fileExists = new File(csvFile).exists();

            try (FileWriter fw = new FileWriter(csvFile, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {

                if (!fileExists) {
                    // Write header only if the file is new
                    bw.write("FromValue,FromUnit,ToUnit,Result,DateTime\n");
                }

                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                bw.write(fromValue + "," + fromUnit + "," + toUnit + "," + result + "," + timestamp + "\n");
            }
        } catch (IOException e) {
            throw new CsvFileException(" Error saving history: " + e.getMessage());
        }
    }
    
    // ============ NEW: Display History ============
    /**
     * Reads the conversion history CSV file and prints all entries to the console.
     * @param filename The path to the history CSV file ("conversion_history.csv").
     */
    public static void displayHistory(String filename) throws CsvFileException {
        File file = new File(filename);
        if (!file.exists() || file.length() == 0) {
            System.out.println("  History file is empty. No conversions recorded yet.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean isFirstLine = true;
            
            // Define the header format for clear console display
            String header = String.format("%-25s | %-12s | %-12s -> %-12s | %-15s", 
                                          "Date/Time", "From Value", "From Unit", "To Unit", "Result");
            System.out.println(header);
            System.out.println("-".repeat(header.length())); // Print separator line

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip the CSV header line
                }

                String[] values = line.split(",");

                // Expecting 5 parts: FromValue, FromUnit, ToUnit, Result, DateTime
                if (values.length >= 5) {
                    try {
                        double fromValue = Double.parseDouble(values[0].trim());
                        String fromUnit = values[1].trim();
                        String toUnit = values[2].trim();
                        double result = Double.parseDouble(values[3].trim());
                        String dateTime = values[4].trim();

                        // Format and print the history entry
                        System.out.println(String.format(
                            "%-25s | %-12.4f | %-12s -> %-12s | %-15.4f", 
                            dateTime, fromValue, fromUnit, toUnit, result
                        ));
                    } catch (NumberFormatException e) {
                        System.out.println("Warning: Skipped a corrupted line with invalid number format.");
                    }
                } else {
                    System.out.println("Warning: Skipped a corrupted line with missing data fields.");
                }
            }
        } catch (IOException e) {
            // Re-throw as your custom exception
            throw new CsvFileException(" Error reading history file: " + e.getMessage());
        }
    }
}