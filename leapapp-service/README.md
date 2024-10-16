```shell
run dev.hieplp.telegram.bot.leapapp.Application -conf ../leapapp-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/leapapp-bot:latest .
```

```
docker push hieplp/leapapp-bot:latest
````

```
docker run --rm -d --name leapapp-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/leapapp-bot:latest
```

```
docker run -d --name leapapp-bot -v ./config/leapapp-config.json:/opt/verticles/config.json -v ./logs/leapapp:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/leapapp-bot:latest 
```
