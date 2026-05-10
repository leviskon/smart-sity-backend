FROM adoptopenjdk/openjdk11:jre-11.0.6_10-alpine

# The application's jar file
ARG JAR_FILE=file_storage/build/libs/filestorage-1.0.0.jar
ARG JAVA_OPTS="-Xmx1024m -Xms1024m"
# Add the application's jar to the container
ADD ${JAR_FILE} /app.jar

# HTTP port
EXPOSE 8008
EXPOSE 6556
EXPOSE 5005

ENTRYPOINT exec java $JAVA_OPTS -jar /app.jar