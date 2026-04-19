FROM gradle:8.5-jdk17 AS tests
WORKDIR /app
COPY . .
RUN gradle test --no-daemon

FROM eclipse-temurin:17 AS game
RUN apt-get update && apt-get install -y \
    xvfb \
    mesa-utils \
    libgl1 \
    libglu1-mesa
WORKDIR /app
COPY . .
CMD ["xvfb-run", "-a", "java", "-jar", "desktop.jar"]
