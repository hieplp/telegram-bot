```shell
run dev.hieplp.telegram.bot.moonberg.verticle.MainVerticle -conf ../moonberg-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/moonberg-bot:latest .
```

```
docker push hieplp/moonberg-bot:latest
```

```
docker run --rm -d --name moonberg-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/moonberg-bot:latest
```

```
docker run -d --name moonberg-bot -v ./config/moonberg-config.json:/opt/verticles/config.json -v ./logs/moonberg:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/moonberg-bot:latest 
```
