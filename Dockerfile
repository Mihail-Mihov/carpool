FROM maven:3.9-eclipse-temurin-17
WORKDIR /app
# Не копираме JAR, а разчитаме на Mount в docker-compose
EXPOSE 8081
# Стартираме през Maven, за да може DevTools да следи промените
ENTRYPOINT ["mvn", "spring-boot:run", "-Dspring-boot.run.fork=false"]