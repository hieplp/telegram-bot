```shell
run dev.hieplp.telegram.bot.ageofmars.verticle.MainVerticle -conf ../ageofmars-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/ageofmars-bot:latest .
```

```
docker push hieplp/ageofmars-bot:latest
```

```
docker run --rm -d --name ageofmars-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/ageofmars-bot:latest
```

```
docker run -d --name ageofmars-bot -v ./config/ageofmars-config.json:/opt/verticles/config.json -v ./logs/ageofmars:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/ageofmars-bot:latest 
```
