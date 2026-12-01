# 4 · Software

## Linux in the living room

The brain of i-Droid 01 is a **Freescale MC9328MXL** with an ARM9 architecture at 150 MHz, 16 MB of RAM and 16 MB of flash. It runs **Linux 2.4** with an on-board **Tiny C** compiler. In 2005, inside a newsstand robot, that configuration alone explains why the project is still remembered.

The system is organised around two main processes:

- **System Controller** — runs the robot's behaviours.
- **User Process** — runs programs loaded by the user.

Control is **behaviour-based**: each behaviour is a thread, and several threads run together. The RoboTech slides mention **9 concurrent threads** and a global structure shared between them that represents the robot's state (sensors, actuators, mode, mood). Alongside the behaviours there is a **neural-network** component for learning and adaptation.

## The three programming levels

| Level | Language | Intended for | How it works |
| --- | --- | --- | --- |
| **Basic** | Visual C-like with icons | Beginners, children | The program is composed graphically, with blocks and icons |
| **Intermediate** | C-like | Makers and students | Code is written in a simplified C dialect |
| **Advanced** | Java | Programmers | The robot's Java library gives access to sensors and motors |

The pipeline is elegant: the **Visual C-like SDK** (developed specifically) translates programs into C, the C is compiled into an executable, and the result is downloaded to **µc5** (Brain & Vision). Alternatively, Java programs use the **Java Robot Library**, which exposes sensor state and motor commands over Bluetooth.

```mermaid
flowchart LR
  V["Visual C-like<br/>icons"] -->|automatic translation| C["C-like"]
  C -->|compilation| EXE["Executable"]
  J["Java<br/>Java Robot Library"] --> BT["Bluetooth"]
  EXE -->|download to µc5| SYS["System Controller"]
  BT --> SYS
  SYS --> ROBOT["Sensors and motors"]
```

## The GUI and remote control

The PC and phone interfaces are **Java-based**. The connection is Bluetooth, using the Serial Port Profile (SPP). The GUI lets you:

- move the base, head and arms;
- read sensor state;
- view the camera feed;
- load and select user programs;
- talk to the robot and train it to your voice.

On a PC, the user must know the **COM port** assigned to Bluetooth; on a phone, the robot must be paired first. Two details that sound trivial but are the number-one cause of "it does not work".

## Voice

The **Sensory RSC-4128** module handles recognition and synthesis without loading the main processor.

| Item | Value |
| --- | --- |
| Speaker-independent commands | 84 |
| Speaker-dependent biometric password | 1 |
| Preloaded phrases and sounds | 220 |
| Recordable messages | 10, 16 seconds each |
| Wordsets | 11 |
| Languages | Italian, Japanese, Polish, Dutch, Spanish, Portuguese |

Thanks to the four microphones and the sound follower, the robot can also **locate the direction of a sound**: that is the behaviour that makes it turn its head towards whoever is speaking.

## Behaviours and personality

The RoboTech slides describe:

- **emotion and mood expression** (eyes, LEDs, movements);
- **tracking** a coloured object and **searching** for one;
- **obstacle avoidance** using the ultrasonic sensors (listed as "on request");
- **tracking** a moving object (listed as "on request");
- visual recognition and sound-direction detection;
- a **mood** and personality structure managed by a Mood Manager.

Do not expect a conversational assistant: it is a behaviour-based robot, with an illusion of personality built from LEDs, voice and small movements. That is precisely its charm.

## The original software today

The software supplied with the partwork belongs to its time:

- CD-ROM installers for Windows XP;
- the Java runtime of the era;
- 32-bit Bluetooth and serial drivers;
- paper manuals and scattered PDFs.

On Windows 11 or modern macOS, almost nothing works. There are three practical routes:

1. **A Windows XP virtual machine** with the original CDs and a compatible Bluetooth adapter.
2. **The 2022 tools** by Palingenesis: a Windows controller and an Android app that speak the robot's Bluetooth protocol directly. See [Modern software](06-modern-software.md).
3. **Reverse engineering** the protocol and writing your own controller. This is the i-Droid 02 route, but it takes time and a working unit.

## Can the operating system be rewritten?

In theory, yes: the brain is an ARM9 running Linux, and the flash holds a modifiable system. In practice, it requires JTAG, bootloader documentation, kernel images and a non-trivial reverse-engineering effort. The slides use "reprogrammable" to mean **user programs**, not replacing the system.

For a modern project, the sensible route is not to replace the brain but to **add a companion**: a Raspberry Pi or ESP32 that talks to the robot over Bluetooth or serial and adds modern capabilities (Wi-Fi, LLMs, vision). This is the architecture proposed in [i-Droid 02](09-i-droid-02.md).

## Sources

- RoboTech, *Software Architecture* and *I-Droid 01 Programming* slides (2008/2009).
- RoboTech, voice control and user interface slides.
- Instructables / Palingenesis, 2022.
- r/robotics, 2025 (owner limitations and expectations).

See [Resources](07-resources.md).
