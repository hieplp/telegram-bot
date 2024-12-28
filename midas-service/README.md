```shell
run dev.hieplp.telegram.bot.midas.Application -conf ../midas-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/midas-bot:latest .
```

```
docker push hieplp/midas-bot:latest
````

```
docker run --rm -d --name midas-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/midas-bot:latest
```

```
docker run -d --name midas-bot -v ./config/midas-config.json:/opt/verticles/config.json -v ./logs/midas:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/midas-bot:latest 
```
