# Quick Start Guide — All-In-Trigger

## Installation & Building

### Prerequisites

* Java 21+ (JDK installed)
* Gradle (included via wrapper)
* Linux / Windows / macOS environment

### Build & Run Game

```bash
cd <root-directory>/All-In-Trigger
./gradlew run
```

## Game Controls

| Key               | Action                                          |
| ----------------- | ----------------------------------------------- |
| W, A, S, D        | Move Character                                  |
| LEFT MOUSE / CTRL | Fire Weapon                                     |
| 1 — 4             | Select Weapon (Pistol, Shotgun, Rifle, Minigun) |
| E                 | Interact (Doors / Portal)                       |
| R                 | Restart (on Game Over / Victory)                |
| ESC               | Exit Game (on Game Over / Victory)              |
| F9                | Cycle Difficulty (Normal, Hard, Insane)         |

---

# The "Gamble Knight" System: Core Mechanics

## MONEY IS YOUR LIFE.

The game uses a unique financial survival model instead of traditional HP.

### Taking Damage

Every hit from an enemy reduces your coin balance.

### Shooting

Every bullet fired costs money. Manage your fire rate carefully.

### Bankruptcy

If your balance hits **$0**, it is **Game Over**.

### Economy

Enemies drop coins (**Small, Medium, Large**). You must collect them to survive.

### Portal Tax

Advancing to the next level through a portal triggers a **20% tax** on your current balance. Spend wisely before you leave!

---

# Game Objectives

## 1. Survival & Economy

Balance your firing rate against your income. Missing shots or tanking damage can lead to rapid bankruptcy.

## 2. Room Lockdown & Waves

Entering a combat room triggers a laser lockdown. You must defeat all enemy waves to open the doors.

> **Note:** Some rooms feature multiple waves of enemies. Keep an eye on the screen for **"WAVE X/Y"** announcements.

## 3. Zen Rooms

Keep an eye out for **Zen Rooms** (marked with trees). These are safe, pre-cleared areas perfect for resting and regrouping.

## 4. Beat Inflation

Starting from **Level 3 (Wall-Street)**, global inflation drains **$1 every 2 seconds**. Move fast and secure your earnings.

## 5. Escape

Find the **Exit Portal** room to advance.

---

# Weapon Selection Guide

| Weapon  | Cost | Strategy                                                          |
| ------- | ---- | ----------------------------------------------------------------- |
| Pistol  | $2   | Reliable, low-cost. Use for weak enemies or when low on cash.     |
| Shotgun | $18  | High burst damage. Use at point-blank range on large groups.      |
| Rifle   | $8   | Precision and decent fire rate. Best for ranged combat.           |
| Minigun | $4   | Maximum DPS. Use for crowd control, but watch your balance drain. |

---

# Tips & Strategies

### Balance Warnings

* Below **$100** → `WARNING: LOW BALANCE`
* Below **$50** → `CRITICAL FUNDS`

### Minimap Awareness

* Gray rooms = Cleared
* Dark rooms = Unexplored
* Exit Portal = Orange

### Don't Stand Still

Ranged enemies fire lasers that deal heavy damage (**$25**). Stay mobile.

---

# Troubleshooting

### Game Won't Build

Ensure you are using **Java 21+**.

Refresh dependencies and rebuild:

```bash
./gradlew clean build
```

### Locked Rooms

Red laser doors open only when **all waves** in the room are cleared.

If the doors remain closed:

* Check the minimap.
* Search for remaining enemies.
* Ensure the current wave has been fully defeated.

---

## Version

**0.1 Alpha**

## Project

Software Engineering Coursework (NaUKMA 2026)

## Developers

* Mykola Vashchuk
* Demkiv Maxym
* Poplavskyi Dmytro

### **NaUKMA, 2026**
