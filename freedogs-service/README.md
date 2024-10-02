```shell
run dev.hieplp.telegram.bot.freedogs.verticle.MainVerticle -conf ../freedogs-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/freedogs-bot:latest .
```

```
docker push hieplp/freedogs-bot:latest
```

```
docker run --rm -d --name freedogs-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/freedogs-bot:latest
```

```
docker run -d --name freedogs-bot --network airdrop -v ./config/freedogs-config.json:/opt/verticles/config.json -v ./logs/freedogs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/freedogs-bot:latest 
```
