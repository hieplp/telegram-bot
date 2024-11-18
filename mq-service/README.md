```shell
run dev.hieplp.telegram.bot.mq.Application -conf ../mq-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/mq-bot:latest .
```

```
docker push hieplp/mq-bot:latest
````

```
docker run --rm -d --name mq-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mq-bot:latest
```

```
docker run -d --name mq-bot -v ./config/mq-config.json:/opt/verticles/config.json -v ./logs/mq:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/mq-bot:latest 
```
