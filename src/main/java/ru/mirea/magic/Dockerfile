FROM openjdk:17-jdk-slim

RUN apt-get update && apt-get install -y maven
WORKDIR /app
COPY . .
RUN mvn clean compile
RUN mkdir -p /app/files
CMD ["mvn", "exec:java", "-Dexec.mainClass=ru.mirea.magic.MagicLauncher"]