```shell
run dev.hieplp.telegram.bot.arix.verticle.MainVerticle -conf ../arix-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/arix-bot:latest .
```

```
docker push hieplp/arix-bot:latest
```

```
docker run --rm -d --name arix-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/arix-bot:latest
```

```
docker run -d --name arix-bot -v ./config/arix-config.json:/opt/verticles/config.json -v ./logs/arix:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/arix-bot:latest 
```
