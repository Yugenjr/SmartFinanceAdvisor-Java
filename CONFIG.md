# Configuration Guide

## API Configuration

### Groq API Key Setup

1. **Get your API key** from [Groq Console](https://console.groq.com/)
2. **Choose one of these methods** to configure your API key:

#### Method 1: Environment Variable (Recommended)
```bash
# Windows PowerShell
$env:GROQ_API_KEY="your-groq-api-key-here"

# Windows Command Prompt
set GROQ_API_KEY=your-groq-api-key-here

# Linux/Mac
export GROQ_API_KEY="your-groq-api-key-here"
```

#### Method 2: Direct Code Update
- Open `src/main/java/com/financialadvisor/simple/SimpleFinancialAdvisorWithGroq.java`
- Replace `"your-groq-api-key-here"` with your actual API key
- **Warning**: Don't commit this change to version control!

### Example API Key Format
```
gsk_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

## Security Notes

- ✅ **Never commit API keys** to version control
- ✅ **Use environment variables** for production
- ✅ **Keep your API key secret** and don't share it
- ✅ **Rotate keys regularly** for security

## Running with API Key

### Web Interface
```bash
# Set environment variable first
$env:GROQ_API_KEY="your-api-key"

# Then run the application
java -cp target\classes com.financialadvisor.web.LightweightWebServer
```

### Console Mode
```bash
# Set environment variable first
$env:GROQ_API_KEY="your-api-key"

# Then run the application
java -cp target\classes com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq
```

## Fallback Mode

The application works perfectly without an API key too! It will:
- ✅ **Detect missing/invalid API key**
- ✅ **Automatically use local fallback**
- ✅ **Provide comprehensive financial advice**
- ✅ **Continue all functionality**

So you can run it immediately even without setting up the API key!