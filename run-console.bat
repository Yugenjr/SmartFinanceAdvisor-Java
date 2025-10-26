@echo off
echo Loading configuration...

REM Load environment variables from config.env
for /f "tokens=1,2 delims==" %%i in (config.env) do (
    set %%i=%%j
)

echo Starting SmartFinanceAdvisor Console...
java -cp target\classes com.financialadvisor.simple.SimpleFinancialAdvisorWithGroq

pause