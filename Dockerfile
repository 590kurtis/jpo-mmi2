# 1. Compile le front (le résultat va dans backend/src/main/resources/static)
FROM node:22-alpine AS front
WORKDIR /app
COPY . .
RUN cd frontend && npm ci && npm run build

# 2. Compile le back, qui embarque le front
FROM maven:3.9-eclipse-temurin-21 AS back
WORKDIR /app
COPY --from=front /app/backend .
RUN mvn -B -DskipTests package

# 3. Image finale : Java et un seul fichier
FROM eclipse-temurin:21-jre
COPY --from=back /app/target/jpo.jar /jpo.jar
CMD ["java", "-jar", "/jpo.jar"]
