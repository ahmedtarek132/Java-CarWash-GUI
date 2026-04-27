# 🚗 Concurrent Car Wash Simulation

<div align="center">
  <h3>▶️ Before Simulation (Initial State)</h3>
  <img src="https://github.com/user-attachments/assets/6d8e1978-83ba-47fc-b70a-d4a4e6003d28" alt="Before Simulation" width="700" style="border-radius: 10px; box-shadow: 0 4px 8px rgba(0,0,0,0.2);" />
</div>

<br/>

## 📝 About The Project
A Java-based, multi-threaded simulation of a car wash station. This project demonstrates the practical use of **Concurrency** and **Thread Synchronization** in Java. It uses **Semaphores** to manage a limited number of washing pumps and a waiting queue of cars, ensuring no race conditions occur while updating the interactive Graphical User Interface (GUI).

## 🖥️ Graphical User Interface (GUI)
The application features a modern, dark-themed interactive GUI built using **Java Swing** to visualize the multi-threading process in real-time. 

**The interface is divided into three main sections:**
1. **Simulation Settings (Top):** Allows the user to dynamically input:
   - `Waiting area capacity:` Maximum number of cars allowed in the queue.
   - `Number of pumps:` How many washing bays are available.
   - `Cars (space-separated):` The names of the arriving cars (e.g., *BMW Audi Tesla*).
2. **Live Output Console (Center):** A scrollable text area that logs every thread action in real-time (e.g., car arrivals, waiting status, washing progress, and completion).
3. **Dynamic Pump Status (Bottom):** Visual indicators for each pump that change color based on thread activity:
   - 🟩 **Green:** Pump is Free.
   - 🟥 **Red:** Pump is Occupied by a specific car.

<br/>

<div align="center">
  <h3>✅ After Simulation (Finished State)</h3>
  <img src="https://github.com/user-attachments/assets/ac074c2d-87b6-451e-8c1a-9b4886786b78" alt="After Simulation" width="700" style="border-radius: 10px; box-shadow: 0 4px 8px rgba(0,0,0,0.2);" />
</div>

<br/>

## ✨ Key Features
- **Multi-threading:** Each car and pump runs on its own independent thread.
- **Synchronization:** Uses `Semaphores` (Mutex, Empty, Full, Pumps) to manage shared resources efficiently.
- **Thread Safety:** Uses `SwingUtilities.invokeLater()` to safely update the GUI from background threads without causing interface freezes.

## 🛠️ Built With
- **Language:** Java
- **UI Framework:** Java Swing (`javax.swing`, `java.awt`)
- **Core Concepts:** Object-Oriented Programming (OOP), Concurrency, Mutex, Semaphores.
