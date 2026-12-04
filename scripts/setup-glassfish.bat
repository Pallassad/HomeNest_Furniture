@echo off
REM ---------------------------- MAIN ----------------------------
REM  Filename		:	setup-glassfish.bat
REM  Purpose			:	Tao ket noi SQL Server cho GlassFish 7
REM						(Windows), chay 1 lan tren moi may
REM  Create date		:	02/12/2026
REM  Author			:	Nhom 6
REM  Version			:	1.1
REM  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
REM
REM  KHONG ghi mat khau vao file nay. Hai cach dung:
REM    1) Double-click file -> script hoi mat khau (an ky tu go)
REM    2) set DB_PASS=... roi chay scripts\setup-glassfish.bat
REM  Bien moi truong tuy chon: GLASSFISH_HOME, DB_HOST, DB_PORT,
REM  DB_USER (mac dinh C:\glassfish7, localhost, 1433, sa)
REM ---------------------------------------------------------------
chcp 65001 >nul
setlocal

if not defined GLASSFISH_HOME set "GLASSFISH_HOME=C:\glassfish7"
if not defined DB_HOST set "DB_HOST=localhost"
if not defined DB_PORT set "DB_PORT=1433"
if not defined DB_USER set "DB_USER=sa"

REM Chua co DB_PASS -> hoi bang PowerShell de khong hien mat khau
if not defined DB_PASS (
	for /f "usebackq delims=" %%P in (`powershell -NoProfile -Command ^
		"$s = Read-Host 'Mat khau SQL Server cho %DB_USER%' -AsSecureString;" ^
		"[Runtime.InteropServices.Marshal]::PtrToStringAuto(" ^
		"[Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))"`) ^
	do set "DB_PASS=%%P"
)
if not defined DB_PASS (
	echo Loi: chua nhap mat khau CSDL.
	pause
	exit /b 1
)

REM asadmin dung dau ':' ngan cach property -> escape thanh '\:'
set "DB_PASS=%DB_PASS::=\:%"
set "PROPS=serverName=%DB_HOST%:portNumber=%DB_PORT%"
set "PROPS=%PROPS%:databaseName=FurnitureShop:user=%DB_USER%"
set "PROPS=%PROPS%:password=%DB_PASS%:trustServerCertificate=true"

set "ASADMIN=%GLASSFISH_HOME%\bin\asadmin.bat"

echo [1/4] Khoi dong GlassFish...
call "%ASADMIN%" start-domain domain1

echo [2/4] Tao connection pool FurnitureShopPool...
REM trustServerCertificate=true: driver mssql-jdbc ban moi mac dinh
REM bat SSL, may ca nhan khong co chung chi -> loi
call "%ASADMIN%" create-jdbc-connection-pool ^
	--datasourceclassname com.microsoft.sqlserver.jdbc.SQLServerDataSource ^
	--restype javax.sql.DataSource ^
	--property "%PROPS%" ^
	FurnitureShopPool
set "DB_PASS="
set "PROPS="

echo [3/4] Tao JDBC resource jdbc/FurnitureShop...
call "%ASADMIN%" create-jdbc-resource --connectionpoolid ^
	FurnitureShopPool jdbc/FurnitureShop

echo [4/4] Kiem tra ket noi...
call "%ASADMIN%" ping-connection-pool FurnitureShopPool

echo.
echo Neu dong cuoi la "Command ping-connection-pool executed
echo successfully" thi da xong.
endlocal
pause
