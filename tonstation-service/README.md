```shell
run dev.hieplp.telegram.bot.tonstation.verticle.MainVerticle -conf ../tonstation-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/tonstation-bot:latest .
```

```
docker push hieplp/tonstation-bot:latest
```

```
docker run --rm -d --name tonstation-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tonstation-bot:latest
```

```
docker run -d --name tonstation-bot --network airdrop -v ./config/tonstation-config.json:/opt/verticles/config.json -v ./logs/tonstation:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tonstation-bot:latest 
```
