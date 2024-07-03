```shell
run dev.hieplp.telegram.bot.gamee.verticle.MainVerticle -conf ../gamee-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/gamee-bot:latest .
```

```
docker push hieplp/gamee-bot:latest
```

```
docker run --rm -d --name gamee-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/gamee-bot:latest
```

```shell
docker run --name telegram-bot -v ./configs/config-dev.json:/opt/verticles/config.json -v ./configs/logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/gamee-bot:latest 
```

```
docker run -d --name gamee-bot -v ./config/gamee-config.json:/opt/verticles/config.json -v ./logs/gamee:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/gamee-bot:latest 
```
