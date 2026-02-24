@echo off
REM Test script for RKSP microservices
REM Wait for services to fully start
echo Ожидание инициализации сервисов...
timeout /t 10 /nobreak

echo.
echo ============================================
echo Testing ingest-service
echo ============================================
echo Проверка доступности Swagger UI...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8080/swagger-ui.html' -UseBasicParsing; Write-Host 'OK - Status Code: ' $response.StatusCode } catch { Write-Host 'ERROR: ' $_.Exception.Message }"

echo.
echo Отправка тестового события...
powershell -Command @'
$json = @{
    идентификатор = 1
    фамилия = "Иванов"
    имя = "Иван"
    группа = "ПМ-22"
    дата_события = "2026-02-24"
    время_получения = Get-Date -Format "yyyy-MM-ddTHH:mm:ss"
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/api/v1/events' `
        -Method Post `
        -ContentType 'application/json' `
        -Body $json `
        -UseBasicParsing
    Write-Host "OK - Status Code: " $response.StatusCode
} catch {
    Write-Host "ERROR: " $_.Exception.Message
}
'@

echo.
echo ============================================
echo Testing processor-service
echo ============================================
echo Проверка доступности Swagger UI...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8081/swagger-ui.html' -UseBasicParsing; Write-Host 'OK - Status Code: ' $response.StatusCode } catch { Write-Host 'ERROR: ' $_.Exception.Message }"

echo.
echo Получение статистики событий...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8081/api/v1/events/count' -Method Post -UseBasicParsing; Write-Host 'OK - Status Code: ' $response.StatusCode; Write-Host $response.Content } catch { Write-Host 'ERROR: ' $_.Exception.Message }"

echo.
echo ============================================
echo Тестирование завершено
echo ============================================

pause
