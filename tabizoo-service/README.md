```shell
run dev.hieplp.telegram.bot.tabizoo.verticle.MainVerticle -conf ../tabizoo-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/tabizoo-bot:latest .
```

```
docker push hieplp/tabizoo-bot:latest
```

```
docker run --rm -d --name tabizoo-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tabizoo-bot:latest
```

```
docker run -d --name tabizoo-bot -v ./config/tabizoo-config.json:/opt/verticles/config.json -v ./logs/tabizoo:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/tabizoo-bot:latest 
```
