#!/usr/bin/env bash
#---------------------------- MAIN ----------------------------#
#  Filename		:	setup-glassfish.sh
#  Purpose			:	Tao ket noi SQL Server cho GlassFish 7
#						(macOS / Linux), chay 1 lan tren moi may
#  Create date		:	02/12/2026
#  Author			:	Nhom 6
#  Version			:	1.1
#  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6
#
#  Cach dung (KHONG ghi mat khau vao file nay):
#    bash scripts/setup-glassfish.sh          -> script hoi mat khau
#    DB_PASS='...' bash scripts/setup-glassfish.sh
#  Bien moi truong tuy chon: GLASSFISH_HOME, DB_HOST, DB_PORT, DB_USER
set -e

GLASSFISH_HOME="${GLASSFISH_HOME:-$HOME/glassfish7}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-1433}"
DB_USER="${DB_USER:-sa}"

# Lay mat khau tu bien moi truong; neu chua co thi hoi (an ky tu go)
if [ -z "$DB_PASS" ]; then
	read -r -s -p "Mat khau SQL Server cho '$DB_USER': " DB_PASS || true
	echo
fi
if [ -z "$DB_PASS" ]; then
	echo "Loi: chua nhap mat khau CSDL." >&2
	exit 1
fi

# asadmin dung dau ':' de ngan cach property -> phai escape thanh '\:'
DB_PASS_ESC="${DB_PASS//:/\\:}"

ASADMIN="$GLASSFISH_HOME/bin/asadmin"

"$ASADMIN" start-domain domain1 || true

# trustServerCertificate=true: driver mssql-jdbc ban moi mac dinh bat SSL
PROPS="serverName=$DB_HOST:portNumber=$DB_PORT"
PROPS="$PROPS:databaseName=FurnitureShop:user=$DB_USER"
PROPS="$PROPS:password=$DB_PASS_ESC:trustServerCertificate=true"

"$ASADMIN" create-jdbc-connection-pool \
	--datasourceclassname com.microsoft.sqlserver.jdbc.SQLServerDataSource \
	--restype javax.sql.DataSource \
	--property "$PROPS" \
	FurnitureShopPool

unset DB_PASS DB_PASS_ESC PROPS

"$ASADMIN" create-jdbc-resource --connectionpoolid FurnitureShopPool \
	jdbc/FurnitureShop
"$ASADMIN" ping-connection-pool FurnitureShopPool
