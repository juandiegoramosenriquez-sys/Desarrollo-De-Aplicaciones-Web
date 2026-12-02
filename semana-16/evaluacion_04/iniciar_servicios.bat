@echo off
set JTMP=-Djdk.net.unixdomain.tmpdir=C:/Users/Public/jtmp
if not exist C:\Users\Public\jtmp mkdir C:\Users\Public\jtmp
start "eureka-server" cmd /k "cd eureka-server && mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments=%JTMP%"
timeout /t 20
start "socio-service" cmd /k "cd socio-service && mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments=%JTMP%"
start "plan-service" cmd /k "cd plan-service && mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments=%JTMP%"
start "membresia-service" cmd /k "cd membresia-service && mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments=%JTMP%"
timeout /t 25
start "api-gateway" cmd /k "cd api-gateway && mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments=%JTMP%"
