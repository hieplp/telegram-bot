```shell
run dev.hieplp.telegram.bot.mozo.verticle.MainVerticle -conf ../mozo-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/mozo-bot:latest .
```

```
docker push hieplp/mozo-bot:latest
```

```
docker run --rm -d --name mozo-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mozo-bot:latest
```

```
docker run -d --name mozo-bot -v ./config/mozo-config.json:/opt/verticles/config.json -v ./logs/mozo:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mozo-bot:latest 
```
