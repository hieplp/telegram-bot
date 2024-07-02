docker build -t hieplp/telegram-bot:latest .
docker push  hieplp/telegram-bot:latest
docker run --rm -d --name telegram-bot -v .\src\main\resources\config.json:/opt/verticles/config.json -e CONFIG_FILE=config.json hieplp/telegram-bot:latest
#docker run --rm -d --name telegram-bot -v .\config.json:/opt/verticles/config.json -e CONFIG_FILE=config.json hieplp/telegram-bot:latest
docker run --rm -d --name telegram-bot -v .\resources\config.json:/opt/verticles/config.json -v .\logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/telegram-bot:latest
docker run --rm -d --name telegram-bot -v ./config/config.json:/opt/verticles/config.json -v ./logs:/opt/verticles/logs -e CONFIG_FILE=config.json hieplp/telegram-bot:latest
