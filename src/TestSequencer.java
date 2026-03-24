import java.rmi.RemoteException;
import java.util.Scanner;

/**
 * Test application for the sequencer-based multicast protocol.
 * Provides interactive CLI for sending messages and stress-testing.
 * Multiple instances can be run to simulate a multicast group.
 */
public class TestSequencer implements Group.MessageCallback {
    private Group group;
    private String instanceName;
    private volatile boolean running = true;
    
    // Statistics
    private long messagesReceived = 0;
    private long messagesSent = 0;
    private long stressTestMessages = 0;
    
    public TestSequencer(String groupName, String sequencerHost, int sequencerPort, 
                        String instanceName) throws Exception {
        this.instanceName = instanceName;
        this.group = new Group(groupName, sequencerHost, sequencerPort, this);
        
        System.out.println("\n" + this.instanceName + " joined multicast group " + groupName);
        printMenu();
    }
    
    @Override
    public void onMessageReceived(SequencedMessage message) {
        messagesReceived++;
        String senderName = message.getSenderId().substring(0, 8);
        String messageText = new String(message.getMessageData());
        
        System.out.println("\n[RECEIVED] Seq#" + message.getSequenceNumber() + 
                         " From:" + senderName + " | " + messageText);
        System.out.print("> ");  // Reprint prompt
    }
    
    public void printMenu() {
        System.out.println("\n=== MultiCast TestSequencer Menu ===");
        System.out.println("1. Send a message");
        System.out.println("2. Stress test (send 100 messages rapidly)");
        System.out.println("3. View statistics");
        System.out.println("4. Leave group");
        System.out.println("5. Help");
        System.out.println("=====================================\n");
    }
    
    public void interactiveMode() {
        Scanner scanner = new Scanner(System.in);
        
        while (running) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                continue;
            }
            
            switch (input) {
                case "1":
                    sendMessage(scanner);
                    break;
                case "2":
                    stressTest();
                    break;
                case "3":
                    printStatistics();
                    break;
                case "4":
                    leaveGroup();
                    break;
                case "5":
                    printMenu();
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
                    break;
            }
        }
        
        scanner.close();
    }
    
    private void sendMessage(Scanner scanner) {
        System.out.print("Enter message: ");
        String message = scanner.nextLine();
        
        if (message.isEmpty()) {
            System.out.println("Message cannot be empty.");
            return;
        }
        
        try {
            long seqNum = group.sendMessage(message);
            messagesSent++;
            System.out.println("Message sent successfully (Seq#: " + seqNum + ")");
        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }
    
    private void stressTest() {
        System.out.println("Starting stress test... sending 100 messages as fast as possible");
        
        new Thread(() -> {
            try {
                for (int i = 0; i < 100; i++) {
                    String message = "Stress test message " + (i + 1);
                    group.sendMessage(message);
                    stressTestMessages++;
                    
                    if ((i + 1) % 10 == 0) {
                        System.out.println("  [" + (i + 1) + "/100 sent]");
                    }
                }
                System.out.println("Stress test completed!");
                messagesSent += 100;
            } catch (Exception e) {
                System.err.println("Stress test error: " + e.getMessage());
            }
        }).start();
    }
    
    private void printStatistics() {
        System.out.println("\n=== Statistics ===");
        System.out.println("Instance: " + instanceName);
        System.out.println("Member ID: " + group.getMemberId().substring(0, 12) + "...");
        System.out.println("Messages Sent: " + messagesSent);
        System.out.println("Messages Received: " + messagesReceived);
        System.out.println("Last Sequence Received: " + group.getLastReceivedSequence());
        System.out.println("Message Buffer Size: " + group.getBufferSize());
        System.out.println("==================\n");
    }
    
    private void leaveGroup() {
        try {
            System.out.println("Leaving multicast group...");
            group.leave();
            running = false;
            System.out.println("Left successfully. Exiting.");
        } catch (Exception e) {
            System.err.println("Error leaving group: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        String groupName = "TestGroup";
        String sequencerHost = "localhost";
        int sequencerPort = 1099;
        String instanceName = "TestSequencer-1";
        
        // Parse command line arguments
        if (args.length > 0) {
            groupName = args[0];
        }
        if (args.length > 1) {
            sequencerHost = args[1];
        }
        if (args.length > 2) {
            sequencerPort = Integer.parseInt(args[2]);
        }
        if (args.length > 3) {
            instanceName = args[3];
        }
        
        try {
            TestSequencer test = new TestSequencer(groupName, sequencerHost, sequencerPort, instanceName);
            test.interactiveMode();
        } catch (Exception e) {
            System.err.println("Error initializing TestSequencer: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

