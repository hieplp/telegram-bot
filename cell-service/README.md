```shell
run dev.hieplp.telegram.bot.cell.verticle.MainVerticle -conf ../cell-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/cell-bot:latest .
```

```
docker push hieplp/cell-bot:latest
```

```
docker run --rm -d --name cell-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cell-bot:latest
```

```shell
docker run --name telegram-bot -v ./configs/config-dev.json:/opt/verticles/config.json -v ./configs/logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cell-bot:latest 
```

```
docker run -d --name cell-bot -v ./config/cell-config.json:/opt/verticles/config.json -v ./logs/cell:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cell-bot:latest 
```
