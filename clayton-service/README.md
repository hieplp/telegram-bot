```shell
run dev.hieplp.telegram.bot.clayton.verticle.MainVerticle -conf ../clayton-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/clayton-bot:latest .
```

```
docker push hieplp/clayton-bot:latest
```

```
docker run --rm -d --name clayton-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/clayton-bot:latest
```

```
docker run -d --name clayton-bot --network airdrop -v ./config/clayton-config.json:/opt/verticles/config.json -v ./logs/clayton:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/clayton-bot:latest 
```
