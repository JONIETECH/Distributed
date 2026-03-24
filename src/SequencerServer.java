import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Server for the sequencer.
 * Starts the RMI registry and binds the sequencer implementation.
 */
public class SequencerServer {
    public static void main(String[] args) {
        int registryPort = 1099;  // Default RMI registry port
        
        // Parse command line arguments
        if (args.length > 0) {
            registryPort = Integer.parseInt(args[0]);
        }
        
        try {
            // Create and export the sequencer
            SequencerImpl sequencer = new SequencerImpl();
            
            // Create RMI registry on the specified port
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(registryPort);
                System.out.println("Created RMI Registry on port " + registryPort);
            } catch (Exception e) {
                // Registry might already exist
                registry = LocateRegistry.getRegistry(registryPort);
                System.out.println("Using existing RMI Registry on port " + registryPort);
            }
            
            // Bind the sequencer to the registry
            registry.rebind("Sequencer", sequencer);
            
            System.out.println("Sequencer bound to RMI registry");
            System.out.println("======================================");
            System.out.println("Sequencer is ready to accept connections");
            System.out.println("Registry URL: rmi://localhost:" + registryPort + "/Sequencer");
            System.out.println("======================================");
            
            // Keep the server running
            while (true) {
                Thread.sleep(1000);
            }
            
        } catch (Exception e) {
            System.err.println("Error starting sequencer server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

