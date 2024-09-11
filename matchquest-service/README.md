```shell
#run dev.hieplp.telegram.bot.mq.verticle.MainVerticle -conf ../matchquest-service/src/main/resources/config.json
run dev.hieplp.telegram.bot.mq.verticle.MainVerticle -conf ../matchquest-service/src/main/resources/config.json -Djavax.net.ssl.trustStore=/home/hieplp/Projects/airdrop/telegram-bot/matchquest-service/src/main/resources/truststore.jks -Djavax.net.ssl.trustStorePassword=123456
```

#### Docker

```
docker build -t hieplp/mq-bot:latest .
```

```
docker push hieplp/mq-bot:latest
````

```
docker run --rm -d --name telegram-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/telegram-bot:latest
```

```shell
docker run --name telegram-bot -v ./configs/config-dev.json:/opt/verticles/config.json -v ./configs/logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mq-bot:latest 
```

```
docker run -d --name mq-bot -v ./config/mq-config.json:/opt/verticles/config.json -v ./logs/mq:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mq-bot:latest 
```

docker run -d --name mq-bot -v ./resources/config.json:/opt/verticles/config.json -v ./logs/mq:/opt/verticles/logs -e
CONFIG_FILE=config.json hieplp/mq-bot:latest 
