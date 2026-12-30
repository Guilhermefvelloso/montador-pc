# O site inteiro em uma imagem: a tela vai dentro do Java. O banco fica fora e chega por variável de ambiente.

# 1. A tela
FROM node:24-alpine AS tela
WORKDIR /obra/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend .
RUN npm run build

# 2. O Java, com a tela dentro
FROM eclipse-temurin:21-jdk-alpine AS java
WORKDIR /obra
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
COPY --from=tela /obra/src/main/resources/static src/main/resources/static
RUN sh mvnw -B -ntp -q package -Dmaven.test.skip=true \
    && java -Djarmode=tools -jar target/montador-pc.jar extract --destination site

# 3. Só o que precisa para rodar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /site
COPY --from=java /obra/site/lib lib
COPY --from=java /obra/site/montador-pc.jar .
# Liga uma vez com o banco em memória e guarda as classes já lidas, para o site acordar mais rápido
RUN java -XX:ArchiveClassesAtExit=site.jsa -Dspring.context.exit=onRefresh -jar montador-pc.jar
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=postgres,publicado PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-XX:SharedArchiveFile=site.jsa", "-XX:TieredStopAtLevel=1", "-XX:+UseSerialGC", "-jar", "montador-pc.jar"]
