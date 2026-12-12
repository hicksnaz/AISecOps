package aisecops;

/**
 * Thrown when an action breaks one of the system rules
 * (duplicate open incident, analyst at case limit, training full, etc.).
 */
public class SecOpsException extends Exception {

    public SecOpsException(String message) {
        super(message);
    }
}
