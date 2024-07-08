```shell
run dev.hieplp.telegram.bot.onus.verticle.MainVerticle -conf ../onus-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/onus-bot:latest .
```

```
docker push hieplp/onus-bot:latest
```

```
docker run --rm -d --name onus-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/onus-bot:latest
```

```
docker run -d --name onus-bot -v ./config/onus-config.json:/opt/verticles/config.json -v ./logs/onus:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/onus-bot:latest 
```
