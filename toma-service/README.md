```shell
run dev.hieplp.telegram.bot.toma.verticle.MainVerticle -conf ../toma-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/toma-bot:latest .
```

```
docker push hieplp/toma-bot:latest
````

```
docker run --rm -d --name toma-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/toma-bot:latest
```

```
docker run -d --name toma-bot -v ./config/toma-config.json:/opt/verticles/config.json -v ./logs/toma:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/toma-bot:latest 
```
