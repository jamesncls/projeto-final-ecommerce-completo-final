FROM maven:3.9.4-eclipse-temurin-21 as builder
WORKDIR /workspace

# Copy aggregator pom and modules so multi-module build (-am) works
COPY pom.xml ./
COPY auth-service ./auth-service
COPY gateway-service ./gateway-service
COPY discovery-service ./discovery-service
COPY product-service ./product-service
COPY cart-service ./cart-service
COPY order-service ./order-service

RUN mvn -f pom.xml -pl discovery-service -am -B -DskipTests package

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /workspace/discovery-service/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java","-jar","/app/app.jar"]
