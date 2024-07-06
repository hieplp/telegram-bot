```shell
run dev.hieplp.telegram.bot.cexp.verticle.MainVerticle -conf ../cexp-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/cexp-bot:latest .
```

```
docker push hieplp/cexp-bot:latest
```

```
docker run --rm -d --name cexp-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cexp-bot:latest
```

```
docker run -d --name cexp-bot -v ./config/cexp-config.json:/opt/verticles/config.json -v ./logs/cexp:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cexp-bot:latest 
```
