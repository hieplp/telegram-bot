FROM openjdk:21-slim

ENV VERTICLE_FILE build/libs/cyberfinance-service-1.0-all.jar

# Set the location of the verticles
ENV VERTICLE_HOME /opt/verticles

# Copy your fat jar to the container
COPY $VERTICLE_FILE $VERTICLE_HOME/

WORKDIR $VERTICLE_HOME

ENTRYPOINT ["sh", "-c"]
CMD ["java -jar cyberfinance-service-1.0-all.jar -conf $CONFIG_FILE"]