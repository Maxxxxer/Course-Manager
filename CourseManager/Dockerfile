# Build: docker build -t course-scheduling-helper .
# Run: docker run -p 8080:8080 course-scheduling-helper

FROM maven:3.9.6-eclipse-temurin-11 AS build
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests clean package

FROM tomcat:9.0-jdk11-temurin
LABEL maintainer="Course Scheduling Helper"
ENV CATALINA_OPTS="-Xms256m -Xmx512m"
WORKDIR /usr/local/tomcat
RUN rm -rf webapps/*
COPY --from=build /app/target/ROOT.war webapps/ROOT.war
RUN mkdir -p logs && \
    chown -R 1000:1000 webapps conf temp logs && \
    chmod -R g+w webapps conf temp logs
VOLUME ["/data"]
EXPOSE 8080
CMD ["catalina.sh", "run"]
