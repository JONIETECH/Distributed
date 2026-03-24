# 🚀 Quick Reference Guide


---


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



## 🎮 Interactive Menu (After Starting)

Once you have 3 instances running, try:

```
> 1     Send a single message
> 2     Stress test (100 rapid messages)
> 3     View statistics
> 4     Leave the group
> 5     Show this menu
```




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