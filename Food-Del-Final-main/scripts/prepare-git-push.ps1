# Prepare repository for Git push
Write-Host "=== Preparing Repository for Git Push ===" -ForegroundColor Cyan

# Check if git is initialized
if (-not (Test-Path ".git")) {
    Write-Host "`nInitializing Git repository..." -ForegroundColor Yellow
    git init
    Write-Host "✅ Git initialized" -ForegroundColor Green
} else {
    Write-Host "`n✅ Git repository already initialized" -ForegroundColor Green
}

# Check git status
Write-Host "`nChecking repository status..." -ForegroundColor Yellow
git status --short

# Add all files
Write-Host "`nStaging all files..." -ForegroundColor Yellow
git add .

# Show what will be committed
Write-Host "`nFiles to be committed:" -ForegroundColor Cyan
git status --short

# File count
$fileCount = (git diff --cached --name-only | Measure-Object).Count
Write-Host "`nTotal files staged: $fileCount" -ForegroundColor Green

Write-Host "`n=== Next Steps ===" -ForegroundColor Cyan
Write-Host "1. Review staged files above" -ForegroundColor White
Write-Host "2. Commit changes:" -ForegroundColor White
Write-Host "   git commit -m 'Initial commit: Complete food delivery system'" -ForegroundColor Yellow
Write-Host "`n3. Add remote repository:" -ForegroundColor White
Write-Host "   git remote add origin <your-repo-url>" -ForegroundColor Yellow
Write-Host "`n4. Push to remote:" -ForegroundColor White
Write-Host "   git branch -M main" -ForegroundColor Yellow
Write-Host "   git push -u origin main" -ForegroundColor Yellow

Write-Host "`n=== Repository Summary ===" -ForegroundColor Cyan
Write-Host "✅ All documentation moved to docs/ folder" -ForegroundColor Green
Write-Host "✅ All scripts moved to scripts/ folder" -ForegroundColor Green
Write-Host "✅ All SQL files moved to sql/ folder" -ForegroundColor Green
Write-Host "✅ README.md created in root" -ForegroundColor Green
Write-Host "✅ .gitignore configured" -ForegroundColor Green
Write-Host "✅ All files staged for commit" -ForegroundColor Green

Write-Host "`n⚠️  Before pushing, ensure:" -ForegroundColor Yellow
Write-Host "   - No sensitive data (passwords, API keys)" -ForegroundColor White
Write-Host "   - .env files are in .gitignore" -ForegroundColor White
Write-Host "   - Large files are excluded" -ForegroundColor White
Write-Host "   - Build artifacts (target/, node_modules/) are ignored" -ForegroundColor White
