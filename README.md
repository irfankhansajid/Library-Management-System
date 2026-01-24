#  Android Project Library Management System

A robust Android application developed for the **Mobile Computing Lab** varsity project. This app streamlines library operations by connecting local inventory management with the **Google Books API**.

---

## Project Description
Designed to handle the dual needs of a modern library. It provides a seamless interface for students to discover books and a powerful administrative suite for librarians to manage stock. The project leverages **Java** and **XML** with a focus on Object-Oriented Programming (OOP) to ensure code reusability and scalability.

## Tech Stack
* **Language:** Java
* **UI Design:** XML (Material Design)
* **Networking:** Volley Library (REST API Integration)
* **API:** Google Books API
* **Concepts:** OOP (Inheritance, Polymorphism, Encapsulation), User Authentication, JSON Parsing.

---

##  User Roles & Features

### 1. User (Student/Reader)
* **Browse & Search:** Check the availability of books in the local library.
* **Global Discovery:** Search for any book globally using the **Google Books API**.
* **Borrowing Track:** View a list of currently borrowed books.
* **Request Feature:** If a book is missing from the local collection, users can send an automated request to the Librarian to add it.

### 2. Librarian (Admin)
* **Manual Management:** Full CRUD (Create, Read, Update, Delete) for local books.
* **Smart Import:** Add new books instantly by fetching data from the Google Books API.
* **Request Handling:** View and approve book requests sent by users.
* **Inventory Control:** Toggle book status between `Available` and `Borrowed`.

---

## 🏗 Project Structure (OOP Implementation)
To meet the requirements of the Mobile Computing Lab, the project is structured as follows:
* **Models:** `User`, `Librarian`, and `Book` classes (Demonstrating Encapsulation).
* **Adapters:** Custom RecyclerView adapters for displaying book lists.
* **API Handler:** A dedicated Volley singleton class for managing network requests.

---

## 🚀 Installation & Setup
1. **Clone the repo:**
   ```bash
   git clone [https://github.com/yourusername/your-repo-name.git](https://github.com/yourusername/your-repo-name.git)


---

## 🎓 Academic Credentials
* **Course:** Mobile Computing Lab
* **Project Theme:** Library Management & API Integration
* **Developer:** [Irfan Khan]
* **Semester:** [7th, Fall 2025]
* **Department:** Computer Science & Engineering
