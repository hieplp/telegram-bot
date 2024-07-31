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


if __name__ == '__main__':
    app.run(debug=True)
