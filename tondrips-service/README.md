```shell
run dev.hieplp.telegram.bot.tondrips.verticle.MainVerticle -conf ../tondrips-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/tondrips-bot:latest .
```

```
docker push hieplp/tondrips-bot:latest
```

```
docker run --rm -d --name tondrips-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tondrips-bot:latest
```

```
docker run -d --name tondrips-bot -v ./config/tondrips-config.json:/opt/verticles/config.json -v ./logs/tondrips:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tondrips-bot:latest 
```
