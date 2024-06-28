./gradlew clean
./gradlew shadowJar
#java -jar  build/libs/gateway-services-1.0.jar -conf ./build/resources/main/config.json
java -jar build/libs/bot-service-1.0-SNAPSHOT-all.jar -conf build/resources/main/config.json
