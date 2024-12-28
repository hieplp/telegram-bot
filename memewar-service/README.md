```shell
run dev.hieplp.telegram.bot.memewar.Application -conf ../memewar-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/memewar-bot:latest .
```

```
docker push hieplp/memewar-bot:latest
````

```
docker run --rm -d --name memewar-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/memewar-bot:latest
```

```
docker run -d --name memewar-bot -v ./config/memewar-config.json:/opt/verticles/config.json -v ./logs/memewar:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/memewar-bot:latest 
```
