```shell
run dev.hieplp.telegram.bot.major.verticle.MainVerticle -conf ../major-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/major-bot:latest .
```

```
docker push hieplp/major-bot:latest
```

```
docker run --rm -d --name major-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/major-bot:latest
```

```
docker run -d --name major-bot -v ./config/major-config.json:/opt/verticles/config.json -v ./logs/major:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/major-bot:latest 
```
