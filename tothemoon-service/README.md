```shell
run dev.hieplp.telegram.bot.tothemoon.verticle.MainVerticle -conf ../tothemoon-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/tothemoon-bot:latest .
```

```
docker push hieplp/tothemoon-bot:latest
```

```
docker run --rm -d --name tothemoon-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tothemoon-bot:latest
```

```
docker run -d --name tothemoon-bot -v ./config/tothemoon-config.json:/opt/verticles/config.json -v ./logs/tothemoon:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tothemoon-bot:latest 
```
