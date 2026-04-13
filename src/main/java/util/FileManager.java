package util;

import java.io.*;

/**
 * Generic utility class for saving and loading serialized objects.
 */
public class FileManager {

    // Private constructor
    private FileManager() {}

    /**
     * Saves an object to a file, creating directories if needed.
     * @param filePath The destination file path
     * @param data The serializable object
     */
    public static void saveToFile(String filePath, Object data) {
        File f = new File(filePath);
        if (f.getParentFile() != null) {
            f.getParentFile().mkdirs();
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Warning: Failed to save to file " + filePath + ". " + e.getMessage());
        }
    }

    /**
     * Loads an object from a file.
     * @param filePath The source file path
     * @return The deserialized object, or null if it fails or file does not exist
     */
    public static Object loadFromFile(String filePath) {
        if (!new File(filePath).exists()) return null;
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Warning: Failed to load from file " + filePath + ". " + e.getMessage());
            return null;
        }
    }
}
