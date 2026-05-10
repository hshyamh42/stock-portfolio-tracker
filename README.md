# 📈 Stock Portfolio Tracker

A real-time stock watchlist and portfolio management application built with **Java** and **Spring Boot**. Track your stocks, monitor live prices via WebSocket, and get instant alerts when prices hit your custom thresholds.

---

## ✨ Features

- **Watchlist Management** — Add, remove, and organize stocks you want to track
- **Real-Time Price Alerts** — Get notified instantly via WebSocket when a stock hits your target price
- **Gain & Loss Tracking** — View live profit/loss for each stock in your portfolio
- **Threshold Notifications** — Set custom buy/sell price thresholds per symbol
- **Email Alerts** — Receive email notifications when alert conditions are triggered
- **Scheduled Jobs** — Background Quartz scheduler keeps prices and data fresh
- **Angel Broking (SmartAPI) Integration** — Live market data via Angel Broking's SmartAPI

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 11+, Spring Boot |
| Real-time | WebSocket (SmartAPITicker) |
| Database | MySQL |
| Scheduler | Quartz Scheduler |
| Market Data | Angel Broking SmartAPI, Alpha Vantage |
| Frontend | Thymeleaf, HTML, JavaScript |
| Email | Spring Mail (SMTP) |
| Build Tool | Maven |

---

## 🚀 Getting Started

### Prerequisites

- Java 11+
- Maven 3.6+
- MySQL 8+
- Angel Broking SmartAPI credentials
- Alpha Vantage API key

### 1. Clone the Repository

```bash
git clone https://github.com/hshyamh42/stock-portfolio-tracker.git
cd stock-portfolio-tracker
```

### 2. Set Up the Database

Create a MySQL database:

```sql
CREATE DATABASE share_market;
```

Run the schema scripts from `src/main/resources/`.

### 3. Configure Environment Variables

Copy the example env file and fill in your credentials:

```bash
cp env.sh .env
```

Set the following variables:

```bash
export DB_URL=jdbc:mysql://localhost:3306/share_market
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password

export SMARTAPI_KEY=your_smartapi_key
export SMARTAPI_USERNAME=your_email
export SMARTAPI_CLIENT_ID=your_client_id
export SMARTAPI_PIN=your_pin
export SMARTAPI_PASSWORD=your_password
export SMARTAPI_TOTP_SECRET=your_totp_secret

export ALPHAVANTAGE_KEY=your_alphavantage_key

export EMAIL_USERNAME=your_email
export EMAIL_PASSWORD=your_email_password
export EMAIL_FROM=your_email
export EMAIL_TO=recipient_email
```

### 4. Run the Application

```bash
source env.sh
mvn spring-boot:run
```

Access the app at: `http://localhost:8080`

---

## 📂 Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/trading/
│   │       ├── controller/     # REST & Web controllers
│   │       ├── service/        # Business logic
│   │       ├── model/          # JPA entities
│   │       ├── repository/     # Spring Data repositories
│   │       ├── scheduler/      # Quartz jobs
│   │       └── websocket/      # WebSocket config & handlers
│   └── resources/
│       ├── application.properties
│       ├── quartz.properties
│       └── templates/          # Thymeleaf HTML templates
```

---

## ⚙️ How It Works

1. **Add stocks** to your watchlist via the UI
2. **Set price thresholds** — high and low alert prices per stock
3. The app connects to **Angel Broking SmartAPI** via WebSocket for live price feeds
4. When a price **crosses your threshold**, an alert fires instantly
5. **Gain/loss** is calculated in real-time based on your buy price vs current price
6. **Email notifications** are sent when alert conditions are met

---

## 🔒 Security Notes

- All credentials are managed via environment variables — never hardcoded
- `.env` files are excluded from version control via `.gitignore`
- Refer to `env.sh` as a template for required environment variables

---

## 📄 License

This project is for personal and educational use.

---

## 🙋‍♂️ Author

**hshyamh42** — [github.com/hshyamh42](https://github.com/hshyamh42)
