```shell
run dev.hieplp.telegram.bot.cedex.verticle.MainVerticle -conf ../cedex-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/cedex-bot:latest .
```

```
docker push hieplp/cedex-bot:latest
```

```
docker run --rm -d --name cedex-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cedex-bot:latest
```

```
docker run -d --name cedex-bot -v ./config/cedex-config.json:/opt/verticles/config.json -v ./logs/cedex:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cedex-bot:latest 
```
