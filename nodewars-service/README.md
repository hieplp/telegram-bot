```shell
run dev.hieplp.telegram.bot.nodewars.Application -conf ../nodewars-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/nodewars-bot:latest .
```

```
docker push hieplp/nodewars-bot:latest
````

```
docker run --rm -d --name nodewars-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/nodewars-bot:latest
```

```
docker run -d --name nodewars-bot -v ./config/nodewars-config.json:/opt/verticles/config.json -v ./logs/nodewars:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/nodewars-bot:latest 
```
