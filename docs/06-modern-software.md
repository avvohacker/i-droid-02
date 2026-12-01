# 6 · Modern software

## The problem

The original i-Droid 01 software is a fossil:

- Windows XP installers;
- the Java runtime of the era;
- 32-bit Bluetooth and serial drivers;
- CD-ROMs that scratch, and ISOs that are hard to find;
- manuals that very few owners still have.

On a modern computer, the original package will not start. The community responded in two ways: Windows XP virtual machines, or new tools that talk to the robot directly.

## The Palingenesis tools (2022)

Tim, known on Instructables as **Palingenesis**, published *I-Droid 01 Is Not Dead Yet [AKA I-Qbot 01]*: a complete guide with new software for Windows and Android.

### What it includes

| Tool | Platform | Function |
| --- | --- | --- |
| **I-Droid 01 Remote Controller** | Windows | Full Bluetooth control: movement, head, arms, voice, files, programs |
| **Tims Addroid I-Droid 01 Controller** | Android | Phone control, camera video, basic commands |
| **IR sub-app** | Windows | Infrared remote control, after Bluetooth setup |
| **Battery box circuit** | PDF | Battery-compartment schematic for the LiPo conversion |

### Downloads

- Windows: [I-Droid_01_Remote_Controller.zip](https://drive.google.com/file/d/1Cboh1pa8SDBMsxbQxbu_JQhxrS9bs25N/view?usp=sharing) — version 2.0.1.2, run `Setup.exe`.
- Android: [Tims_Addroid_IDroid01_Controller.apk](https://drive.google.com/file/d/1mSb5ukh0aOGUJ5Oqge75xrWLNQZyy8tb/view?usp=sharing) — install on the phone.
- Schematic: [I-Droid_01_Battery_Box_Power_Circuit.pdf](https://content.instructables.com/F28/X2YW/L9WSOJKL/F28X2YWL9WSOJKL.pdf).

> These are third-party files hosted on Google Drive. Download them at your own risk, scan them with antivirus software, and if possible run them in a virtual machine. This repository does not redistribute them.

## Using the Windows controller

1. **Pair** the robot with the PC over Bluetooth. You need an adapter that supports the Serial Port Profile (SPP).
2. Find the **COM port** created by the pairing. On Windows: *Settings → Bluetooth & devices → More → COM ports*. Tim also wrote a [guide to configuring the Bluetooth module](https://tims-xy-plotter.blogspot.com/2019/01/configuration-of-bluetooth-module.html).
3. Open the controller, enter the COM port and press **Connect**.
4. Use the commands: movement, head, arms, voice, lights.
5. The **file explorer** button opens the robot's file folder: photos taken and programs loaded.
6. If the robot has the IR receiver, the sub-app can **learn** the commands of a remote control.
7. The **gripper** is not implemented: Tim did not have one.

## Using the Android app

1. Pair the phone with the robot in the Bluetooth settings.
2. Open the app and select the robot from the list.
3. The connection should take you automatically to the control screen.
4. Turn on **video**: the camera streams at 160×120 over Bluetooth, so the frame rate is what it is. The phone's interpolation does the rest.
5. The **Normal** and **Fast** buttons are forward and reverse.

Author's note: the app had problems with some Sony phones. If it does not work, try another device.

## Limitations

- **No file explorer** in the Android app.
- **No gripper** in the Windows controller.
- **Low-resolution video**, necessarily: the bottleneck is Bluetooth, not the camera.
- **No operating-system rewrite**: the tools command the robot, they do not replace the firmware.
- **No guaranteed compatibility** with modified units or different Bluetooth modules.

## The alternative: Windows XP in a VM

If you want the original software:

1. get the CDs from the partwork (or the ISOs);
2. create a 32-bit Windows XP virtual machine;
3. pass a compatible USB Bluetooth adapter to the VM;
4. install the drivers and the Java runtime of the era;
5. connect the robot and use the original GUI.

It works, but it is slow to prepare and fragile. For a restoration that just needs to move, the 2022 tools are the shortest route.

## The i-Droid 02 route

The project will go beyond the remote control:

- document the **Bluetooth protocol** (commands, responses, video streaming);
- develop an **ESP32 or Raspberry Pi bridge** that exposes the robot over Wi-Fi;
- add **modern vision and voice** without touching the original hardware;
- keep everything **reversible**: the robot must be able to return to its original state.

The project will develop the bridge software, local API and browser interface in this repository.

Details and status in [i-Droid 02](09-i-droid-02.md).

## Sources

- Instructables, *I-Droid 01 Is Not Dead Yet [AKA I-Qbot 01]*, Palingenesis, 1 November 2022.
- Tim's blog, Bluetooth module configuration (2019).

See [Resources](07-resources.md).
