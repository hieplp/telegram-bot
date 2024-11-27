```shell
run dev.hieplp.telegram.bot.yescoin.Application -conf ../yescoin-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/yescoin-bot:latest .
```

```
docker push hieplp/yescoin-bot:latest
````

```
docker run --rm -d --name yescoin-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/yescoin-bot:latest
```

```
docker run -d --name yescoin-bot -v ./config/yescoin-config.json:/opt/verticles/config.json -v ./logs/yescoin:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/yescoin-bot:latest 
```
