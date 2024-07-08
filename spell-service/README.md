```shell
run dev.hieplp.telegram.bot.spell.verticle.MainVerticle -conf ../spell-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/spell-bot:latest .
```

```
docker push hieplp/spell-bot:latest
```

```
docker run --rm -d --name spell-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/spell-bot:latest
```

```
docker run -d --name spell-bot -v ./config/spell-config.json:/opt/verticles/config.json -v ./logs/spell:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/spell-bot:latest 
```
