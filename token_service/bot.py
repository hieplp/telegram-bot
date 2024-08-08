import datetime
import os.path
import random
from urllib.parse import unquote

import requests
import socks
from colorama import Fore, Style
from opentele.api import API, CreateNewSession, UseCurrentSession
from opentele.td import TDesktop
# from telethon.sync import TelegramClient
from opentele.tl import TelegramClient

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

    async def convert_tdata_to_session(self, phone, bot, destination):

        # Load tdata
        tdata_folder = f"tdata/{phone}/tdata"
        if os.path.exists(f"tdata/+{phone}"):
            tdata_folder = f"tdata/+{phone}/tdata"
        tdesk = TDesktop(tdata_folder)

        # Check if tdata is loaded
        assert tdesk.isLoaded()

        # Using official iOS API with randomly generated device info
        # print(api) to see more
        api = API.TelegramIOS.Generate()
        client = await tdesk.ToTelethon(
            session=f"{destination}-{phone}.session",
            flag=CreateNewSession,
            password="0369",
            api=api,
            timeout=360,
            # proxy=(socks.SOCKS5, bot["host"], int(bot["port"]), True, bot["username"], bot["password"])
        )

        # client = TelegramClient(
        #     session=f"{phone}.session",
        #     api=api
        # )

        await client.connect()
        await client.PrintSessions()

        # tg_data = (
        #     client(
        #         RequestWebViewRequest(
        #             peer=bot["peer"],
        #             bot=bot["peer"],
        #             platform="Android",
        #             url=bot["url"],
        #             from_bot_menu=False,
        #             start_param=bot["ref"]
        #         )
        #     )
        #     .url.split("#tgWebAppData=")[1]
        #     .split("&tgWebAppVersion=")[0]
        # )
        # print(tg_data)

    async def get_t_data(self, phone, bot):
        client = TelegramClient(
            session=f"mq-{phone}.session",
            api=API.TelegramIOS.Generate(),
            timeout=3600,
            proxy=(socks.SOCKS5, bot["host"], int(bot["port"]), True, bot["username"], bot["password"])
        )
        await client.connect()
        await client.PrintSessions()

    def get_query_id(self, phone, bot):
        app_version = "5.1.7 x64"
        session_folder = "session"

        if not os.path.exists("devices.txt"):
            content = requests.get(
                "https://gist.githubusercontent.com/akasakaid/433880f5d5009444c0100a326563614f/raw/83175f60797e9c7696ed50c651cb6c0286a20177/devices.txt"
            )
            open("devices.txt", "w").write(content.text)
        device = random.choice(open("devices.txt").read().splitlines())

        if not os.path.exists(session_folder):
            os.makedirs(session_folder)

        # Check if session exists
        if not os.path.exists(f"{self.session_folder}/{phone}.session") \
                and not os.path.exists(f"{self.session_folder}/+{phone}.session"):
            return False

        # Find if session starts with +
        if os.path.exists(f"{self.session_folder}/+{phone}.session"):
            phone = f"+{phone}"

        client = TelegramClient(
            f"{session_folder}/{phone}",
            api_id=26283917,
            api_hash="4251c451a1cc538acc930eb09d4c6164",
            device_model=device,
            app_version=app_version,
            system_version="Windows 10",
            lang_code="us",
            system_lang_code="en-US",
            proxy=(socks.SOCKS5, bot["host"], int(bot["port"]), True, bot["username"], bot["password"])
        )

        try:
            client.connect()

            # Check if session is authorized
            if not client.is_user_authorized():
                client.disconnect()
                return False

            tgdata = (
                client(
                    RequestWebViewRequest(
                        peer=bot["peer"],
                        bot=bot["peer"],
                        platform="Android",
                        url=bot["url"],
                        from_bot_menu=False,
                        start_param=bot["ref"]
                    )
                )
                .url.split("#tgWebAppData=")[1]
                .split("&tgWebAppVersion=")[0]
            )
            if client.is_connected():
                client.disconnect()

            return unquote(tgdata)
        except Exception as e:
            Telegram.log(e.__str__())
            return False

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

        # Check if session exists
        if not os.path.exists(f"{self.session_folder}/{phone}") \
                or not os.path.exists(f"{self.session_folder}/+{phone}"):
            return True

        # Find if session starts with +
        if os.path.exists(f"{self.session_folder}/+{phone}"):
            phone = f"+{phone}"

        client = TelegramClient(
            f"{self.session_folder}/{phone}",
            api_id=26283917,
            api_hash="4251c451a1cc538acc930eb09d4c6164",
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
                return False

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
                        start_param="inviteCode_52dfb571b1f4"
                    )
                )
                .url.split("#tgWebAppData=")[1]
                .split("&tgWebAppVersion=")[0]
            )
            if client.is_connected():
                client.disconnect()

            return unquote(tgdata)
        except Exception as e:
            self.log(e.__str__())
            return False

    def main(self):
        # phone = input(f"{kuning}Enter your phone number (ex: +6281234567890): {reset}")
        self.telegram('+84567431562', True)


if __name__ == "__main__":
    Telegram().main()
