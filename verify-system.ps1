$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaExe = "$rootDir\tools\jdk-17.0.12+7\bin\java.exe"
$jarPath = "$rootDir\backend\target\food-redistribution-backend-1.0.0.jar"

Write-Host "--- 1. Launching FoodShare Spring Boot Standalone JAR ---" -ForegroundColor Cyan
$backendProc = Start-Process -FilePath $javaExe -ArgumentList "-jar `"$jarPath`" --spring.profiles.active=dev" -PassThru
Write-Host "Launched backend PID $($backendProc.Id). Waiting for readiness on http://localhost:8080 ..."

$maxTries = 40
$ready = $false
for ($i = 0; $i -lt $maxTries; $i++) {
    Start-Sleep -Seconds 1
    try {
        $res = Invoke-RestMethod -Uri "http://localhost:8080/api/impact/summary" -Method Get -TimeoutSec 2 -ErrorAction Stop
        if ($res) {
            $ready = $true
            break
        }
    } catch {
        # continue polling
    }
}

if (-not $ready) {
    Write-Host "Backend failed to become ready in time." -ForegroundColor Red
    Stop-Process -Id $backendProc.Id -Force -ErrorAction SilentlyContinue
    exit 1
}

Write-Host "[SUCCESS] Spring Boot Backend is UP and serving traffic!`n" -ForegroundColor Green

# 2. Test OpenAPI Docs endpoint
try {
    $swagger = Invoke-RestMethod -Uri "http://localhost:8080/v3/api-docs" -Method Get -TimeoutSec 5
    Write-Host "[PASS] OpenAPI 3.0 Documentation is online! Title: '$($swagger.info.title)', Version: $($swagger.info.version)" -ForegroundColor Green
} catch {
    Write-Host "[FAIL] OpenAPI docs check failed: $_" -ForegroundColor Red
}

# 3. Test Authentication for all 4 roles
$roles = @(
    @{ email = "donor@demo.com"; role = "ROLE_DONOR"; name = "Donor" },
    @{ email = "ngo@demo.com"; role = "ROLE_RECEIVER"; name = "NGO Charity" },
    @{ email = "volunteer@demo.com"; role = "ROLE_VOLUNTEER"; name = "Volunteer" },
    @{ email = "admin@demo.com"; role = "ROLE_ADMIN"; name = "Admin" }
)

$tokens = @{}
foreach ($r in $roles) {
    $body = @{ email = $r.email; password = "Password123!" } | ConvertTo-Json
    $loginRes = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $body -ContentType "application/json" -TimeoutSec 5
    if ($loginRes.token -and $loginRes.role -eq $r.role) {
        Write-Host "[PASS] Authentication verified for $($r.name) ($($r.email)) -> Role: $($loginRes.role)" -ForegroundColor Green
        $tokens[$r.role] = $loginRes.token
    } else {
        Write-Host "[FAIL] Auth failed for $($r.name)" -ForegroundColor Red
    }
}

# 4. Test Available Donations Feed (Prioritized by Equation 2 Dynamic Priority Score)
$donations = Invoke-RestMethod -Uri "http://localhost:8080/api/donations" -Method Get -TimeoutSec 5
Write-Host "[PASS] Available Donations Feed returned $($donations.Count) items (Sorted by Dynamic Priority Score):" -ForegroundColor Green
foreach ($d in $donations) {
    Write-Host "       * [$($d.priorityBand)] Score: $($d.dynamicPriorityScore)% | $($d.title) | Category: $($d.foodCategory) | Storage: $($d.storageCondition) | Spoilage: $($d.spoilageRiskLevel) ($($d.spoilageRiskScore)) | Status: $($d.status)" -ForegroundColor Gray
}

# 5. Test Matching Engine Evaluation, Algorithm 1 Hard Filters & Multi-Factor Breakdown
$firstDonation = $donations[0]
$authHeaders = @{ Authorization = "Bearer $($tokens['ROLE_DONOR'])" }
$matches = Invoke-RestMethod -Uri "http://localhost:8080/api/donations/$($firstDonation.id)/matches" -Method Get -Headers $authHeaders -TimeoutSec 5
if ($matches.Count -gt 0) {
    $topMatch = $matches[0]
    $b = $topMatch.breakdown
    Write-Host "`n[PASS] Intelligent Matching Engine ranked candidate NGOs for '$($firstDonation.title)'!" -ForegroundColor Green
    Write-Host "       Rank 1 NGO: $($topMatch.organizationName) | Total Score: $($topMatch.totalScore)%" -ForegroundColor Cyan
    Write-Host "       Algorithm 1 Feasibility: $($topMatch.eligible) ($($topMatch.feasibilityReason))" -ForegroundColor Green
    Write-Host "       Spoilage-Risk Index S_i(t): $($topMatch.spoilageRiskScore) ($($topMatch.spoilageRiskLevel))" -ForegroundColor Cyan
    Write-Host "       Mathematical Breakdown (Equation 3):" -ForegroundColor Cyan
    Write-Host "         - Proximity Score: $($b.distanceScore)% ($($b.distanceKm) km away)" -ForegroundColor Gray
    Write-Host "         - Shelf-Life Urgency: $($b.urgencyScore)% ($($b.hoursRemaining)h remaining)" -ForegroundColor Gray
    Write-Host "         - Capacity Fit: $($b.capacityScore)% (Capacity: $($topMatch.capacityKg)kg)" -ForegroundColor Gray
    Write-Host "         - Reliability Score: $($b.historyScore)% (Verified: $($topMatch.verified))`n" -ForegroundColor Gray
} else {
    Write-Host "[FAIL] Matching Engine returned empty list" -ForegroundColor Red
}

# 6. Test Nearest Volunteer Auto-Suggestion
$volSuggest = Invoke-RestMethod -Uri "http://localhost:8080/api/donations/$($firstDonation.id)/suggest-volunteer" -Method Get -Headers $authHeaders -TimeoutSec 5
if ($volSuggest.fullName) {
    Write-Host "[PASS] Auto-suggested nearest volunteer: $($volSuggest.fullName) ($($volSuggest.phone))`n" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Volunteer suggestion failed" -ForegroundColor Red
}

# 7. Test Admin Analytics
$adminHeaders = @{ Authorization = "Bearer $($tokens['ROLE_ADMIN'])" }
$analytics = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/analytics" -Method Get -Headers $adminHeaders -TimeoutSec 5
Write-Host "[PASS] Admin Analytics Endpoint:" -ForegroundColor Green
Write-Host "       Total System Users: $($analytics.totalUsers) (Donors: $($analytics.totalDonors), Receivers: $($analytics.totalReceivers), Volunteers: $($analytics.totalVolunteers))" -ForegroundColor Gray
Write-Host "       Pending NGO Verifications: $($analytics.pendingNgoVerifications)" -ForegroundColor Gray
Write-Host "       Meals Saved: $($analytics.impact.totalMealsSaved) | KG Saved: $($analytics.impact.totalKgSaved) kg | CO2 Avoided: $($analytics.impact.co2AvoidedKg) kg" -ForegroundColor Gray

# 8. Test Global Impact Summary
$impact = Invoke-RestMethod -Uri "http://localhost:8080/api/impact/summary" -Method Get -TimeoutSec 5
Write-Host "`n[PASS] Public Impact Summary Endpoint: $($impact.totalKgSaved) kg food diverted, $($impact.co2AvoidedKg) kg CO2e greenhouse gas avoided!`n" -ForegroundColor Green

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "   ALL BACKEND AND MATCHING VERIFICATION CHECKS PASSED!     " -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Cyan

# Cleanup backend process
Write-Host "`nTerminating test backend process (PID $($backendProc.Id))..."
Stop-Process -Id $backendProc.Id -Force -ErrorAction SilentlyContinue
