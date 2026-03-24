/**
 * Custom exception for sequencer-related operations.
 * Thrown when errors occur in sequencer operations such as joining, leaving, or multicasting.
 */
public class SequencerException extends Exception {
    
    public SequencerException(String message) {
        super(message);
    }
    
    public SequencerException(String message, Throwable cause) {
        super(message, cause);
    }
}

