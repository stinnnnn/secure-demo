# 1. 使用輕量級的 Java 17 執行環境
FROM eclipse-temurin:17-jdk-alpine

# 2. 設定容器內的工作目錄
WORKDIR /app

# 3. 複製編譯好的 jar 檔到容器內 (這一步需要先執行 mvn package)
# 我們假設編譯出來的檔案會叫 demo-0.0.1-SNAPSHOT.jar (預設名)
COPY target/*.jar app.jar

# 4. 宣告程式運作在 8080 port
EXPOSE 8080

# 5. 啟動指令
ENTRYPOINT ["java", "-jar", "app.jar"]