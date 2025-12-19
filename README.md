# 📱 MyPhoneListPro

**MyPhoneListPro** is a privacy-focused Android contact manager that detects incoming and outgoing calls for privately stored contacts and supports smart auto-reply to reduce distractions.

---

## 📝 Description

MyPhoneListPro is an **advanced, privacy-first Android application** built on top of the *MyPhone List* concept. It extends private contact management with **call detection**, **spam-style caller identification**, and **smart auto-reply functionality**.

The app stores contacts in a **separate internal database**, fully isolated from the device’s default contact storage. This ensures that:

- 🔐 Private contacts remain inaccessible to third-party apps  
- 🎛️ Users retain full control over which contacts are exposed to system-wide permissions  

---

## 🔍 Call Detection & Spam-Style Identification

Android allows apps to receive call details **only when a phone number is not saved in the default contact list**. Leveraging this system behavior, MyPhoneListPro:

- Requests **Spam / Call Screening** permissions  
- Detects **incoming and outgoing calls**  
- Displays contact details **only for numbers saved inside this app**  
- Works **without accessing default phone contacts**  

---

## 🔕 Smart Auto-Reply to Reduce Distraction

The app helps users stay focused during:

- 📚 Exams  
- 🏢 Office hours  
- 🧠 Deep work sessions  
- 😴 Sleep  

Users can:

- Define **custom status messages** (Exam, Busy, Office, Sleep, Custom)  
- Select **favorite contacts**  
- Automatically send **SMS replies** to favorites when busy  

---

## ⚠️ Important Android Limitation

Full incoming and outgoing call handling is only possible when an app is set as the **default dialer**.

Current implementation:
- Uses **Spam / Call Screening APIs**  
- ❌ Not yet implemented as a full default dialer  
- 🧩 Project structure allows easy extension into a complete dialer app  

---

## ✨ Features

### 🔐 Privacy & Contacts
- Store contacts outside default phone contact storage  
- Private contacts hidden from third-party apps  
- Add, edit, and delete contacts  
- Import and export contacts (VCF & TXT)  

### 📞 Call Detection
- Detect incoming and outgoing calls (with permission)  
- Show caller details for privately stored contacts  
- Uses Android spam / call screening mechanism  
- Works only for contacts not saved in default contacts  

### ⭐ Smart Productivity Tools
- Favorite contacts management  
- Auto-reply SMS when user is busy  
- Custom status messages (Exam, Office, Sleep, Custom)  
- Three main feature toggles for full user control  

### 🧭 App Navigation
- 🏠 Home Tab  
- ⭐ Favourite Tab  
- 📊 Status Tab  

---

## 🛠️ Tech Stack

- **Language:** Kotlin  
- **Platform:** Android (Native)  
- **IDE:** Android Studio  
- **Database:** Room (SQLite)  
- **Architecture:** MVVM  
- **Services:** Foreground & Background Services  

### 🔑 Permissions
- Call Screening / Spam Detection  
- Phone State  
- SMS (for auto-reply functionality)  

---

## 🎯 Project Focus

- Privacy-first contact management  
- Minimal exposure to system permissions  
- Productivity and distraction reduction  
- Extensible architecture for future dialer support  


