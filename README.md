# Sequencer-Based Multicast Protocol (Java RMI)

## Project Overview

This is an implementation of a sequencer-based multicasting service using Java RMI and multicast sockets. It provides total ordering of multicast messages following a variant of the Amoeba protocol.

## Architecture

### Core Components

1. **Sequencer.java** - RMI interface defining sequencer operations
2. **SequencerImpl.java** - Implementation of the sequencer
   - Manages multicast groups
   - Assigns sequence numbers to messages
   - Maintains message history
   - Monitors member heartbeats
   - Generates dynamic multicast addresses (234.day.month.rand)

3. **History.java** - Message history management
   - Stores sequenced messages in TreeMap
   - Auto-purges old entries when size exceeds 1024
   - Thread-safe access to stored messages

4. **Group.java** - Group communication service
   - Joins multicast groups via sequencer
   - Sends messages through sequencer for ordering
   - Receives multicast messages via MulticastSocket
   - Handles recovery from message loss
   - Sends periodic heartbeats

5. **SequencedMessage.java** - Message wrapper class
   - Encapsulates message metadata (sequence#, sender, timestamp)
   - Provides marshalling/unmarshalling via ByteArrayOutputStream/DataInputStream

6. **TestSequencer.java** - Client application
   - Interactive CLI for sending messages
   - Stress-testing capability (100 rapid messages)
   - Displays received messages with sequence numbers
   - Statistics tracking

7. **SequencerServer.java** - RMI registry setup
   - Starts sequencer server
   - Binds sequencer to RMI registry

## How to Run

### Step 1: Start the Sequencer Server

```bash
cd C:\Users\JONIETECH\Desktop\SCHOOL\DISTRIBUTED\Assignment\src
javac *.java
java SequencerServer
```

The sequencer will start on `localhost:1099` and display:
```
Created RMI Registry on port 1099
Sequencer bound to RMI registry
======================================
Sequencer is ready to accept connections
Registry URL: rmi://localhost:1099/Sequencer
======================================
```

### Step 2: Start Multiple TestSequencer Instances

In separate terminal windows:

```bash
# Terminal 2 - Instance 1
cd src
java TestSequencer TestGroup localhost 1099 "Instance-1"

# Terminal 3 - Instance 2
cd src
java TestSequencer TestGroup localhost 1099 "Instance-2"

# Terminal 4 - Instance 3
cd src
java TestSequencer TestGroup localhost 1099 "Instance-3"
```

### Step 3: Test the System

In each instance, use the interactive menu:
- **Option 1**: Send a message (type message and press Enter)
- **Option 2**: Run stress test (sends 100 messages rapidly)
- **Option 3**: View statistics
- **Option 4**: Leave the group
- **Option 5**: Show menu

## Features Implemented

### Core Protocol Features
- ✅ Sequencer-based total ordering of messages
- ✅ RMI-based message submission
- ✅ Multicast socket for message delivery (TTL=1)
- ✅ Dynamic multicast address generation
- ✅ Message history with automatic truncation (1024 entry threshold)

### Recovery & Reliability
- ✅ Detection of message gaps
- ✅ Automatic history-based recovery
- ✅ Exponential backoff retry for recovery
- ✅ Heartbeat mechanism for member tracking
- ✅ Automatic removal of timed-out members

### Testing & Demonstration
- ✅ Interactive message sending
- ✅ Stress testing (rapid message generation)
- ✅ Statistics display (messages sent/received, sequence numbers)
- ✅ Multi-instance support

## Message Flow

1. **Sending a Message**:
   - Client calls `group.sendMessage(text)`
   - Group sends to Sequencer via RMI
   - Sequencer assigns sequence number
   - Sequencer adds to History
   - Sequencer multicasts via UDP
   - All members receive ordered message

2. **Recovery from Loss**:
   - Member detects gap in sequence numbers
   - Requests missing messages from sequencer history
   - Sequencer returns historical messages
   - Member delivers recovered messages in order

3. **Heartbeat Monitoring**:
   - Each member sends heartbeat every 10 seconds
   - Sequencer tracks member timestamps
   - Members with no heartbeat for 30 seconds are removed

## Configuration Constants

```java
// In History.java
THRESHOLD = 1024           // History purge threshold
PURGE_COUNT = 256          // Remove 256 old entries per purge

// In SequencerImpl.java
HEARTBEAT_TIMEOUT = 30000  // 30 seconds

// In Group.java
RECOVERY_DELAY = 1000      // 1 second initial delay
MAX_RECOVERY_ATTEMPTS = 3  // Try 3 times with backoff
HEARTBEAT_INTERVAL = 10000 // Send heartbeat every 10 seconds

// In SequencerServer.java
registryPort = 1099        // Standard RMI registry port
multicastPort = 12345      // Multicast port (all groups)
TTL = 1                    // Time-to-live for multicast packets
```

## Multicast Address Format

```
234.day.month.rand

Example: 234.24.3.187
- 234 = Fixed multicast address class
- 24 = Today's day of month
- 3 = March (current month)
- 187 = Random number 1-254
```

## Team Implementation Guide

### Team 1-2: SequencerImpl + Helper Classes
- Implement SequencerImpl.java
- Create supporting classes (SequencedMessage, History)
- Test sequencer operations: joinGroup, multicast, getHistory

### Team 3-4: Group Communication
- Implement Group.java
- Handle MulticastSocket setup
- Implement receiver thread and recovery logic
- Test group joining and message receiving

### Team 5-6: TestSequencer + History
- Implement TestSequencer.java (CLI interface)
- Implement History.java (circular buffer)
- Test stress scenarios and recovery

## Compile and Run Commands

```powershell
# Compile all files
cd C:\Users\JONIETECH\Desktop\SCHOOL\DISTRIBUTED\Assignment\src
javac *.java

# Start sequencer (Terminal 1)
java SequencerServer

# Start test instances (Terminals 2-4)
java TestSequencer TestGroup localhost 1099 "Instance-1"
java TestSequencer TestGroup localhost 1099 "Instance-2"
java TestSequencer TestGroup localhost 1099 "Instance-3"

# Optional: Multiple groups
java TestSequencer Group2 localhost 1099 "Instance-4"
```

## Expected Behavior

When messages are sent:
```
[i1] Sent message, assigned seq# 1
[RECEIVED] Seq#1 From:i2 | Hello everyone
[i2] Sent message, assigned seq# 2
[RECEIVED] Seq#2 From:i1 | Response to hello

[INFO] Gap detected: 5 missing messages
[INFO] Recovery attempt 1 for sequences 3-7
[INFO] Recovered seq# 3
[INFO] Recovered seq# 4
...
```

## Known Limitations

1. Assumes all TestSequencer instances run on same network segment (TTL=1)
2. Multicast address may collide if multiple teams use same date/month
3. Message size limited to ~64KB (UDP datagram limit)
4. No persistent storage (all history lost on sequencer restart)

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `Registry not found` | Ensure SequencerServer is running on same port (1099) |
| `Cannot bind socket` | Port 12345 may be in use; modify multicastPort in SequencerServer |
| `No messages received` | Check firewall allows UDP multicast on network |
| `Connection refused` | Verify `localhost` is accessible or use actual IP address |

## Files Generated

```
src/
  Sequencer.java                 - RMI interface (provided)
  SequencerImpl.java              - Sequencer implementation
  SequencerException.java         - Custom exception
  SequencerJoinInfo.java          - Join response DTO
  SequencedMessage.java           - Message wrapper with marshalling
  History.java                    - Message history manager
  Group.java                      - Group communication service
  TestSequencer.java              - Client test application
  SequencerServer.java            - RMI server starter
  Main.java                       - Original placeholder
  assignment.md                   - Assignment description
```

---
Assignment Due: 4 weeks from March 10, 2026
Implementation Date: March 24, 2026

