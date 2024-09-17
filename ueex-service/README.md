```shell
run dev.hieplp.telegram.bot.ueex.verticle.MainVerticle -conf ../ueex-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/ueex-bot:latest .
```

```
docker push hieplp/ueex-bot:latest
```

```
docker run --rm -d --name ueex-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/ueex-bot:latest
```

```
docker run -d --name ueex-bot --network airdrop -v ./config/ueex-config.json:/opt/verticles/config.json -v ./logs/ueex:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/ueex-bot:latest 
docker run -d --name ueex-bot --network airdrop -v $pwd/ueex-config.json:/opt/verticles/config.json -e CONFIG_FILE=config.json hieplp/ueex-bot:latest 
```
