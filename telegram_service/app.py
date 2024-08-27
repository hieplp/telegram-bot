import asyncio

from flask import Flask

from core.telegram import Telegram

app = Flask(__name__)


@app.route('/')
def hello_world():  # put application's code here
    telegram = Telegram("+15169103538")
    query_id = asyncio.run(telegram.use_session())
    # query_id = telegram.use_session()
    print("Query ID: ", query_id)
    return 'Hello World!'


if __name__ == '__main__':
    app.run()
