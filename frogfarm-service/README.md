```shell
run dev.hieplp.telegram.bot.frogfarm.Application -conf ../frogfarm-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/frogfarm-bot:latest .
```

```
docker push hieplp/frogfarm-bot:latest
````

```
docker run --rm -d --name frogfarm-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/frogfarm-bot:latest
```

```
docker run -d --name frogfarm-bot -v ./config/frogfarm-config.json:/opt/verticles/config.json -v ./logs/frogfarm:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/frogfarm-bot:latest 
```
