# 1. Compile le front (le résultat va dans backend/src/main/resources/static)
FROM node:22-alpine AS front
WORKDIR /app
COPY . .
RUN cd frontend && npm ci && npm run build

# 2. Compile le back, qui embarque le front
FROM maven:3.9-eclipse-temurin-21 AS back
WORKDIR /app
COPY --from=front /app/backend .
RUN mvn -B -DskipTests package && java -Djarmode=tools -jar target/jpo.jar extract --destination site

# 3. Image finale : Java et l'application
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=back /app/site .
# Lancement à blanc : Java retient les classes utiles, ce qui accélère les vrais démarrages.
RUN java -XX:ArchiveClassesAtExit=jpo.jsa -Dspring.context.exit=onRefresh -jar jpo.jar && rm -rf data
# Réglages pour un serveur gratuit de 512 Mo.
CMD ["java", "-XX:SharedArchiveFile=jpo.jsa", "-Xmx200m", "-Xss512k", "-XX:MaxMetaspaceSize=140m", "-XX:ReservedCodeCacheSize=48m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "jpo.jar"]
