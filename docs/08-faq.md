# 8 · FAQ

### What is i-Droid 01?

A humanoid robot in kit form, sold as a De Agostini partwork from 2005. Designed by RoboTech (a spin-off of the Sant'Anna School of Advanced Studies in Pisa), it has an ARM9 brain running Linux, nine microcontrollers, a camera, Bluetooth and voice recognition.

### How many units were sold?

RoboTech reports about **100,000 units** between 2005 and 2011 and lists Italy, Japan, Poland, Spain, the Netherlands, Portugal, Belgium and Brazil among its markets. For Brazil, no launch date, issue count or local edition name is documented.

### How much did it cost?

In Italy, **€8.90 per issue for 75 issues**, so about **€660** for the complete robot, over a year and a half. In Poland the first issues cost 14.90 and 29.90 zł, then 39.90 zł.

### Is it really programmable?

Yes, at three levels: **graphical icons** (Visual C-like), **C-like** and **Java**. Programs are compiled and downloaded to the Brain & Vision module. You cannot rewrite the operating system without reverse engineering, but you can load user programs.

### Can I connect it to a modern PC?

Yes, with some compromises. The robot speaks Bluetooth SPP. The routes are:

1. the 2022 tools (Windows + Android);
2. a Windows XP VM with the original CDs;
3. a custom controller, if you reverse engineer the protocol.

See [Modern software](06-modern-software.md).

### Can I run ChatGPT on the robot?

No, not directly. The brain has **16 MB of RAM** and a 150 MHz ARM9: it is not hardware for a language model. The sensible solution is a **Raspberry Pi or ESP32** that talks to the robot and acts as a bridge to an AI service. It is one of the ideas in [i-Droid 02](09-i-droid-02.md).

### What batteries does it use?

**8 AA batteries** (1.5 V), with 4.5 V for electronics and 7.5 V for motors. The documented LiPo modification uses six 1S cells and a 5 V converter. See [Restoration](05-restoration.md).

### How long does the battery last?

About **4 hours** of typical autonomy, according to the RoboTech slides.

### What is the difference between i-Droid 01, i-Qbot 01 and ID-01?

They are the same robot; documented names per market:

- **i-Droid 01** — Italy and Poland;
- **i-Qbot 01** — the Netherlands;
- **ID-01** — Japan, in the *Weekly My Robot* series.

For Spain, Portugal and Belgium, RoboTech's slides record launch months but no local edition name or issue count is documented. Brazil is listed among the markets, but no launch date, issue count or local edition name is documented.

### Is it the same as the Android-on-iPhone iDroid?

No. **iDroid** (no hyphen) is the project that brought Android to the iPhone 2G/3G in 2010. **i-Droid 01** is a newsstand robot. There is also a **Brando iDroid**, a 2012 toy robot. They are three different things.

### Are the issues and manuals still available?

On the second-hand market (eBay, Subito, forums), yes, but with patience. PDFs of the issues are rare and often copyrighted: they are not redistributed here. The RoboTech slides and community guides cover the technical side.

### My robot will not power on. Where do I start?

With the batteries. Oxidised contacts and leakage are the most common cause. Then the switch, voltages and connectors. Follow the sequence in [Restoration](05-restoration.md).

### It does not recognise my voice. Why?

Check in order: connected microphones, correct wordset and language, background noise, biometric password training. The module is a Sensory RSC-4128: if it is dead, you need a donor.

### The camera looks bad. Is that normal?

Yes. The typical resolution is **160×120** and the video travels over Bluetooth. It is not a problem of today: it is the 2005 design.

### Can I use a bench power supply?

Yes, but carefully: limited current, correct voltages, verified polarity, motors disconnected for the first test. Do not connect a random supply "just to see if it turns on".

### Is it worth restoring?

If you like the project, yes: it is a piece of Italian educational robotics history, with a small but living community. Do not expect an investment: its value is sentimental and documentary, not speculative.

### Can I contribute?

Yes. Photos, measurements, motor markings, Bluetooth logs, scans and restoration reports are all needed. Open an issue or a pull request.
