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

    # Get query_id
    telegram = Telegram()
    # print("Phone number: ", phone_number, {
    #     "peer": bot_peer,
    #     "url": bot_url,
    #     "ref": bot_ref
    # })
    query_id = telegram.get_query_id(phone_number, {
        "peer": bot_peer,
        "url": bot_url,
        "ref": bot_ref,
        "host": host,
        "port": port,
        "username": username,
        "password": password
    })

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
    app.run(debug=True)
