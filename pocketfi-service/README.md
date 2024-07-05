```shell
run dev.hieplp.telegram.bot.pocketfi.verticle.MainVerticle -conf ../pocketfi-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/pocketfi-bot:latest .
```

```
docker push hieplp/pocketfi-bot:latest
```

```
docker run --rm -d --name pocketfi-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pocketfi-bot:latest
```

```
docker run -d --name pocketfi-bot -v ./config/pocketfi-config.json:/opt/verticles/config.json -v ./logs/pocketfi:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pocketfi-bot:latest 
```
