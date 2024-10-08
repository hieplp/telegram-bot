```shell
run dev.hieplp.telegram.bot.notpixel.verticle.MainVerticle -conf ../notpixel-service/src/main/resources/config.json
```

#### Docker

```
docker build -t hieplp/notpixel-bot:latest .
```

```
docker push hieplp/notpixel-bot:latest
```

```
docker run --rm -d --name notpixel-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/notpixel-bot:latest
```

```
docker run -d --name notpixel-bot --network airdrop -v ./config/notpixel-config.json:/opt/verticles/config.json -v ./logs/notpixel:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/notpixel-bot:latest 
```
