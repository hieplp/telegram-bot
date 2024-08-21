```shell
run dev.hieplp.telegram.bot.cyberfinance.verticle.MainVerticle -conf ../cyberfinance-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/cyberfinance-bot:latest .
```

```
docker push hieplp/cyberfinance-bot:latest
```

```
docker run --rm -d --name cyberfinance-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cyberfinance-bot:latest
```

```
docker run -d --name cyberfinance-bot -v ./config/cyberfinance-config.json:/opt/verticles/config.json -v ./logs/cyberfinance:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/cyberfinance-bot:latest 
```
