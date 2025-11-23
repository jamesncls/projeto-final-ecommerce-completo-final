FROM maven:3.9.4-eclipse-temurin-21 as builder
WORKDIR /workspace
# Copy aggregator pom and all module folders so multi-module builds (-am) work inside the builder
COPY pom.xml ./
COPY auth-service ./auth-service
COPY gateway-service ./gateway-service
COPY discovery-service ./discovery-service
COPY product-service ./product-service
COPY cart-service ./cart-service
COPY order-service ./order-service
RUN mvn -f pom.xml -pl gateway-service -am -B -DskipTests package

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /workspace/gateway-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]