```shell
run dev.hieplp.telegram.bot.kolo.verticle.MainVerticle -conf ../kolo-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/kolo-bot:latest .
```

```
docker push hieplp/kolo-bot:latest
````

```
docker run --rm -d --name kolo-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/kolo-bot:latest
```

```
docker run -d --name kolo-bot -v ./config/kolo-config.json:/opt/verticles/config.json -v ./logs/kolo:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/kolo-bot:latest 
```
