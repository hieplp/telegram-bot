import json
from email.utils import unquote

from telethon import TelegramClient
from telethon.errors import SessionPasswordNeededError
from telethon.tl.functions.messages import RequestWebViewRequest


class Telegram:

    #
    def __init__(self, phone):
        self.phone = phone
        self.session_folder = f"sessions/{phone}"
        self.devices = "devices.txt"
        self.peer = "Tomarket_ai_bot"

    #
    async def use_session(self, ):
        print(f"Using session for {self.phone}")
        config = json.loads(open(f"{self.session_folder}/{self.phone}.json").read())
        print(config)

        #
        client = TelegramClient(
            session=f"{self.session_folder}/{self.phone}",
            api_id=config["app_id"],
            api_hash=config["app_hash"],
            device_model=config["device"],
            app_version=config["app_version"],
            lang_code=config["lang_code"],
            system_lang_code=config["system_lang_code"],
        )

        #
        try:
            await client.connect()

            #
            if not await client.is_user_authorized():
                print("User not authorized")
                # client.disconnect()
                # return False
                try:
                    await client.send_code_request(phone=self.phone)
                    code = input(f"input login code : ")
                    await client.sign_in(phone=self.phone, code=code)
                except SessionPasswordNeededError:
                    pw2fa = input(f"input password 2fa : ")
                    await client.sign_in(phone=self.phone, password=pw2fa)

            #
            web = await client(RequestWebViewRequest(
                peer=self.peer,
                bot=self.peer,
                platform="Android",
                url="https://mini-app.tomarket.ai/",
                from_bot_menu=False,
            ))
            tg_data = web.url.split("#tgWebAppData=")[1].split("&tgWebAppVersion=")[0]

            #
            if client.is_connected():
                client.disconnect()

            return unquote(tg_data)
        except Exception as e:
            print(e)
            return False
