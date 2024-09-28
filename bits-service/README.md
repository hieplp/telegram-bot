```shell
run dev.hieplp.telegram.bot.bits.verticle.MainVerticle -conf ../bits-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/bits-bot:latest .
```

```
docker push hieplp/bits-bot:latest
```

```
docker run --rm -d --name bits-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/bits-bot:latest
```

```
docker run -d --name bits-bot --network airdrop -v ./config/bits-config.json:/opt/verticles/config.json -v ./logs/bits:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/bits-bot:latest 
```
