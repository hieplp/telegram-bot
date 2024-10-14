```shell
run dev.hieplp.telegram.bot.etherdrop.verticle.MainVerticle -conf ../etherdrop-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/etherdrop-bot:latest .
```

```
docker push hieplp/etherdrop-bot:latest
```

```
docker run --rm -d --name etherdrop-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/etherdrop-bot:latest
```

```
docker run -d --name etherdrop-bot --network airdrop -v ./config/etherdrop-config.json:/opt/verticles/config.json -v ./logs/etherdrop:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/etherdrop-bot:latest 
```
