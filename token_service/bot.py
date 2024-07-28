import datetime
import os.path
import random
from urllib.parse import unquote

import requests
from colorama import Fore, Style
from telethon.errors import SessionPasswordNeededError
from telethon.sync import TelegramClient
from telethon.tl.functions.messages import RequestWebViewRequest

hitam = Fore.LIGHTBLACK_EX
hijau = Fore.LIGHTGREEN_EX
merah = Fore.LIGHTRED_EX
kuning = Fore.LIGHTYELLOW_EX
biru = Fore.LIGHTBLUE_EX
putih = Fore.LIGHTWHITE_EX
reset = Style.RESET_ALL


class Telegram:
    def __init__(self):
        self.session_folder = "session"
        self.devices = "devices.txt"
        self.peer = "TimeFarmCryptoBot"

    @staticmethod
    def log(self, msg):
        now = datetime.now().isoformat(" ").split(".")[0]
        print(f"{hitam}[{now}] {reset}{msg}")

    def telegram(self, phone, return_data):
        app_version = "5.1.7 x64"
        if not os.path.exists("devices.txt"):
            content = requests.get(
                "https://gist.githubusercontent.com/akasakaid/433880f5d5009444c0100a326563614f/raw/83175f60797e9c7696ed50c651cb6c0286a20177/devices.txt"
            )
            open("devices.txt", "w").write(content.text)
        device = random.choice(open("devices.txt").read().splitlines())
        if not os.path.exists(self.session_folder):
            os.makedirs(self.session_folder)

        client = TelegramClient(
            f"{self.session_folder}/{phone}",
            api_id=2040,
            api_hash="b18441a1ff607e10a989891a5462e627",
            device_model=device,
            app_version=app_version,
            system_version="Windows 10",
            lang_code="us",
            system_lang_code="en-US",
            # proxy=(socks.HTTP, 'ip', 8080, "log", "pass")
        )
        try:
            client.connect()
            if not client.is_user_authorized():
                try:
                    client.send_code_request(phone=phone)
                    code = input(f"    {reset}input login code : ")
                    client.sign_in(phone=phone, code=code)
                except SessionPasswordNeededError:
                    pw2fa = input(f"    {reset}input password 2fa : ")
                    client.sign_in(phone=phone, password=pw2fa)

            if return_data is False:
                me = client.get_me()
                first_name = me.first_name
                print(f"    {hijau}login as {putih}{first_name}")
                if client.is_connected():
                    client.disconnect()
                    return True

            tgdata = (
                client(
                    RequestWebViewRequest(
                        peer=self.peer,
                        bot=self.peer,
                        platform="Android",
                        url="https://tg-tap-miniapp.laborx.io/",
                        from_bot_menu=False,
                        start_param="start=1oGMVCPny69ZflfYl"
                    )
                )
                .url.split("#tgWebAppData=")[1]
                .split("&tgWebAppVersion=")[0]
            )
            if client.is_connected():
                client.disconnect()

            print(f"    {hijau}login as {putih}{unquote(tgdata)}")

            return unquote(tgdata)
        except Exception as e:
            self.log(e.__str__())
            return False

    def main(self):
        # phone = input(f"{kuning}Enter your phone number (ex: +6281234567890): {reset}")
        self.telegram('+16592526565', True)


if __name__ == "__main__":
    Telegram().main()
