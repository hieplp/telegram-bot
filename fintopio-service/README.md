```shell
run dev.hieplp.telegram.bot.fintopio.verticle.MainVerticle -conf ../fintopio-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/fintopio-bot:latest .
```

```
docker push hieplp/fintopio-bot:latest
```

```
docker run --rm -d --name fintopio-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/fintopio-bot:latest
```

```
docker run -d --name fintopio-bot -v ./config/fintopio-config.json:/opt/verticles/config.json -v ./logs/fintopio:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/fintopio-bot:latest 
```
