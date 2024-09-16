```shell
run dev.hieplp.telegram.bot.timefarm.verticle.MainVerticle -conf ../timefarm-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/timefarm-bot:latest .
```

```
docker push hieplp/timefarm-bot:latest
````

```
docker run --rm -d --name timefarm-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/timefarm-bot:latest
```

```
docker run -d --name timefarm-bot -p 15001:8080 -v ./config/timefarm-config.json:/opt/verticles/config.json -v ./logs/timefarm:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/timefarm-bot:latest 
````
