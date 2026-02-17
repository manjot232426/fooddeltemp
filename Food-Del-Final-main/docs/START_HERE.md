# 🚀 START HERE - Food Delivery System

## ⚠️ IMPORTANT: Data Seeders Issue

**Problem:** Even after clearing the database, you see 5 dummy restaurants (Pizza Palace, Burger Haven, etc.)

**Cause:** Services have automatic data seeders that recreate dummy data on startup.

**Solution:** Data seeders have been disabled. You need to rebuild the services:

```powershell
# Quick fix - run this script
.\rebuild-services.ps1

# Then clear database
.\clear-data-simple.ps1
```

See `DATA_SEEDER_DISABLED.md` for details.

---

## What You Need to Do Right Now

### Step 1: Use the Simple Scripts
The PowerShell scripts had parsing issues. Use these instead:

```powershell
# Clear old data
.\clear-data-simple.ps1

# Setup restaurant for owner
.\setup-owner-simple.ps1
```

### Step 2: Verify Services are Running
Open: http://localhost:8761

You should see 6 services registered.

### Step 3: Test the Application
Open: http://localhost:3000

Login as: `owner@fooddel.com` / `password`

Navigate to:
- `/owner/restaurants` - Should show "Bella Italia"
- `/owner/orders` - Should load (empty is OK)

## ✅ What's Been Fixed

1. **Agent Frontend Integration** - All agent pages now use real backend data
2. **CORS Issues** - Fixed duplicate CORS headers
3. **Owner Pages** - Created test restaurant data
4. **Data Management** - Scripts to clear and setup data
5. **PowerShell Scripts** - Created simple versions that work

## 📁 Important Files

### Scripts (Use These!)
- `clear-data-simple.ps1` - Clear all test data
- `setup-owner-simple.ps1` - Create test restaurant
- `QUICK_START_COMMANDS.md` - All commands you need
- `QUICK_TROUBLESHOOTING.md` - Common issues & fixes

### Documentation
- `MANUAL_TESTING_GUIDE_COMPLETE.md` - How to test the system
- `OWNER_PAGES_FIX.md` - Explains owner pages issues
- `AGENT_INTEGRATION_COMPLETE.md` - Agent integration details

### SQL Files
- `clear-all-data.sql` - SQL to clear data
- `setup-owner-data.sql` - SQL to create restaurant
- `seed-users.sql` - User accounts

## 🧪 Test Accounts

| Role | Email | Password |
|------|-------|----------|
| Customer | customer@fooddel.com | password |
| Owner | owner@fooddel.com | password |
| Agent | agent@fooddel.com | password |
| Admin | admin@fooddel.com | password |

## 🔧 Quick Commands

### Start Everything
```powershell
docker-compose up -d
Start-Sleep -Seconds 60
```

### Check Status
```powershell
docker-compose ps
```

### View Logs
```powershell
docker-compose logs -f <service-name>
```

### Restart Service
```powershell
docker-compose restart <service-name>
```

## 🐛 Common Issues

### Owner Pages Keep Loading
```powershell
.\setup-owner-simple.ps1
```

### CORS Errors
```powershell
docker-compose restart api-gateway delivery-service
Start-Sleep -Seconds 30
```

### Login Fails (503)
```powershell
docker-compose restart user-service
Start-Sleep -Seconds 30
```

### Services Not in Eureka
```powershell
docker-compose restart
Start-Sleep -Seconds 60
```

## 📊 System Architecture

```
Frontend (React) :3000
    ↓
API Gateway :8080
    ↓
├─ User Service :8081
├─ Restaurant Service :8082
├─ Order Service :8083
├─ Delivery Service :8084
├─ Payment Service :8085
└─ Notification Service :8086
    ↓
Eureka Server :8761
MySQL :3306
Kafka :9092
```

## 🎯 Next Steps

1. **Run the simple scripts** to setup data
2. **Test owner login** and verify pages work
3. **Test complete flow** (customer → owner → agent)
4. **Check documentation** for detailed testing guide

## 💡 Pro Tips

- Always check Eureka (http://localhost:8761) first
- Wait 30-60 seconds after restarting services
- Use simple scripts to avoid PowerShell issues
- Check browser console (F12) for errors
- View service logs for debugging

## 📞 Need Help?

1. Check `QUICK_TROUBLESHOOTING.md`
2. Check `QUICK_START_COMMANDS.md`
3. View service logs: `docker-compose logs -f <service>`
4. Check Eureka dashboard: http://localhost:8761

## 🎉 You're Ready!

The system is fully integrated and ready to test. Use the simple scripts and follow the testing guide.

