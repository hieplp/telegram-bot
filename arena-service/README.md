```shell
run dev.hieplp.telegram.bot.arena.verticle.MainVerticle -conf ../arena-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/arena-bot:latest .
```

```
docker push hieplp/arena-bot:latest
```

```shell
docker run --name telegram-bot -v ./configs/config-dev.json:/opt/verticles/config.json -v ./configs/logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/arena-bot:latest 
```

```
docker run -d --name arena-bot -v ./config/arena-config.json:/opt/verticles/config.json -v ./logs/arena:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/arena-bot:latest 
```
