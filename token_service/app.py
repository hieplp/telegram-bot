import asyncio

from flask import Flask, request, jsonify

from bot import Telegram

app = Flask(__name__)


@app.route('/submit', methods=['POST'])
def submit():
    data = request.get_json()
    phone_number = data.get('phoneNumber')

    bot = data.get('bot')

    if not bot or not phone_number:
        return jsonify({'error': 'Missing bot or phoneNumber'}), 400

    telegram = Telegram()
    query_id = telegram.get_query_id(phone_number, bot)

    if not query_id or not query_id:
        return jsonify({'error': 'Invalid bot or phoneNumber'}), 400

    return jsonify({'queryId': query_id}), 200


@app.route("/telegram-data", methods=["POST"])
def get_telegram_data():
    data = request.get_json()

    # Get phone number
    phone_number = data.get("phone")

    # Get bot data
    bot_peer = data.get("botPeer")
    bot_url = data.get("botUrl")
    bot_ref = data.get("botRef")

    # Proxy
    host = data.get("proxyHost")
    port = data.get("proxyPort")
    username = data.get("proxyUser")
    password = data.get("proxyPassword")

    # QueryId Type
    query_id_type = data.get("queryIdType")

    # Get query_id
    telegram = Telegram()
    query_id = telegram.get_query_id(phone_number, {
        "peer": bot_peer,
        "url": bot_url,
        "ref": bot_ref,
        "host": host,
        "port": port,
        "username": username,
        "password": password
    })

    # query_id = "query_id=AAFbPCM0AwAAAFs8IzQvrnxm&user=%7B%22id%22%3A7317175387%2C%22first_name%22%3A%22Augustus%20Ahaus%22%2C%22last_name%22%3A%22%22%2C%22language_code%22%3A%22lt%22%2C%22allows_write_to_pm%22%3Atrue%7D&auth_date=1722866494&hash=0d0b53e6caf5713b7d0d32d58e181577b5f02ba654f5578d7b57f5b59dcbedfc"

    # Remove "query_id=..." from query_id , only keep "user=..."
    if query_id_type == "USER":
        query_id = query_id.split('&', 1)[1]

    # Check if query_id is False or None
    if query_id is False or query_id is None:
        print("Invalid phone number or bot", phone_number)
        return jsonify({
            "status": 400,
            "message": "Invalid phone number or bot"
        }), 200

    print("Query ID: ", query_id, phone_number)

    return jsonify({
        "status": 200,
        "queryId": query_id,
    }), 200


if __name__ == '__main__':
    tel = Telegram()
    bot = {
        "peer": "TimeFarmCryptoBot",
        "url": "https://tg-tap-miniapp.laborx.io/",
        "ref": "start=inviteCode_52dfb571b1f4",
        "host": "188.215.5.27",
        "port": "5057",
        "username": "gsbgkybn",
        "password": "m4z7ghpre4qe"
    }
    # asyncio.run(tel.convert_tdata_to_session("19569467222", bot, "mq"))
    asyncio.run(tel.get_t_data("19569467222", bot))
    # app.run(debug=True)
