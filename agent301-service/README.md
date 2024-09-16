```shell
run dev.hieplp.telegram.bot.agent301.verticle.MainVerticle -conf ../agent301-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/agent301-bot:latest .
```

```
docker push hieplp/agent301-bot:latest
```

```
docker run --rm -d --name agent301-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/agent301-bot:latest
```

```
docker run -d --name agent301-bot --network airdrop -v ./config/agent301-config.json:/opt/verticles/config.json -v ./logs/agent301:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/agent301-bot:latest 
```
