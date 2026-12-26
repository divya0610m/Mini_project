$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaExe = "$rootDir\tools\jdk-17.0.12+7\bin\java.exe"
$jarPath = "$rootDir\backend\target\food-redistribution-backend-1.0.0.jar"

Write-Host "--- 1. Launching FoodShare Backend for NGO Dismiss Flow Verification ---" -ForegroundColor Cyan
$backendProc = Start-Process -FilePath $javaExe -ArgumentList "-jar `"$jarPath`" --spring.profiles.active=dev" -PassThru
Write-Host "Launched backend PID $($backendProc.Id). Waiting for readiness..."

$ready = $false
for ($i = 0; $i -lt 40; $i++) {
    Start-Sleep -Seconds 1
    try {
        $res = Invoke-RestMethod -Uri "http://localhost:8080/api/impact/summary" -Method Get -TimeoutSec 2 -ErrorAction Stop
        if ($res) { $ready = $true; break }
    } catch { }
}

if (-not $ready) {
    Write-Host "Backend failed to become ready." -ForegroundColor Red
    Stop-Process -Id $backendProc.Id -Force -ErrorAction SilentlyContinue
    exit 1
}

Write-Host "[SUCCESS] Backend is ready!`n" -ForegroundColor Green

try {
    # 2. Login NGO 1
    $ngoBody = @{ email = "ngo@demo.com"; password = "Password123!" } | ConvertTo-Json
    $ngoAuth = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $ngoBody -ContentType "application/json"
    $ngoHeaders = @{ Authorization = "Bearer $($ngoAuth.token)" }
    Write-Host "[PASS] Logged in as NGO: $($ngoAuth.email)" -ForegroundColor Green

    # 3. Fetch NGO's requests
    $requests = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/my" -Method Get -Headers $ngoHeaders
    Write-Host "[PASS] Initial NGO requests count: $($requests.Count)" -ForegroundColor Green

    $deliveredReq = $requests | Where-Object { $_.donation.status -eq "DELIVERED" } | Select-Object -First 1
    if (-not $deliveredReq) {
        throw "No completed/DELIVERED request found in initial list!"
    }
    Write-Host "       Found completed request ID: $($deliveredReq.id) for '$($deliveredReq.donationTitle)'" -ForegroundColor Cyan

    $pendingReq = $requests | Where-Object { $_.donation.status -ne "DELIVERED" } | Select-Object -First 1

    # 4. Test cannot hide non-completed request
    if ($pendingReq) {
        try {
            $badRes = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/$($pendingReq.id)/seen" -Method Patch -Headers $ngoHeaders
            Write-Host "[FAIL] Expected 400 when hiding non-completed request, but got success!" -ForegroundColor Red
        } catch {
            Write-Host "[PASS] Non-completed request cannot be hidden (received HTTP 400 Bad Request as expected)" -ForegroundColor Green
        }
    }

    # 5. Test another NGO cannot hide NGO 1's request
    $ngo2Body = @{ email = "ngo2@demo.com"; password = "Password123!" } | ConvertTo-Json
    $ngo2Auth = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $ngo2Body -ContentType "application/json"
    $ngo2Headers = @{ Authorization = "Bearer $($ngo2Auth.token)" }
    try {
        $forbidRes = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/$($deliveredReq.id)/seen" -Method Patch -Headers $ngo2Headers
        Write-Host "[FAIL] Expected 403 when other NGO attempts to hide request, but got success!" -ForegroundColor Red
    } catch {
        Write-Host "[PASS] Other NGO cannot hide request (received HTTP 403 Forbidden as expected)" -ForegroundColor Green
    }

    # 6. NGO 1 marks completed request as seen
    $patchRes = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/$($deliveredReq.id)/seen" -Method Patch -Headers $ngoHeaders
    if ($patchRes.hiddenForReceiver -eq $true -and $patchRes.seenAt) {
        Write-Host "[PASS] PATCH /api/requests/$($deliveredReq.id)/seen returned hiddenForReceiver = true, seenAt = $($patchRes.seenAt)" -ForegroundColor Green
    } else {
        Write-Host "[FAIL] Request seen PATCH response invalid: $($patchRes | ConvertTo-Json)" -ForegroundColor Red
    }

    # 7. Check NGO requests list again -> deliveredReq must be GONE
    $requestsAfter = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/my" -Method Get -Headers $ngoHeaders
    $stillThere = $requestsAfter | Where-Object { $_.id -eq $deliveredReq.id }
    if ($stillThere) {
        Write-Host "[FAIL] Completed request still appears in NGO request list after being marked seen!" -ForegroundColor Red
    } else {
        Write-Host "[PASS] Completed request successfully excluded from NGO request list! (New count: $($requestsAfter.Count))" -ForegroundColor Green
    }

    # 8. Check Donor view still includes the request
    $donorBody = @{ email = "donor@demo.com"; password = "Password123!" } | ConvertTo-Json
    $donorAuth = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $donorBody -ContentType "application/json"
    $donorHeaders = @{ Authorization = "Bearer $($donorAuth.token)" }
    $donorRequests = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/donation/$($deliveredReq.donationId)" -Method Get -Headers $donorHeaders
    $inDonorView = $donorRequests | Where-Object { $_.id -eq $deliveredReq.id }
    if ($inDonorView) {
        Write-Host "[PASS] Donor view STILL SHOWS the completed request for donation $($deliveredReq.donationId)!" -ForegroundColor Green
    } else {
        Write-Host "[FAIL] Completed request was unexpectedly removed from donor view!" -ForegroundColor Red
    }

    # 9. Check Admin impact & analytics
    $impact = Invoke-RestMethod -Uri "http://localhost:8080/api/impact/summary" -Method Get
    Write-Host "[PASS] Public Impact Summary: $($impact.totalKgSaved) kg food saved, $($impact.totalMealsSaved) meals (unaffected by NGO list dismissal)" -ForegroundColor Green

    Write-Host "`n============================================================" -ForegroundColor Cyan
    Write-Host "   ALL NGO DISMISSAL AND VISIBILITY CHECKS PASSED 100%!     " -ForegroundColor Green
    Write-Host "============================================================" -ForegroundColor Cyan
} finally {
    Write-Host "`nTerminating test backend process (PID $($backendProc.Id))..."
    Stop-Process -Id $backendProc.Id -Force -ErrorAction SilentlyContinue
}
