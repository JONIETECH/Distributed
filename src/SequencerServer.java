import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Server for the sequencer.
 * Starts the RMI registry and binds the sequencer implementation.
 */
public class SequencerServer {
    public static void main(String[] args) {
        int registryPort = 1099;  // Default RMI registry port
        String multicastIp = null;
        
        // Parse command line arguments
        if (args.length > 0) {
            registryPort = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            multicastIp = args[1];
        }
        
        try {
            // Create and export the sequencer
            SequencerImpl sequencer = (multicastIp == null)
                ? new SequencerImpl()
                : new SequencerImpl(multicastIp);
            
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
            if (multicastIp != null) {
                System.out.println("Configured multicast IP: " + multicastIp);
            }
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

