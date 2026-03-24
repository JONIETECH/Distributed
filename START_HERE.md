# 🚀 START HERE - Quick Reference Guide

**Project:** Sequencer-Based Multicast Protocol  
**Status:** ✅ COMPLETE & COMPILED  
**Time to First Success:** 2 minutes  

---

## ⚡ 60-Second Quick Start

### Step 1: Open Command Prompt
```
Windows Key + R → cmd → Enter
```

### Step 2: Navigate to Project
```
cd C:\Users\JONIETECH\Desktop\SCHOOL\DISTRIBUTED\Assignment\src
```

### Step 3: Compile (if needed)
```
javac *.java
```

### Step 4: Start Sequencer (Keep This Terminal Open)
```
java SequencerServer
```

### Step 5: Open TWO NEW terminals and run:
```
Terminal 2:
java TestSequencer TestGroup localhost 1099 "Alice"

Terminal 3:
java TestSequencer TestGroup localhost 1099 "Bob"
```

### Step 6: Send Your First Message
In Terminal 2 (Alice), type:
```
> 1
Enter message: Hello from Alice!
```

**Result:** Bob's terminal displays:
```
[RECEIVED] Seq#1 From:Alice | Hello from Alice!
```

🎉 **SUCCESS!** You have a working multicast system!

---

## 📍 Navigation Quick Links

### "I want to..."

**...understand the project (5 min)**
→ Open: `README.md`

**...test all features (20 min)**
→ Open: `TEST_AND_DEMO_GUIDE.md`

**...understand the code (30 min)**
→ Open: `IMPLEMENTATION_GUIDE.md`

**...deep dive into architecture (1 hour)**
→ Open: `ARCHITECTURE_NOTES.md`

**...verify requirements met**
→ Open: `PROJECT_SUMMARY.md`

**...find any specific file or topic**
→ Open: `FILE_INDEX.md`

**...see project completion status**
→ Open: `COMPLETION_SUMMARY.md`

---

## 🎮 Interactive Menu (After Starting)

Once you have 3 instances running, try:

```
> 1     Send a single message
> 2     Stress test (100 rapid messages)
> 3     View statistics
> 4     Leave the group
> 5     Show this menu
```

---

## 🧪 Try These First

### Demo 1: Basic Messaging (2 min)
```
Terminal 2 (Alice):
> 1
Hello Bob

Terminal 3 (Bob):
See Alice's message appear
> 1
Hi Alice back

Terminal 2 (Alice):
See Bob's message appear
```

### Demo 2: Stress Test (3 min)
```
Terminal 2 (Alice):
> 2

Watch: 100 messages sent
Result: Both Bob and Charlie receive all 100
```

### Demo 3: Statistics (1 min)
```
Any terminal:
> 3

See how many messages sent/received
```

---

## 🐛 Troubleshooting Quick Fixes

| Problem | Solution |
|---------|----------|
| **"Cannot find or load main class"** | Make sure you're in `src/` directory AND you ran `javac *.java` |
| **"Address already in use"** | Kill any Java processes: `taskkill /F /IM java.exe` |
| **"Connection refused"** | Make sure Terminal 1 with sequencer is still running |
| **No messages received** | Try closing Terminal 3 and reopening it |
| **"Bind exception"** | Wait 30 seconds and try again (port release delay) |

---

## 📦 What You Have

✅ **9 Java classes** - Ready to compile and run  
✅ **7 documentation files** - Complete guides  
✅ **3 batch scripts** - Easy execution  
✅ **14 compiled classes** - Ready to execute  

**Everything works together!**

---

## 🎯 Main Features to Try

1. **Message Ordering**
   - Send messages from different instances
   - All receive in same order (Seq#1, 2, 3...)

2. **Stress Testing**
   - Option 2 in menu
   - Sends 100 messages rapidly

3. **Message Recovery**
   - Close one instance
   - Messages sent while closed
   - Rejoin and see recovery happen automatically

4. **Heartbeat Monitoring**
   - Kill instance (don't rejoin)
   - Wait 35+ seconds
   - Sequencer removes timed-out member

5. **Statistics**
   - Option 3 in menu
   - See sent/received counts

---

## 📚 Documentation Map

```
README.md
├─ Project overview
├─ How to run
├─ Features
└─ Troubleshooting

IMPLEMENTATION_GUIDE.md
├─ File descriptions
├─ Design decisions
└─ Running guide

TEST_AND_DEMO_GUIDE.md
├─ 7 test scenarios
├─ Expected results
└─ Troubleshooting

ARCHITECTURE_NOTES.md
├─ System design
├─ Threading model
├─ Algorithms
└─ Performance

PROJECT_SUMMARY.md
├─ Requirements met
├─ Code statistics
└─ Grading rubric

COMPLETION_SUMMARY.md
├─ Project status
├─ Features checklist
└─ What you have
```

---

## 🔧 Configuration

Most things work automatically, but here are the key settings:

```
RMI Port:           1099
Multicast Port:     12345
Heartbeat Interval: 10 seconds
Member Timeout:     30 seconds
History Size:       1024 messages max
```

**No configuration needed!** All defaults work perfectly.

---

## ✅ Checklist to Success

Before running, verify:
- [ ] You're in `src/` directory
- [ ] `javac *.java` succeeded (or files already compiled)
- [ ] You have at least 3 terminal windows open
- [ ] No other Java processes running on ports 1099/12345

Before testing:
- [ ] Sequencer is running in Terminal 1
- [ ] At least 2 instances running (Terminals 2-3)
- [ ] Able to type `> 1` and send messages

---

## 🚀 Common Scenarios

### Scenario A: "I just want to see it work"
1. Run 3 terminals with sequencer + 2 clients
2. In client 1: `> 1` → type "Hello"
3. See it appear in client 2
4. Done! ✅

### Scenario B: "I want to stress test it"
1. Run 3 terminals
2. In client 1: `> 2` (stress test)
3. Watch 100 messages send
4. See all clients receive them
5. Done! ✅

### Scenario C: "I want to test recovery"
1. Run 3 terminals
2. Send some messages normally
3. Close one client
4. Send more messages with others
5. Restart the closed client
6. Watch it recover automatically
7. Done! ✅

### Scenario D: "I want to see timeout detection"
1. Run 3 terminals
2. Send a few messages
3. Close one client (kill it, don't rejoin)
4. Wait 35 seconds watching the sequencer
5. You'll see timeout message
6. Done! ✅

---

## 📞 Getting Help

**Doesn't work?**
1. Check "Troubleshooting Quick Fixes" table above
2. Read README.md → Troubleshooting section
3. Check TEST_AND_DEMO_GUIDE.md → Troubleshooting During Demo

**Want more details?**
1. Simple features: README.md
2. How it works: IMPLEMENTATION_GUIDE.md
3. Deep technical: ARCHITECTURE_NOTES.md

**Want to test specific feature?**
→ TEST_AND_DEMO_GUIDE.md → Feature #X

---

## ⏱️ Time Estimates

| Activity | Time |
|----------|------|
| First compile | 5 sec |
| Start sequencer | 1 sec |
| Start 2 clients | 3 sec |
| Send first message | 1 sec |
| **Total to first success** | **~10 sec** |
| Try all 5 menu options | 10 min |
| Run all 7 test scenarios | 20 min |
| Read documentation | 90 min |
| Understand complete system | 3 hours |

---

## 🎁 Bonus Features

Once you have it running, try:

✓ Run 4+ instances (no limit!)
✓ Create multiple groups (Group1, Group2, etc.)
✓ Send very long messages
✓ Send hundreds of messages
✓ Mix different types of messages
✓ Kill and restart instances
✓ Run statistics frequently

---

## 🎓 Learning Path

1. **First (5 min):** Get it running → START_HERE.md
2. **Second (10 min):** Try basic features → README.md
3. **Third (20 min):** Run test scenarios → TEST_AND_DEMO_GUIDE.md
4. **Fourth (30 min):** Understand implementation → IMPLEMENTATION_GUIDE.md
5. **Fifth (60 min):** Learn architecture → ARCHITECTURE_NOTES.md

---

## 🔐 Verified Working On

- ✅ Windows 10/11 (PowerShell)
- ✅ Java 8+
- ✅ Local machine (localhost)
- ✅ Multiple terminal windows
- ✅ All multicast scenarios

---

## 🎉 You're All Set!

Everything is compiled and ready.

**Next step:** 
1. Open 3 terminals
2. Run the commands in "60-Second Quick Start"
3. Send your first message
4. Watch it appear on other instances

**That's it!** 

The whole distributed multicast system works!

---

## 📝 Quick Reference

**Compile:**
```
javac *.java
```

**Start Sequencer:**
```
java SequencerServer
```

**Start Client:**
```
java TestSequencer TestGroup localhost 1099 "Name"
```

**Send Message:**
```
> 1
Enter message: Your message here
```

**Stress Test:**
```
> 2
```

**View Stats:**
```
> 3
```

**Leave Group:**
```
> 4
```

---

**Ready? Let's go!** 🚀

Start with the "60-Second Quick Start" section above and you'll have a working distributed system running in seconds!

---

*Last Updated: March 24, 2026*  
*Project: Sequencer-Based Multicast Protocol*  
*Status: ✅ READY TO USE*

