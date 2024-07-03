```shell
run dev.hieplp.telegram.bot.bump.verticle.MainVerticle -conf ../bump-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/bump-bot:latest .
```

```
docker push hieplp/bump-bot:latest
```

```shell
docker run --name telegram-bot -v ./configs/config-dev.json:/opt/verticles/config.json -v ./configs/logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/bump-bot:latest 
```

```
docker run -d --name bump-bot -v ./config/bump-config.json:/opt/verticles/config.json -v ./logs/bump:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/bump-bot:latest 
```
