# 5 · Restoration

> **Before you start.** The procedures below involve lithium batteries, power supplies and work on electronics. If you lack experience, get help. Every intervention is at your own risk. Never power the robot above the specified voltages and never connect lithium batteries without protection.

## 1. Document before disassembling

Photograph every side, every connector, every screw. Put the parts in labelled bags. A robot taken apart without photos is a puzzle without a box.

Record:

- markings and part numbers of the boards;
- wire colours and positions;
- connector orientation;
- battery condition and contacts;
- any modifications already present.

## 2. Typical faults

| Symptom | Likely cause | What to do |
| --- | --- | --- |
| Does not power on | Flat batteries, oxidised contacts, switch | Clean contacts, measure voltage, bypass the switch for testing |
| Powers on but does not move | Seized motors, dry gearboxes, encoders | Test motors unloaded, clean and re-grease |
| Moves in jerks | Dirty encoders, loose connectors | Clean encoder discs, reseat connectors |
| No speech | Speaker, Voice module, wordset | Check the RSC-4128 module and volume |
| Does not recognise voice | Microphones, noise, language | Try in silence, verify the wordset |
| Bluetooth will not pair | Module, PIN, modern OS | Use a compatible adapter or the 2022 app |
| No video | Camera, ribbon cable, slow Bluetooth | Check the ribbon, lower the resolution |
| Display is blank | Contrast, ribbon, motherboard | Adjust contrast, check the ribbon |

## 3. Batteries: the first enemy

The original battery compartment holds **8 AA batteries**. After years of inactivity, alkaline cells leak and eat the contacts. If you find white or green residue:

1. Remove the cells with gloves.
2. Clean the contacts with diluted white vinegar and a brush, then neutralise with baking soda and dry thoroughly.
3. If the trace is corroded, rebuild it: ask someone who repairs electronics.
4. Do not run the robot with oxidised contacts: contact resistance heats up and burns.

## 4. Power: original and modern

### Option A — reversible: NiMH AA

Eight rechargeable 1.2 V NiMH cells (9.6 V nominal) are the simplest and most reversible solution. Note that the nominal voltage differs from alkaline cells (12 V) and the motors may run slower. Verify the rails before connecting.

### Option B — LiPo (Palingenesis procedure)

Tim's guide *I-Droid 01 Is Not Dead Yet* (Palingenesis, 2022) replaces the battery compartment with **six 1S LiPo cells** of about **27 × 9 × 56 mm** — the batteries used in small quadcopters — and a step-down converter.

Materials:

- 6 1S LiPo batteries with connectors;
- compatible cables and connectors;
- 1 **MH MINI 360** converter, set to **5.0 V** output;
- 2 **1N4001** protection diodes;
- insulating tape, heat-resistant tape, connectors.

Non-negotiable rules:

- **The logic voltage must not exceed 6 V.**
- The converter must be set to **5.0 V before** it is connected to the robot.
- With the switch on you must measure **5 V** on the logic pin; with the switch off, **0 V**.
- Respect polarity: a reversal will burn the logic.
- Use protected cells and an appropriate charger. Never leave LiPo batteries charging unattended.
- If you are unsure, stop and use NiMH.

The battery-compartment schematic is published in the original guide: [I-Droid_01_Battery_Box_Power_Circuit.pdf](https://content.instructables.com/F28/X2YW/L9WSOJKL/F28X2YWL9WSOJKL.pdf).

## 5. Recommended test sequence

1. **Visual inspection** — cracks, connectors, swollen capacitors, burnt traces.
2. **Continuity** — no short between any rail and ground.
3. **Logic alone** — current-limited supply at 4.5 V, no motors. The display should light up and the robot should respond.
4. **Motors alone** — 7.5 V rail, limited current, wheels off the ground. Check rotation and encoders.
5. **Head and arms** — one section at a time, with manual commands.
6. **Voice** — microphone, speaker, wordset, basic commands.
7. **Bluetooth** — pairing, COM port, GUI.
8. **Camera** — frame rate and resolution.
9. **User programs** — loading and execution.

Do not move to the next step until the previous one is stable. A fault found calmly costs less than a burnt board.

## 6. Mechanics

- Clean the gearboxes with a mild cleaner and **re-grease** with plastic-safe grease.
- Check the gear teeth: a missing tooth feels like a periodic click.
- Check the encoder discs: dust and scratches cause reading errors.
- Plastic bushes and joints may be cracked: reinforce rather than force.
- Rubber wheels may have hardened: grip improves with cleaning, not oil.

## 7. Electronics

- Inspect the **electrolytic capacitors**: if swollen or leaking, replace them with the same capacitance and voltage.
- Check the **voltage regulators** and heat sinks: abnormal heating is a signal.
- Do not re-solder at random: the boards are old and the pads lift easily.
- Clean edge connectors and ribbon cables with isopropyl alcohol and reseat them fully.
- If a board is dead, look for a donor unit: individual boards are not available new.

## 8. Software

There are three routes:

1. **Original in a VM** — Windows XP, original CDs, compatible Bluetooth. The most faithful, the slowest to prepare.
2. **The 2022 tools** — Palingenesis's Windows controller and Android app. See [Modern software](06-modern-software.md).
3. **A custom controller** — reverse engineering the protocol. This is the work of i-Droid 02.

## 9. Operational checklist

- [ ] Photos and inventory complete
- [ ] Batteries removed and contacts cleaned
- [ ] Shorts ruled out on all rails
- [ ] Logic stable at 4.5 V, without motors
- [ ] Motors and encoders checked unloaded
- [ ] Head and arms tested one at a time
- [ ] Voice and speaker verified
- [ ] Bluetooth paired and GUI connected
- [ ] Camera verified
- [ ] Mechanics cleaned and re-greased
- [ ] Software route chosen and documented

The same checklist is interactive on the [project website](https://avvohacker.github.io/i-droid-02/#restoration).

## Credits

The LiPo procedure, the Windows controller, the Android app and the IR control are by **Tim / Palingenesis** (Instructables, 2022). This page summarises them for documentation purposes; the credit is his. Links in [Resources](07-resources.md).
