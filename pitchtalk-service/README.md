```shell
run dev.hieplp.telegram.bot.pitchtalk.Application -conf ../pitchtalk-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/pitchtalk-bot:latest .
```

```
docker push hieplp/pitchtalk-bot:latest
````

```
docker run --rm -d --name pitchtalk-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pitchtalk-bot:latest
```

```
docker run -d --name pitchtalk-bot -v ./config/pitchtalk-config.json:/opt/verticles/config.json -v ./logs/pitchtalk:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/pitchtalk-bot:latest 
```
