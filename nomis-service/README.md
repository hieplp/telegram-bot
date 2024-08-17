```shell
run dev.hieplp.telegram.bot.nomis.verticle.MainVerticle -conf ../nomis-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/nomis-bot:latest .
```

```
docker push hieplp/nomis-bot:latest
```

```
docker run --rm -d --name nomis-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/nomis-bot:latest
```

```
docker run -d --name nomis-bot -v ./config/nomis-config.json:/opt/verticles/config.json -v ./logs/nomis:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/nomis-bot:latest 
```
