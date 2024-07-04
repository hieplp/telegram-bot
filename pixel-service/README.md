```shell
run dev.hieplp.telegram.bot.pixel.verticle.MainVerticle -conf ../pixel-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/pixel-bot:latest .
```

```
docker push hieplp/pixel-bot:latest
```

```
docker run --rm -d --name pixel-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pixel-bot:latest
```

```
docker run -d --name pixel-bot -v ./config/pixel-config.json:/opt/verticles/config.json -v ./logs/pixel:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pixel-bot:latest 
```
