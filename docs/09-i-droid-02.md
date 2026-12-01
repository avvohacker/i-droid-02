# 9 · i-Droid 02

## The vision

i-Droid 01 was left without modern software. **i-Droid 02** is the project that restores it and adds a modern bridge without replacing its hardware.

Three principles:

1. **Reversible.** Every modification must be undoable. No cuts, no destroyed original parts.
2. **Documented.** Every intervention produces photos, measurements and notes. Documentation is the main deliverable.
3. **Safe.** Batteries, power supplies and tests must be handled carefully. A burnt robot is not a restoration.

## Current status

| Phase | Status | Output |
| --- | --- | --- |
| **0 · Documentation** | ✅ complete (1 Dec 2026) | This documentation and the website |
| **1 · Inventory and teardown** | ⏳ planned | Photos, markings, connector map, condition of parts |
| **2 · Power** | ⏳ planned | Safe battery compartment, verified rails, first boot |
| **3 · Communications** | ⏳ planned | Bluetooth protocol logs, mapped commands |
| **4 · Modern bridge** | ⏳ planned | ESP32/Raspberry Pi, local API, browser control |
| **5 · Behaviours and AI** | ⏳ planned | Vision, voice, augmented behaviours |

## Desired architecture

```mermaid
flowchart LR
  ROBOT["i-Droid 01<br/>original hardware"]
  LINK["Link<br/>Bluetooth SPP or serial"]
  BRIDGE["Bridge<br/>Raspberry Pi / ESP32"]
  WEB["Interface<br/>browser / app"]
  AI["AI services<br/>voice, vision, LLM"]

  ROBOT <--> LINK
  LINK <--> BRIDGE
  BRIDGE <--> WEB
  BRIDGE <--> AI
```

The idea is not to replace the robot's brain but to **add a companion**. The bridge:

- translates commands into instructions the robot already understands;
- exposes a local API and a web UI;
- adds Wi-Fi, modern vision and voice;
- can work on its own even when the robot is off.

The project will develop the bridge software, local API and browser interface in this repository.

## Open questions

- **Bluetooth protocol:** which commands does the robot accept? Is there public documentation or reverse engineering? The 2022 tools are the only known reference.
- **Video:** how is the 160×120 stream packaged? Can it be decoded on a bridge?
- **Power:** what is the real consumption per rail? How much margin is there for a modern converter?
- **Mechanics:** which motors and encoders are fitted? Part numbers and torque are needed.
- **Flash:** can the ARM9 system be dumped? Through which interface?

## What is needed

- a complete, working unit (or two, for donors);
- the original issues and CDs;
- a compatible Bluetooth adapter;
- a current-limited bench power supply;
- a Raspberry Pi or ESP32;
- patience and a workbench.

## Non-goals

- **Not** turning i-Droid 01 into a biped.
- **Not** replacing the original hardware with a modern replica.
- **Not** promising on-board AI: the 2005 brain cannot.
- **Not** redistributing third-party software or manuals.

## Data still needed

The teardown and the bridge will need:

- the unit's model and condition;
- photos of the boards and connectors;
- voltage and current measurements;
- Bluetooth logs;
- scans of issues or CDs, only where the rights allow sharing.

The documentation records only verifiable data.
