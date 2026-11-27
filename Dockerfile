# Etapa 1: compila a aplicacao e gera o .jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# baixa as dependencias primeiro para aproveitar o cache das camadas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# os testes ja sao executados no pipeline do GitHub Actions
RUN mvn -B -q package -DskipTests

# Etapa 2: imagem final, so com o Java para executar
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/monitoramento-maquinas.jar app.jar

# a Railway define a variavel PORT; localmente usa 8080
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
