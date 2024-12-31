```shell
run dev.hieplp.telegram.bot.uxuy.Application -conf ../uxuy-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/uxuy-bot:latest .
```

```
docker push hieplp/uxuy-bot:latest
````

```
docker run --rm -d --name uxuy-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/uxuy-bot:latest
```

```
docker run -d --name uxuy-bot -v ./config/uxuy-config.json:/opt/verticles/config.json -v ./logs/uxuy:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/uxuy-bot:latest 
```
