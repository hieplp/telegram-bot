```shell
run dev.hieplp.telegram.bot.cryptorank.verticle.MainVerticle -conf ../cryptorank-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/cryptorank-bot:latest .
```

```
docker push hieplp/cryptorank-bot:latest
```

```
docker run --rm -d --name cryptorank-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cryptorank-bot:latest
```

```
docker run -d --name cryptorank-bot --network airdrop -v ./config/cryptorank-config.json:/opt/verticles/config.json -v ./logs/cryptorank:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cryptorank-bot:latest 
```
