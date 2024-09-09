FROM openjdk:21-slim

ENV VERTICLE_FILE build/libs/matchquest-service-1.0-all.jar

# Set the location of the verticles
ENV VERTICLE_HOME /opt/verticles

# Copy your fat jar to the container
COPY $VERTICLE_FILE $VERTICLE_HOME/

# Copy truststore
COPY src/main/resources/truststore.jks $VERTICLE_HOME/

WORKDIR $VERTICLE_HOME

ENTRYPOINT ["sh", "-c"]
CMD ["java -Djavax.net.ssl.trustStore=truststore.jks -Djavax.net.ssl.trustStorePassword=123456 -jar matchquest-service-1.0-all.jar -conf $CONFIG_FILE"]