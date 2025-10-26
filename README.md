# 🏦 SmartFinanceAdvisor-Java

> **AI-Powered Financial Advisory System with Premium Web Interface**

A comprehensive financial advisor application that combines AI-powered advice with beautiful web interface, built with Java and featuring both console and web modes.

![Java](https://img.shields.io/badge/Java-17+-orange.svg)
![AI](https://img.shields.io/badge/AI-Groq%20API-blue.svg)
![Web](https://img.shields.io/badge/Interface-Premium%20Web%20UI-green.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

## ✨ Features

### 🤖 **AI-Powered Advice**
- **Groq API Integration** - Advanced AI using `llama-3.1-8b-instant` model
- **Intelligent Fallback** - Local advisory system when API is unavailable
- **Risk Assessment** - Conservative, Moderate, and Aggressive strategies
- **Legality Verification** - Built-in compliance checking

### 🌐 **Premium Web Interface**
- **Million-Dollar Design** - Modern glassmorphism UI with luxury aesthetics
- **Responsive Layout** - Works perfectly on desktop and mobile
- **Real-time Processing** - Live AI advice with loading states
- **Professional Formatting** - Beautiful result display with emojis and formatting

### 🎯 **Smart Analysis**
- **User Profiling** - Age, country, risk preference, investment horizon
- **Intent Recognition** - Automatic categorization of financial queries
- **Localized Advice** - Country-specific recommendations (supports India, US, etc.)
- **Safety Features** - Illegal activity detection and refusal system

## 🚀 Quick Start

### Prerequisites
- **Java 17+** installed on your system
- **Groq API key** from [Groq Console](https://console.groq.com/) (free)
- **Internet connection** for AI features (optional - works offline too)

### 1. Clone the Repository
```bash
git clone https://github.com/Yugenjr/SmartFinanceAdvisor-Java.git
cd SmartFinanceAdvisor-Java
```

### 2. Configure API Key
Create a `config.env` file in the project root:
```env
GROQ_API_KEY=your_actual_groq_api_key_here
```

### 3. Compile the Project
```bash
# Create target directory
mkdir target\classes

# Compile all Java files
javac -d target\classes src\main\java\com\financialadvisor\model\*.java src\main\java\com\financialadvisor\simple\*.java src\main\java\com\financialadvisor\web\*.java
```

### 4. Run the Application

#### 🌐 **Web Interface (Recommended)**
```bash
# Windows: Use batch file
run-web.bat

# Manual: Set environment and run
set GROQ_API_KEY=your_key_here
java -cp target\classes com.financialadvisor.web.LightweightWebServer

# Open browser to: http://localhost:9090
```

#### 💻 **Console Mode**
```bash
# Windows: Use batch file  
run-console.bat

# Manual: Set environment and run
set GROQ_API_KEY=your_key_here
java -cp target\classes com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq
```

## 🎨 Screenshots

### Premium Web Interface
The web interface features a luxury design with:
- **Dark glassmorphism theme** with gradient backgrounds
- **Interactive forms** with validation
- **Real-time AI processing** with loading states
- **Professional result formatting** with emojis and styling

### Console Interface
The console version provides:
- **Beautiful Unicode borders** and formatting
- **Color-coded advice** sections
- **Professional text wrapping** and layout

## 🛠️ Architecture

### Project Structure
```
src/
├── main/java/com/financialadvisor/
│   ├── model/              # Data models
│   │   ├── AdviceResult.java
│   │   ├── UserProfile.java
│   │   └── Verdict.java
│   ├── simple/             # Console application
│   │   └── SimpleFinancialAdvisorWithGroq.java
│   ├── web/                # Web application
│   │   ├── LightweightWebServer.java
│   │   └── AdvisorController.java
│   └── test/               # Testing utilities
└── main/resources/static/  # Web assets
    ├── index.html          # Premium UI
    ├── styles.css          # Luxury styling
    └── app.js              # Interactive functionality
```

### Key Components

#### **Core Models**
- `UserProfile` - User demographics and preferences
- `AdviceResult` - Structured advice response
- `Verdict` - Legality assessment with confidence scoring

#### **AI Integration**
- **Primary**: Groq API with llama-3.1-8b-instant
- **Fallback**: Local advisory engine with risk-based recommendations
- **Safety**: Built-in illegal activity detection

#### **Web Server**
- **Lightweight HTTP Server** - No external dependencies
- **JSON API** - RESTful endpoint at `/api/advice`
- **Static File Serving** - Serves HTML/CSS/JS assets

## 🔧 Configuration

### API Configuration
The application uses Groq API for AI-powered advice. For setup instructions, see [CONFIG.md](CONFIG.md).

**Quick Setup:**
```bash
# Set your API key (get it from https://console.groq.com/)
$env:GROQ_API_KEY="your-groq-api-key-here"

# Run the application
java -cp target\classes com.financialadvisor.web.LightweightWebServer
```

**Note**: The application works perfectly without an API key too! It automatically falls back to comprehensive local advice.

### Customization
- **Port**: Change port in `LightweightWebServer.java` (default: 9090)
- **Styling**: Modify `styles.css` for UI customization
- **Advice Logic**: Update local fallback in `generateLocalAdviceList()`

## 📊 API Usage

### Web API Endpoint
```http
POST /api/advice
Content-Type: application/json

{
  "age": 30,
  "country": "IN",
  "riskPreference": "MODERATE",
  "horizon": "LONG",
  "question": "I want to invest 100000 rupees in mutual funds. Is this a good strategy?"
}
```

### Response Format
```json
{
  "parsedIntent": "Investment inquiry",
  "advice": [
    "Build an emergency fund covering 3-6 months of expenses",
    "Balance between safe bonds (60%) and growth investments (40%)",
    "Consider diversified mutual funds or index funds"
  ],
  "legalityVerdict": {
    "verdict": "LIKELY_LEGAL",
    "confidence": 0.8,
    "rationale": "No obvious legal concerns detected"
  },
  "isRefusal": false,
  "refusalMessage": null
}
```

## 🎯 Use Cases

### Personal Finance
- **Investment Planning** - Get personalized investment strategies
- **Risk Assessment** - Understand your risk tolerance
- **Goal Setting** - Plan for short-term and long-term objectives

### Educational
- **Financial Literacy** - Learn about different investment options
- **Risk Education** - Understand investment risks and rewards
- **Compliance Learning** - Learn about legal considerations

### Professional
- **Client Consultation** - Use as a starting point for financial discussions
- **Research Tool** - Quick insights for financial planning
- **Demo System** - Showcase AI-powered financial technology

## 🤝 Contributing

We welcome contributions! Here's how you can help:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/AmazingFeature`)
3. **Commit** your changes (`git commit -m 'Add some AmazingFeature'`)
4. **Push** to the branch (`git push origin feature/AmazingFeature`)
5. **Open** a Pull Request

### Areas for Contribution
- 🌍 **Localization** - Add support for more countries/languages
- 🎨 **UI/UX** - Enhance the web interface design
- 🤖 **AI Models** - Integration with additional AI providers
- 📊 **Analytics** - Add usage tracking and insights
- 🔒 **Security** - Enhanced security features and validation

## 📋 Testing

### Manual Testing
```bash
# Test API directly
java -cp target\classes com.financialadvisor.test.ApiTest

# Test web interface
# 1. Start server: java -cp target\classes com.financialadvisor.web.LightweightWebServer
# 2. Open: http://localhost:9090
# 3. Submit test questions
```

### Test Scenarios
- ✅ **AI API Success** - Normal operation with Groq API
- 🔄 **Fallback Mode** - Operation when API is unavailable
- ⚠️ **Error Handling** - Invalid inputs and network issues
- 🛡️ **Security** - Illegal activity detection

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **Groq** - For providing the AI API powering intelligent advice
- **Java Community** - For the robust ecosystem and tools
- **Open Source Community** - For inspiration and best practices

## 📞 Contact

**Yugenjr** - [GitHub Profile](https://github.com/Yugenjr)

**Project Link**: [https://github.com/Yugenjr/SmartFinanceAdvisor-Java](https://github.com/Yugenjr/SmartFinanceAdvisor-Java)

---

⭐ **Star this repository if you found it helpful!**

💡 **Have ideas for improvement? Open an issue or submit a pull request!**

🎯 **Looking for financial advice? Try the live demo at http://localhost:9090 after running the server!**

A simple Java console application that provides general financial advice and legality verification using local rules and optional Grok API integration.

## Features

- Interactive console-based financial advisor
- User profile collection (age, country, risk preference, investment horizon)
- Local rule-based financial advice generation
- Optional Grok API integration for enhanced advice
- Legality verification for financial queries
- Session history with privacy protection
- Comprehensive logging and error handling

## Requirements

- Java 17 or later
- Maven 3.6 or later

## Build Instructions

### Simple Version (No External Dependencies)
1. Navigate to the project directory
2. Compile the classes:
```cmd
javac -d target\classes src\main\java\com\financialadvisor\model\*.java
javac -cp target\classes -d target\classes src\main\java\com\financialadvisor\simple\SimpleFinancialAdvisor.java
```

### Full Version (With Maven)
1. Clone or download the project
2. Navigate to the project directory
3. Build the project:
```bash
mvn clean package
```

## Running the Application

### Quick Start (Simple Version)
1. Compile: `javac -d target\classes src\main\java\com\financialadvisor\model\*.java src\main\java\com\financialadvisor\simple\SimpleFinancialAdvisor.java`
2. Run: `java -cp target\classes com.financialadvisor.simple.SimpleFinancialAdvisor`
3. Or use the provided run script: `run.bat`

### Full Version (With Grok API Integration)
*Note: Requires Maven for dependency management*
```bash
mvn clean package
java -jar target/financial-advisor-1.0.0.jar
```

### With Grok API Integration
Set the following environment variables before running:
```bash
export GROK_API_URL="https://api.x.ai/v1"
export GROK_API_KEY="your_grok_api_key_here"
```

On Windows:
```cmd
set GROK_API_URL=https://api.x.ai/v1
set GROK_API_KEY=your_grok_api_key_here
```

## Sample CLI Session

```
========================================
Financial Advice and Legality Verification v1.0
========================================

Enter your name (optional): John
Enter your age: 25
Enter your country (ISO2 code, e.g., US, IN): US
Risk preference (conservative/moderate/aggressive): moderate
Investment horizon (short/long): long

Profile created successfully!
You can now ask financial questions. Type 'exit' to quit, 'history' to view past sessions, 'clear-history' to delete history.

Enter your financial question:
I have $10,000 saved. Should I invest in stocks or crypto?

Processing...

==================================================
ANALYSIS:
Parsed intent: investment inquiry, cryptocurrency interest

ADVICE:
1) Build an emergency fund covering 3-6 months of expenses
2) Balance between safe bonds (60%) and growth investments (40%)
3) Consider diversified mutual funds or ETFs
4) Long-term investing allows for compound growth benefits
5) Consider systematic investment plans (SIP) for regular investing
6) Cryptocurrencies are high-risk; invest only what you can afford to lose
7) Research regulatory status of crypto in your jurisdiction
8) Always consult with licensed financial advisors for personalized advice
9) DISCLAIMER: This is general information only. Consult licensed financial professionals for personalized advice.

LEGALITY VERIFICATION:
Verdict: UNKNOWN (confidence: 0.60)
Rationale: This involves regulated financial activities. Check local regulations and consult licensed professionals.
==================================================

Type 'history' to view past sessions, or enter another question:
```

## Commands

- `exit` or `quit` - Exit the application
- `history` - View recent session history (masked for privacy)
- `clear-history` - Delete all session history

## Session Storage

Sessions are automatically saved to `sessions.json` in your home directory. Sensitive information (SSNs, account numbers) is automatically masked before storage.

## Testing

Run the basic tests:
```bash
mvn test
```

## Configuration

### Environment Variables
- `GROK_API_URL` - Base URL for Grok API (e.g., https://api.x.ai/v1)
- `GROK_API_KEY` - Your Grok API key for enhanced advice

### Logging
Logs are written to `financial-advisor.log` in the application directory. Log level can be adjusted in `src/main/resources/logback.xml`.

## Safety Features

- Automatic refusal of potentially illegal requests
- Content filtering for tax evasion, money laundering, fraud
- Privacy protection with automatic PII masking
- Rate limiting for API calls (5 calls/minute)
- Input validation and sanitization

## Disclaimer

This application provides general financial information only and is not a substitute for professional financial advice. Always consult with licensed financial professionals for personalized investment recommendations.

## Dependencies

- SLF4J + Logback (Logging)
- Jackson (JSON processing)
- JUnit 5 (Testing)
- Java 17+ HTTP Client (API calls)

## Project Structure

```
src/
├── main/java/com/financialadvisor/
│   ├── app/           # Main application entry point
│   ├── api/           # External API clients (Grok)
│   ├── cli/           # Console interface and session management
│   ├── model/         # Data models and records
│   ├── service/       # Business logic and advice generation
│   └── util/          # Utility classes
├── main/resources/
│   └── logback.xml    # Logging configuration
└── test/java/         # Unit tests
```