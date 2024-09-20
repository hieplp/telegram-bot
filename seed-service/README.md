```shell
run dev.hieplp.telegram.bot.seed.verticle.MainVerticle -conf ../seed-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/seed-bot:latest .
```

```
docker push hieplp/seed-bot:latest
```

```
docker run --rm -d --name seed-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/seed-bot:latest
```

```
docker run -d --name seed-bot --network airdrop -v ./config/seed-config.json:/opt/verticles/config.json -v ./logs/seed:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/seed-bot:latest 
docker run -d --name seed-bot --network airdrop -v $pwd/seed-config.json:/opt/verticles/config.json -e CONFIG_FILE=config.json hieplp/seed-bot:latest 
```
