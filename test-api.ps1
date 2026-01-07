# Simple API Test Script for Hospital Management System

Write-Host "Testing Hospital Management API..." -ForegroundColor Green
Write-Host ""

# Test 1: GET Public Doctors Endpoint
Write-Host "1. Testing GET /public/doctors" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/public/doctors" -Method GET
    Write-Host "   Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)" -ForegroundColor Cyan
} catch {
    Write-Host "   Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 2: POST Signup Endpoint
Write-Host "2. Testing POST /auth/signup" -ForegroundColor Yellow
$signupBody = @{
    username = "testuser_$(Get-Random)"
    password = "test123"
    name = "Test User"
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/signup" -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body $signupBody
    Write-Host "   Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)" -ForegroundColor Cyan
} catch {
    Write-Host "   Error: $_" -ForegroundColor Red
    Write-Host "   Error Details: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 3: POST Login Endpoint
Write-Host "3. Testing POST /auth/login" -ForegroundColor Yellow
$loginBody = @{
    username = "testuser"
    password = "test123"
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/login" -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body $loginBody
    Write-Host "   Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)" -ForegroundColor Cyan
} catch {
    Write-Host "   Error: $_" -ForegroundColor Red
    Write-Host "   Error Details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Test completed!" -ForegroundColor Green




