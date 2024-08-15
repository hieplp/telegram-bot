```shell
run dev.hieplp.telegram.bot.banana.verticle.MainVerticle -conf ../banana-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/banana-bot:latest .
```

```
docker push hieplp/banana-bot:latest
```

```
docker run --rm -d --name banana-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/banana-bot:latest
```

```
docker run -d --name banana-bot -v ./config/banana-config.json:/opt/verticles/config.json -v ./logs/banana:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/banana-bot:latest 
```
