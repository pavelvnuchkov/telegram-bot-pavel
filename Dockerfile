FROM eclipse-temurin:17-jre-alpine
EXPOSE 8080
ADD target/Telegram-Bot-0.0.1-SNAPSHOT.jar telegram-bot.jar
ENTRYPOINT ["java","-jar","/telegram-bot.jar"]