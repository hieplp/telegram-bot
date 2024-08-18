```shell
run dev.hieplp.telegram.bot.taman.verticle.MainVerticle -conf ../taman-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/taman-bot:latest .
```

```
docker push hieplp/taman-bot:latest
```

```
docker run --rm -d --name taman-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/taman-bot:latest
```

```
docker run -d --name taman-bot -v ./config/taman-config.json:/opt/verticles/config.json -v ./logs/taman:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/taman-bot:latest 
```
