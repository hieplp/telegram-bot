```shell
run dev.hieplp.telegram.bot.graphdex.verticle.MainVerticle -conf ../graphdex-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/graphdex-bot:latest .
```

```
docker push hieplp/graphdex-bot:latest
```

```
docker run --rm -d --name graphdex-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/graphdex-bot:latest
```

```
docker run -d --name graphdex-bot --network airdrop -v ./config/graphdex-config.json:/opt/verticles/config.json -v ./logs/graphdex:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/graphdex-bot:latest 
```
