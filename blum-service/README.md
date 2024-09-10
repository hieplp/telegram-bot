```shell
run dev.hieplp.telegram.bot.blum.verticle.MainVerticle -conf ../blum-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/blum-bot:latest .
```

```
`docker push hieplp/blum-bot:latest
````

```
docker run --rm -d --name blum-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/blum-bot:latest
```

```
docker run -d --name blum-bot -v ./config/blum-config.json:/opt/verticles/config.json -v ./logs/blum:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/blum-bot:latest 
```
